package com.pariys.HealthPlatform.biz.fileservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.pariys.HealthPlatform.biz.fileservice.dao.entity.FileDO;
import com.pariys.HealthPlatform.biz.fileservice.dao.entity.TaskDO;
import com.pariys.HealthPlatform.biz.fileservice.dao.mapper.FileMapper;
import com.pariys.HealthPlatform.biz.fileservice.dao.mapper.TaskMapper;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.TaskCreateRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.TaskDeleteRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.TaskQueryRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.TaskUpdateRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.TaskCreateResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.TaskDeleteResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.TaskQueryResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.TaskUpdateResponse;
import com.pariys.HealthPlatform.biz.fileservice.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import com.pariys.HealthPlatform.framework.starter.error.exception.*;

import static com.pariys.HealthPlatform.framework.starter.error.errorcode.BaseErrorCode.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final FileMapper fileMapper;          // 文件表mapper

    private final TaskMapper taskMapper;          // 文件表mapper

    /**
     * 创建任务
     *
     * @param taskCreateRequest 任务创建请求体
     * @return taskCreateResponse 任务创建返回体
     * @see TaskCreateRequest
     * @see TaskCreateResponse
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public TaskCreateResponse createTask(TaskCreateRequest taskCreateRequest) {
        // 1. 写入task表
        TaskDO taskDO = TaskDO.builder()
                .userId(taskCreateRequest.getUserId())
                .taskName(taskCreateRequest.getTaskName())
                .taskType(taskCreateRequest.getTaskType())
                .fileNum(taskCreateRequest.getFileIds().size())
                .modelName(taskCreateRequest.getModelName())
                .build();

        try {
            taskMapper.insert(taskDO);
            log.info("任务元数据保存成功，任务ID: {}", taskDO.getTaskId());

            // 2. 更新file表
            if (!CollectionUtils.isEmpty(taskCreateRequest.getFileIds())) {
                LambdaUpdateWrapper<FileDO> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.in(FileDO::getFileId, taskCreateRequest.getFileIds())
                        .eq(FileDO::getDelFlag, 0)  // 只更新未删除的文件
                        .set(FileDO::getTaskId, taskDO.getTaskId())
                        .set(FileDO::getUpdateTime, new Date());

                // 执行更新
                int updatedRows = fileMapper.update(null, updateWrapper);

                if (updatedRows > 0) {
                    log.info("文件与任务关联成功，taskId: {}, 更新文件数: {}", taskDO.getTaskId(), updatedRows);
                } else {
                    log.warn("没有找到需要关联的文件，taskId: {}", taskDO.getTaskId());
                }
            }

            // 3. 构建返回体
            TaskCreateResponse taskCreateResponse = new TaskCreateResponse();
            taskCreateResponse.setSuccess(true);
            taskCreateResponse.setMessage("任务创建成功");
            taskCreateResponse.setTaskId(taskDO.getTaskId());
            return taskCreateResponse;
        } catch (Exception e) {
            log.error("保存任务元数据失败，用户ID: {}, 任务名: {}", taskCreateRequest.getUserId(), taskCreateRequest.getTaskName());
            throw new ServiceException(MYSQL_INSERT_ERROR);
        }
    }

    /**
     * 删除任务
     *
     * @param taskDeleteRequest 任务删除请求体
     * @return taskDeleteResponse 任务删除返回体
     * @see TaskCreateRequest
     * @see TaskDeleteResponse
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public TaskDeleteResponse deleteTask(TaskDeleteRequest taskDeleteRequest) {
        LambdaUpdateWrapper<TaskDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(TaskDO::getTaskId, taskDeleteRequest.getTaskId())
                .eq(TaskDO::getDelFlag, 0)
                .set(TaskDO::getDelFlag, 1)
                .set(TaskDO::getUpdateTime, new Date());  // 设置更新时间

        int updatedRows = taskMapper.update(null, updateWrapper);

        if (updatedRows > 0) {
            log.info("任务删除成功，taskId: {}", taskDeleteRequest.getTaskId());

            // 构建响应对象，使用查询到的任务信息
            TaskDeleteResponse taskDeleteResponse = new TaskDeleteResponse();
            taskDeleteResponse.setSuccess(true);
            taskDeleteResponse.setMessage("任务删除成功");
            return taskDeleteResponse;
        } else {
            log.error("任务删除失败，taskId: {}", taskDeleteRequest.getTaskId());
            throw new ServiceException(MYSQL_UPDATE_ERROR);
        }
    }

    /**
     * 更新任务
     *
     * @param taskUpdateRequest 任务更新请求体
     * @return taskUpdateResponse 任务更新请求返回体
     * @see TaskUpdateResponse
     * @see TaskUpdateRequest
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public TaskUpdateResponse updateTask(TaskUpdateRequest taskUpdateRequest) {
        // 参数校验
        if (taskUpdateRequest == null || taskUpdateRequest.getTaskId() == null) {
            throw new ServiceException(SERVICE_ERROR);
        }

        // 更新任务
        try {
            LambdaUpdateWrapper<TaskDO> taskUpdateWrapper = new LambdaUpdateWrapper<>();
            taskUpdateWrapper.eq(TaskDO::getTaskId, taskUpdateRequest.getTaskId())
                    .eq(TaskDO::getDelFlag, 0)
                    .set(TaskDO::getIsComplete, taskUpdateRequest.getIsComplete());
            taskMapper.update(null, taskUpdateWrapper);
        } catch (Exception e) {
            log.error("task表写入失败");
            throw new ServiceException(MYSQL_UPDATE_ERROR);
        }

        // 更新文件
        try {
            for (TaskUpdateRequest.FileUpdateItem item : taskUpdateRequest.getFileUpdates()) {
                LambdaUpdateWrapper<FileDO> fileUpdateWrapper = new LambdaUpdateWrapper<>();


                fileUpdateWrapper.eq(FileDO::getFileId, item.getFileId())
                        .eq(FileDO::getDelFlag, 0)
                        .set(FileDO::getPngPath, item.getPngPath())
                        .set(FileDO::getMaskPath, item.getMaskPath())
                        .set(FileDO::getErrorMessage, item.getErrorMessage())
                        .set(FileDO::getIsHealth,item.getIsHealth())
                        .set(FileDO::getSegmentationResult, item.getSegmentationResult())
                        .set(FileDO::getIsComplete, item.getIsComplete());

                // 执行更新
                fileMapper.update(null, fileUpdateWrapper);
            }
        } catch (Exception e) {
            log.error("file表更新失败", e);
            throw new ServiceException(MYSQL_UPDATE_ERROR);
        }

        // 5. 构建响应
        TaskUpdateResponse response = new TaskUpdateResponse();
        response.setSuccess(true);
        response.setMessage("任务状态更新成功");
        return response;
    }

    /**
     * 查询 全量任务
     *
     * @param taskQueryRequest 任务查询请求体
     * @return taskQueryResponse 任务查询返回体
     * @see TaskQueryRequest
     * @see TaskQueryResponse
     *
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public TaskQueryResponse queryTask(TaskQueryRequest taskQueryRequest) {
        LambdaQueryWrapper<TaskDO> taskQueryWrapper = new LambdaQueryWrapper<>();

        if (taskQueryRequest == null) {
            throw new ServiceException(SERVICE_ERROR);
        } else if (!(taskQueryRequest.getTaskId() == null)) {
            // 添加 taskId 查询
            taskQueryWrapper.eq(TaskDO::getTaskId, taskQueryRequest.getTaskId());
        } else if (!(taskQueryRequest.getUserId() == null)) {
            // 添加 userId 查询
            taskQueryWrapper.eq(TaskDO::getUserId, taskQueryRequest.getUserId());
        } else if (!(taskQueryRequest.getIsComplete() == null)) {
            // 添加 isComplete 查询
            taskQueryWrapper.eq(TaskDO::getIsComplete, taskQueryRequest.getIsComplete());
        } else {
            throw new ServiceException(SERVICE_ERROR);
        }

        taskQueryWrapper.eq(TaskDO::getDelFlag, 0);
        List<TaskDO> taskDOList = taskMapper.selectList(taskQueryWrapper);

        // 封装返回体
        TaskQueryResponse response = new TaskQueryResponse();
        response.setTaskDOList(taskDOList);
        return response;
    }

    /**
     * 任务 分页查询
     *
     * @param taskQueryRequest 任务查询请求体
     * @return IPage<TaskDO> 任务查询返回体
     * @see TaskQueryRequest
     *
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public IPage<TaskDO> pageQueryTask(TaskQueryRequest taskQueryRequest) {
        Page<TaskDO> page = new Page<>(taskQueryRequest.getPageNum(), taskQueryRequest.getPageSize());

        LambdaQueryWrapper<TaskDO> taskQueryWrapper = new LambdaQueryWrapper<>();
        if (!(taskQueryRequest.getTaskId() == null)) {
            // 添加 taskId 查询
            taskQueryWrapper.eq(TaskDO::getTaskId, taskQueryRequest.getTaskId());
        } else if (!(taskQueryRequest.getUserId() == null)) {
            // 添加 userId 查询
            taskQueryWrapper.eq(TaskDO::getUserId, taskQueryRequest.getUserId());
        } else if (!(taskQueryRequest.getIsComplete() == null)) {
            // 添加 isComplete 查询
            taskQueryWrapper.eq(TaskDO::getIsComplete, taskQueryRequest.getIsComplete());
        } else {
            throw new ServiceException(SERVICE_ERROR);
        }
        taskQueryWrapper.eq(TaskDO::getDelFlag, 0);

        return taskMapper.selectPage(page, taskQueryWrapper);
    }
}
