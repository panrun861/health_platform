package com.pariys.HealthPlatform.biz.userservice.service;


import com.pariys.HealthPlatform.biz.userservice.dto.req.UserLoginReqDTO;
import com.pariys.HealthPlatform.biz.userservice.dto.req.UserRegisterReqDTO;
import com.pariys.HealthPlatform.biz.userservice.dto.resp.UserLoginRespDTO;
import com.pariys.HealthPlatform.biz.userservice.dto.resp.UserRegisterRespDTO;

/**
 * 用户服务
 *
 */
public interface UserService {
    UserLoginRespDTO login(UserLoginReqDTO requestParam);

    Boolean verifyUsername(String username);

    UserRegisterRespDTO register(UserRegisterReqDTO requestParam);
}
