package com.pariys.HealthPlatform.biz.fileservice.dao.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Data
@TableName("h_file")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileDO {
    @TableId(type = IdType.AUTO)
    private Long fileId;                    // 主键id 文件标识

    private Long userId;                    // 用户id

    private Long taskId;                    // 任务id

    private String filePath;                // 文件存放路径

    private Long fileSize;                  // 文件字节大小

    private String hashValue;               // 文件哈希值

    private Integer isComplete;             // 处理状态

    private String maskPath;                // 掩码文件路径

    private String pngPath;                 // PNG文件路径

    private Boolean isHealth;               // 是否健康

    private String segmentationResult;      // 分割结果

    private String errorMessage;            // 错误信息

    private Date createTime;            //创建时间

    private Date updateTime;            //修改时间

    private Integer delFlag;            //删除标志
}

