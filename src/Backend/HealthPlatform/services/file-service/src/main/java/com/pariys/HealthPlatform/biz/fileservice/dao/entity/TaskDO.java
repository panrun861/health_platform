package com.pariys.HealthPlatform.biz.fileservice.dao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@TableName("h_task")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskDO {

    @TableId(type = IdType.AUTO)
    private Long taskId;                // 任务id

    private Long userId;                // 用户id

    private String taskName;            // 任务名称

    private String taskType;            // 任务类型

    private Integer fileNum;            // 任务数量

    private String modelName;           //处理使用的模型

    private Integer isComplete;         // 任务是否完成

    private Date createTime;            //创建时间

    private Date updateTime;            //修改时间

    private Integer delFlag;            //删除标志
}
