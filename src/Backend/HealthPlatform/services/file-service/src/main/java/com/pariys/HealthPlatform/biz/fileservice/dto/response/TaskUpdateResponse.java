package com.pariys.HealthPlatform.biz.fileservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskUpdateResponse {
    private Boolean success;        // 是否更新成功

    private String message;         // 更新信息
}
