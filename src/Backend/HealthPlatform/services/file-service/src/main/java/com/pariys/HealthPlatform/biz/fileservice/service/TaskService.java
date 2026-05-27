package com.pariys.HealthPlatform.biz.fileservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pariys.HealthPlatform.biz.fileservice.dao.entity.TaskDO;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.TaskCreateRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.TaskDeleteRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.TaskQueryRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.TaskUpdateRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.TaskCreateResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.TaskDeleteResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.TaskQueryResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.TaskUpdateResponse;

public interface TaskService {

    // 任务 创建
    TaskCreateResponse createTask(TaskCreateRequest taskCreateRequest);

    // 任务 删除
    TaskDeleteResponse deleteTask(TaskDeleteRequest taskDeleteRequest);

    // 任务 更新
    TaskUpdateResponse updateTask(TaskUpdateRequest taskUpdateRequest);

    // 任务 全量 查询
    TaskQueryResponse queryTask(TaskQueryRequest taskQueryRequest);

    // 任务 分页 查询
    IPage<TaskDO> pageQueryTask(TaskQueryRequest taskQueryRequest);
}