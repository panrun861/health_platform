package com.pariys.HealthPlatform.biz.userservice.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户登录返回参数
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginRespDTO {

    private String userId;          //用户uuid

    private String username;        //用户名

    private String accessToken;     // 校验token
}
