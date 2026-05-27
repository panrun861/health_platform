package com.pariys.HealthPlatform.biz.fileservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskCreateResponse {
    private Boolean success;    //是否创建成功

    private String message;     // 创建信息

    private Long taskId;        // 任务Id
}
