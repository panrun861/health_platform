package com.pariys.HealthPlatform.biz.userservice.dao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Data
@TableName("h_user")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDO {

    @TableId(type = IdType.AUTO)
    private Long userId;            //用户主键id

    private String username;        //用户名

    private String password;        //用户密码

    private String phone;           //用户电话

    private String mail;            //用户邮箱

    private Integer verifyStatus;   //审核状态

    private Date createTime;        //创建时间

    private Date updateTime;        //修改时间

    private Integer delFlag;        //删除标志
}
