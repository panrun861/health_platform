package com.pariys.HealthPlatform.biz.fileservice.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileQueryRequest {
    private Long userId;                // 用户ID

    private Long fileId;                // 文件ID

    private Long taskId;                // 任务ID

    private Boolean isComplete;         // 任务是否完成

    private Integer pageNum = 1;        // 当前页码，默认第1页   (用于分页查询)

    private Integer pageSize = 10;      // 每页大小，默认10条   (用于分页查询)
}
