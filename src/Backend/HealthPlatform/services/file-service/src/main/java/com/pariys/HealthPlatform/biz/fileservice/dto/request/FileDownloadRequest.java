package com.pariys.HealthPlatform.biz.fileservice.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileDownloadRequest {
    private Long fileId;    // 文件ID
}
