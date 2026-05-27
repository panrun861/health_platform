package com.pariys.HealthPlatform.biz.fileservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskDeleteResponse {
    private Boolean success;        // 是否删除成功

    private String message;         // 删除信息
}
