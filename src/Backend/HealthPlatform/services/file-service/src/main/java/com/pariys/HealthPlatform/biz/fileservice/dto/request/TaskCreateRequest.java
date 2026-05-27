package com.pariys.HealthPlatform.biz.fileservice.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskCreateRequest {
    private Long userId;            // 用户id

    private String taskName;        // 任务名称

    private String taskType;        // 任务类型

    private String modelName;       // 使用模型名称

    private List<Long> fileIds;     //文件id列表
}
