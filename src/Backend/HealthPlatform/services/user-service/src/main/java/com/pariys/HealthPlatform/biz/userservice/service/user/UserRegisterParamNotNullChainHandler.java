package com.pariys.HealthPlatform.biz.userservice.service.user;

import com.pariys.HealthPlatform.biz.userservice.dto.req.UserRegisterReqDTO;
import com.pariys.HealthPlatform.framework.starter.error.errorcode.BaseErrorCode;
import com.pariys.HealthPlatform.framework.starter.error.exception.ClientException;
import org.springframework.stereotype.Component;

import java.util.Objects;


/**
 * 用户注册参数非空校验责任链处理器
 * 实现用户注册流程中基础参数必填性校验，确保用户名、密码、手机号和邮箱等关键字段不为空
 * 本处理器在责任链中具有最高优先级（顺序值0），作为注册校验的第一道防线
 *
 * @see UserRegisterCreateChainFilter
 * @see UserRegisterHasUsernameChainHandler
 */
@Component
public final class UserRegisterParamNotNullChainHandler implements UserRegisterCreateChainFilter<UserRegisterReqDTO> {

    /**
     * 执行用户注册参数非空校验
     * 按照用户名→密码→手机号→邮箱的顺序依次检查字段是否为null
     * 任一字段为null时立即抛出对应的客户端异常，中断责任链执行
     *
     * @param requestParam 用户注册请求参数DTO，包含所有注册所需字段
     * @throws ClientException 当检测到必填参数为null时抛出，异常信息指明具体为空的字段
     * @see BaseErrorCode 异常代码枚举，定义各类参数校验错误
     */
    @Override
    public void handler(UserRegisterReqDTO requestParam) {
        // 校验用户名是否为空
        if (Objects.isNull(requestParam.getUsername())) {
            throw new ClientException(BaseErrorCode.USER_NAME_VERIFY_ERROR);
        } else if (Objects.isNull(requestParam.getPassword())) {
            // 校验密码是否为空
            throw new ClientException(BaseErrorCode.PASSWORD_VERIFY_ERROR);
        } else if (Objects.isNull(requestParam.getPhone())) {
            // 校验手机号是否为空
            throw new ClientException(BaseErrorCode.PHONE_VERIFY_ERROR);
        } else if (Objects.isNull(requestParam.getMail())) {
            // 校验邮箱是否为空
            throw new ClientException(BaseErrorCode.MAIL_VERIFY_ERROR);
        }
    }

    /**
     * 获取处理器在执行链中的顺序
     * 返回0表示本处理器具有最高优先级，在责任链中最先执行
     * 基础参数校验必须在业务逻辑校验之前执行，确保后续处理器能获得有效的参数对象
     *
     * @return int 处理器执行顺序，固定返回0（最高优先级）
     */
    @Override
    public int getOrder() {
        return 0;
    }
}
