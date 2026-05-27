package com.pariys.HealthPlatform.biz.fileservice.controller;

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
import com.pariys.HealthPlatform.biz.fileservice.service.TaskService;
import com.pariys.HealthPlatform.framework.starter.convention.result.Result;
import com.pariys.HealthPlatform.framework.starter.error.exception.ClientException;
import com.pariys.HealthPlatform.framework.starter.error.exception.RemoteException;
import com.pariys.HealthPlatform.framework.starter.error.exception.ServiceException;
import com.pariys.HealthPlatform.framework.starter.web.Results;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/file-service/v1/task")
public class TaskController {

    private final TaskService taskService;

    @PostMapping("/create")
    public Result<TaskCreateResponse> createTask(@RequestBody TaskCreateRequest taskCreateRequest) {
        log.info("创建任务请求，用户ID: {}, 任务名: {}", taskCreateRequest.getUserId(), taskCreateRequest.getTaskName());
        try {
            return Results.success(taskService.createTask(taskCreateRequest));
        } catch (ClientException | ServiceException | RemoteException e) {
            return Results.failure(e.errorCode, e.getErrorMessage());
        } catch (Exception e) {
            return Results.failure();
        }
    }

    @PostMapping("/update")
    public Result<TaskUpdateResponse> updateTask(@RequestBody TaskUpdateRequest taskUpdateRequest) {
        log.info("更新任务请求，任务ID: {}", taskUpdateRequest.getTaskId());
        try {
            return Results.success(taskService.updateTask(taskUpdateRequest));
        } catch (ClientException | ServiceException | RemoteException e) {
            return Results.failure(e.errorCode, e.getErrorMessage());
        } catch (Exception e) {
            return Results.failure();
        }
    }

    @PostMapping("/delete")
    public Result<TaskDeleteResponse> deleteTask(@RequestBody TaskDeleteRequest taskDeleteRequest) {
        log.info("删除任务请求, 任务ID: {}", taskDeleteRequest.getTaskId());
        try {
            return Results.success(taskService.deleteTask(taskDeleteRequest));
        } catch (ClientException | ServiceException | RemoteException e) {
            return Results.failure(e.errorCode, e.getErrorMessage());
        } catch (Exception e) {
            return Results.failure();
        }
    }

    @PostMapping("/query")
    public Result<TaskQueryResponse> queryTask(@RequestBody TaskQueryRequest taskQueryRequest) {
        log.info("查询任务请求 任务ID: {} 用户ID: {}", taskQueryRequest.getTaskId(), taskQueryRequest.getUserId());
        try {
            return Results.success(taskService.queryTask(taskQueryRequest));
        } catch (ClientException | ServiceException | RemoteException e) {
            return Results.failure(e.errorCode, e.getErrorMessage());
        } catch (Exception e) {
            return Results.failure();
        }
    }

    @PostMapping("/page/query")
    public IPage<TaskDO> pageQueryTask(@RequestBody TaskQueryRequest taskQueryRequest) {
        log.info("查询任务请求 任务ID: {} 用户ID: {}", taskQueryRequest.getTaskId(), taskQueryRequest.getUserId());
        return taskService.pageQueryTask(taskQueryRequest);
    }
}
