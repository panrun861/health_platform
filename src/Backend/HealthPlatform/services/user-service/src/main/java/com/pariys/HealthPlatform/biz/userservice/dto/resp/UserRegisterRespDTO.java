package com.pariys.HealthPlatform.biz.userservice.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisterRespDTO {

    private String username;    // 用户名

    private String phone;       //用户手机号

    private String mail;        //用户邮箱
}
