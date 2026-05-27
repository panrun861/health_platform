package com.pariys.HealthPlatform.biz.userservice.service.impl;

import com.pariys.HealthPlatform.framework.starter.error.errorcode.BaseErrorCode;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson2.JSON;
import com.pariys.HealthPlatform.biz.userservice.dao.entity.UserDO;
import com.pariys.HealthPlatform.biz.userservice.dao.mapper.*;
import com.pariys.HealthPlatform.biz.userservice.dto.req.*;
import com.pariys.HealthPlatform.biz.userservice.dto.resp.*;
import com.pariys.HealthPlatform.biz.userservice.service.UserService;
import com.pariys.HealthPlatform.framework.starter.designpattern.chain.AbstractChainContext;
import com.pariys.HealthPlatform.biz.userservice.common.enums.UserChainMarkEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import java.util.*;
import java.util.concurrent.TimeUnit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.pariys.HealthPlatform.framework.starter.error.exception.ServiceException;
import static com.pariys.HealthPlatform.framework.starter.error.errorcode.BaseErrorCode.*;

import static com.pariys.HealthPlatform.biz.userservice.common.constant.RedisKeyConstant.LOCK_USER_REGISTER;
import static com.pariys.HealthPlatform.biz.userservice.common.constant.RedisKeyConstant.USER_REGISTER_REUSE_SHARDING;
import static com.pariys.HealthPlatform.framework.starter.jwttokenmanager.toolkit.JWTUtil.generateAccessToken;


@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;                                            // 用户表mapper

    private final RedissonClient redissonClient;                                    // redis客户端

    private final StringRedisTemplate stringRedisTemplate;                          // 字符串redis模板

    private final AbstractChainContext<UserRegisterReqDTO> abstractChainContext;    // 责任链

    private final RBloomFilter<String> userRegisterCachePenetrationBloomFilter;     // 布隆过滤器

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();   // 创建全局的编码器实例


    /**
     * 校验用户名
     *
     * @param username string-用户名
     *
     */
    @Override
    public Boolean verifyUsername(String username) {
        // 对用户名进行布隆过滤器查询
        boolean hasUsername = userRegisterCachePenetrationBloomFilter.contains(username);
        if (hasUsername) {
            // 对用户名进行Redis防重用查询
            return stringRedisTemplate.opsForSet().isMember(USER_REGISTER_REUSE_SHARDING, username);
        }
        return true;
    }

    /**
     * 哈希密码（用于用户注册或修改密码）
     *
     * @param rawPassword 用户明文密码
     * @return string-哈希加密后的密码
     */
    public static String hashPassword(String rawPassword) {
        // encode 方法会自动生成随机盐并包含在结果中
        return encoder.encode(rawPassword);
    }

    /**
     * 验证密码（用于用户登录）
     *
     * @param rawPassword    用户明文密码
     * @param hashedPassword 用户哈希密码
     * @return Boolean true-密码校验通过 false-密码校验失败
     */
    public static boolean checkPassword(String rawPassword, String hashedPassword) {
        return encoder.matches(rawPassword, hashedPassword);
    }

    /**
     * 完成用户登录服务
     *
     * @param requestParam 用户登录请求结构体
     * @return UserLoginRespDTO 登录成功返回结构体
     *
     */
    @Override
    public UserLoginRespDTO login(UserLoginReqDTO requestParam) {
        // 1. 获取用户名
        String username = requestParam.getUsername();
        // 2. 校验用户名和密码并返回校验通过的数据 构建查询条件
        LambdaQueryWrapper<UserDO> queryWrapper = Wrappers.lambdaQuery(UserDO.class)
                .eq(UserDO::getUsername, username)
                .select(UserDO::getUserId, UserDO::getUsername, UserDO::getPassword);
        // 查询数据
        UserDO userDO = userMapper.selectOne(queryWrapper);

        // 查询到数据
        if (userDO != null) {
            // 密码校验
            if (!checkPassword(requestParam.getPassword(), userDO.getPassword())) {
                throw new ServiceException(BaseErrorCode.USER_NAME_OR_PASSWORD_ERROR);
            }
            // 获取token
            String userId = String.valueOf(userDO.getUserId());
            String accessToken = generateAccessToken(userId);
            // 生成登录返回体
            UserLoginRespDTO actual = new UserLoginRespDTO(userId, username, accessToken);
            // 向redis写入token
            stringRedisTemplate.opsForValue().set(accessToken, JSON.toJSONString(actual), 30, TimeUnit.MINUTES);
            return actual;
        }
        // 未查询到数据
        throw new ServiceException(BaseErrorCode.USER_NAME_OR_PASSWORD_ERROR);
    }

    /**
     * 完成用户注册任务
     *
     * @param userRegisterReqDTO 用户注册请求体
     * @return UserRegisterRespDTO 注册完成返回结构体
     *
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public UserRegisterRespDTO register(UserRegisterReqDTO userRegisterReqDTO) {
        // 1. 责任链过滤
        abstractChainContext.handler(UserChainMarkEnum.USER_REGISTER_FILTER.name(), userRegisterReqDTO);

        // 2. redis加锁注册 获取用户名redis锁
        String username = userRegisterReqDTO.getUsername();
        RLock lock = redissonClient.getLock(LOCK_USER_REGISTER + username);
        try {
            // 尝试立即获取锁
            boolean isLock = lock.tryLock();

            // 加锁失败 抛出异常
            if (!isLock) throw new ServiceException(USER_NAME_VERIFY_ERROR);

            // 向MySQL写入注册数据
            try {
                //将请求体转为用户结构体
                UserDO userDo = new UserDO();
                userDo.setUsername(username);
                userDo.setMail(userRegisterReqDTO.getMail());
                userDo.setPhone(userRegisterReqDTO.getPhone());

                // 为用户分配审核状态 默认为1 审核通过
                userDo.setVerifyStatus(1);

                // 加密用户的明文密码
                userDo.setPassword(hashPassword(userRegisterReqDTO.getPassword()));

                // 插入h_user表
                int inserted = userMapper.insert(userDo);

                // 如果插入行数不为 1 抛出异常
                if (inserted != 1) throw new Exception();
            } catch (Exception e) {
                log.error("用户名 [{}] 重复注册", username);
                throw new ServiceException(USER_NAME_EXIST_ERROR);
            }

            // 更新redis状态
            try {
                stringRedisTemplate.opsForSet().remove(USER_REGISTER_REUSE_SHARDING, username);
            } catch (Exception e) {
                log.error("用户名 [{}] Redis防重用状态更新失败", username);
                throw new ServiceException(USER_REGISTER_ERROR);
            }

            // 更新布隆过滤器
            try {
                userRegisterCachePenetrationBloomFilter.add(username);
            } catch (Exception e) {
                log.error("用户名 [{}] 布隆过滤器状态更新失败", username);
                throw new ServiceException(USER_REGISTER_ERROR);
            }

        } finally {
            lock.unlock();
        }

        // 返回注册成功信息
        UserRegisterRespDTO respDTO = new UserRegisterRespDTO();
        respDTO.setUsername(username);
        respDTO.setMail(userRegisterReqDTO.getMail());
        respDTO.setPhone(userRegisterReqDTO.getPhone());
        return respDTO;
    }
}