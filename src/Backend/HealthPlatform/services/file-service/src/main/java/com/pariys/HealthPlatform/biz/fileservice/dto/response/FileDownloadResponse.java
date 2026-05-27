package com.pariys.HealthPlatform.biz.fileservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileDownloadResponse {
    private Boolean success;        // 是否可以下载

    private String message;         // 下载信息

    private String downloadUrl;     //下载链接
}
