package com.pariys.HealthPlatform.biz.userservice.service.user;

import com.pariys.HealthPlatform.biz.userservice.dto.req.UserRegisterReqDTO;
import com.pariys.HealthPlatform.biz.userservice.service.UserService;
import com.pariys.HealthPlatform.framework.starter.error.errorcode.BaseErrorCode;
import com.pariys.HealthPlatform.framework.starter.error.exception.ClientException;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;


/**
 * 用户注册用户名唯一检验责任链处理器
 * 实现用户注册流程中用户名唯一的校验任务
 * 本处理器在责任链中具有次高优先级（顺序值1)
 *
 * @see UserRegisterCreateChainFilter
 * @see UserRegisterParamNotNullChainHandler
 */
@Component
@RequiredArgsConstructor
public final class UserRegisterHasUsernameChainHandler implements UserRegisterCreateChainFilter<UserRegisterReqDTO> {

    private final UserService userLoginService;    //用户登录服务

    /**
     * 执行用户用户名唯一检验
     *
     * @param requestParam 用户注册请求参数DTO，包含所有注册所需字段
     * @throws ClientException 当检测到必填参数为null时抛出，异常信息指明具体为空的字段
     * @see BaseErrorCode 异常代码枚举，定义各类参数校验错误
     */
    @Override
    public void handler(UserRegisterReqDTO requestParam) {
        if (!userLoginService.verifyUsername(requestParam.getUsername())) {
            throw new ClientException(BaseErrorCode.USER_NAME_VERIFY_ERROR);
        }
    }

    /**
     * 获取处理器在执行链中的顺序
     * 返回1表示本处理器具有次高优先级，在责任链中次先执行
     * 确保用户名唯一
     * @return int 处理器执行顺序，固定返回0（最高优先级）
     */
    @Override
    public int getOrder() {
        return 1;
    }
}
