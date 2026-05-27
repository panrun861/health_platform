package com.pariys.HealthPlatform.biz.userservice.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户注册请求结构体
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisterReqDTO {
    private String username;        //用户名

    private String password;        //用户密码

    private String phone;           //用户手机号

    private String mail;            //用户邮箱
}
