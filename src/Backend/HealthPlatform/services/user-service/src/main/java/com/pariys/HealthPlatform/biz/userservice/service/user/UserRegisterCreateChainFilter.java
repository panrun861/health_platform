package com.pariys.HealthPlatform.biz.userservice.service.user;


import com.pariys.HealthPlatform.biz.userservice.common.enums.UserChainMarkEnum;
import com.pariys.HealthPlatform.biz.userservice.dto.req.UserRegisterReqDTO;
import com.pariys.HealthPlatform.framework.starter.designpattern.chain.AbstractChainHandler;

/**
 * 用户注册责任链过滤器
 */
public interface UserRegisterCreateChainFilter<T extends UserRegisterReqDTO> extends AbstractChainHandler<UserRegisterReqDTO> {

    /**
     * 返回责任链的注册查询链条名称
     * */
    @Override
    default String mark() {
        return UserChainMarkEnum.USER_REGISTER_FILTER.name();
    }
}
