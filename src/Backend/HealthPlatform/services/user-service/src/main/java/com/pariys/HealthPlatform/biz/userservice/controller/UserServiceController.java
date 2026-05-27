package com.pariys.HealthPlatform.biz.userservice.controller;


import com.pariys.HealthPlatform.biz.userservice.dto.req.UserLoginReqDTO;
import com.pariys.HealthPlatform.biz.userservice.dto.req.UserRegisterReqDTO;
import com.pariys.HealthPlatform.biz.userservice.dto.resp.UserLoginRespDTO;
import com.pariys.HealthPlatform.biz.userservice.dto.resp.UserRegisterRespDTO;
import com.pariys.HealthPlatform.biz.userservice.service.UserService;
import com.pariys.HealthPlatform.framework.starter.convention.result.Result;
import com.pariys.HealthPlatform.framework.starter.error.exception.ClientException;
import com.pariys.HealthPlatform.framework.starter.error.exception.RemoteException;
import com.pariys.HealthPlatform.framework.starter.error.exception.ServiceException;
import com.pariys.HealthPlatform.framework.starter.web.Results;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user-service/v1")
public class UserServiceController {

    private final UserService userService;  // 用户服务

    /**
     * 用户注册
     *
     */
    @PostMapping("/register")
    public Result<UserRegisterRespDTO> register(@RequestBody UserRegisterReqDTO requestParam) {
        try {
            return Results.success(userService.register(requestParam));
        } catch (ClientException | ServiceException | RemoteException e) {
            return Results.failure(e.errorCode, e.getErrorMessage());
        } catch (Exception e) {
            return Results.failure();
        }
    }

    /**
     * 用户登录
     *
     */
    @PostMapping("/login")
    public Result<UserLoginRespDTO> login(@RequestBody UserLoginReqDTO requestParam) {
        try {
            return Results.success(userService.login(requestParam));
        } catch (ClientException | ServiceException | RemoteException e) {
            return Results.failure(e.errorCode, e.getErrorMessage());
        } catch (Exception e) {
            return Results.failure();
        }
    }
}