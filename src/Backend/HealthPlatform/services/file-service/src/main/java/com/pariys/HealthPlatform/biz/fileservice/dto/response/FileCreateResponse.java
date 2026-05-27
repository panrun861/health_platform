package com.pariys.HealthPlatform.biz.fileservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileCreateResponse {
    private Boolean success;    // 是否上传成功

    private String message;     // 上传信息

    private Long fileId;        // 文件ID
}
