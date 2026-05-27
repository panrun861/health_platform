package com.pariys.HealthPlatform.biz.fileservice.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskUpdateRequest {

    private Long taskId;                            // 用户id

    private Integer isComplete;                     // 任务是否完成

    private List<FileUpdateItem> fileUpdates;       // 任务对应的文件项

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FileUpdateItem {
        private Long fileId;                    // 文件ID
        private Integer isComplete;             // 文件处理状态
        private String maskPath;                // 掩码文件路径
        private String pngPath;                 // PNG文件路径
        private Boolean isHealth;               // 是否健康
        private String segmentationResult;      // 分割结果
        private String errorMessage;            // 错误信息
    }
}
