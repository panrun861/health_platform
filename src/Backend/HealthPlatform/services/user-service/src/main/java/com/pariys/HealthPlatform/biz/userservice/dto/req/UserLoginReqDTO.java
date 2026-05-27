package com.pariys.HealthPlatform.biz.userservice.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 用户登录请求结构体
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginReqDTO {

    private String username;   // 用户名

    private String password;   // 密码
}
