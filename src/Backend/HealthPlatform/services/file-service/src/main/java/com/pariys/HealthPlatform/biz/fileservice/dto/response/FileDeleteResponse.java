package com.pariys.HealthPlatform.biz.fileservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileDeleteResponse {

    private Boolean success;    // 删除是否成功

    private String message;     // 删除信息
}
