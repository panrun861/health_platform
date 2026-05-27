package com.pariys.HealthPlatform.biz.fileservice.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileCreateRequest {
    private MultipartFile[] files;  // 待上传文件列表

    private Long userId;            // 用户id
}
