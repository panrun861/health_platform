package com.pariys.HealthPlatform.biz.fileservice.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pariys.HealthPlatform.biz.fileservice.dao.entity.FileDO;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.FileDeleteRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.FileDownloadRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.FileQueryRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.FileCreateResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.FileDeleteResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.FileDownloadResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.FileQueryResponse;
import com.pariys.HealthPlatform.biz.fileservice.service.FileService;
import com.pariys.HealthPlatform.framework.starter.error.exception.*;
import com.pariys.HealthPlatform.framework.starter.convention.result.Result;
import com.pariys.HealthPlatform.framework.starter.web.Results;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/file-service/v1/file")
public class FileController {

    private final FileService fileService;    //文件服务

    // 增
    @PostMapping("/upload")
    public Result<List<FileCreateResponse>> uploadFile(@RequestParam("files") MultipartFile[] files,
                                                       @RequestParam("userId") Long userId) {
        log.info("开始处理多个文件上传请求");
        List<FileCreateResponse> results = new ArrayList<>();

        for (MultipartFile file : files) {
            try {
                FileCreateResponse response = fileService.uploadFile(file, userId);
                results.add(response);
                log.info("单个文件上传结果：{}", response);
            } catch (ServiceException e) {
                // 业务异常捕获
                FileCreateResponse response = new FileCreateResponse();
                response.setSuccess(false);
                response.setMessage(e.getMessage());
                results.add(response);
                log.error("文件上传业务异常：{}，错误码：{}", file.getOriginalFilename(), e.getErrorCode(), e);
            } catch (Exception e) {
                // 系统异常捕获
                FileCreateResponse response = new FileCreateResponse();
                response.setSuccess(false);
                response.setMessage(e.getMessage());
                results.add(response);
                log.error("文件上传系统异常：{}", file.getOriginalFilename(), e);
            }
        }
        log.info("多个文件上传请求处理完成，所有结果：{}", results);
        return Results.success(results);
    }

    // 删
    @PostMapping("/delete")
    public Result<FileDeleteResponse> deleteFile(@RequestBody FileDeleteRequest fileDeleteRequest) {
        try {
            return Results.success(fileService.deleteFile(fileDeleteRequest));
        } catch (ClientException | ServiceException | RemoteException e) {
            return Results.failure(e.errorCode, e.getErrorMessage());
        } catch (Exception e) {
            return Results.failure();
        }
    }

    // 全量 查询
    @PostMapping("/query")
    public Result<FileQueryResponse> queryFile(@RequestBody FileQueryRequest fileQueryRequest) {
        try {
            return Results.success(fileService.queryFile(fileQueryRequest));
        } catch (ClientException | ServiceException | RemoteException e) {
            return Results.failure(e.errorCode, e.getErrorMessage());
        } catch (Exception e) {
            return Results.failure();
        }
    }

    // 分页 查询
    @PostMapping("/page/query")
    public IPage<FileDO> pageQueryFile(@RequestBody FileQueryRequest fileQueryRequest) {
        return fileService.pageQueryFile(fileQueryRequest);
    }

    // 下载
    @PostMapping("/download")
    public Result<FileDownloadResponse> getFile(@RequestBody FileDownloadRequest fileDownloadRequest) {
        try {
            return Results.success(fileService.getFile(fileDownloadRequest));
        } catch (ClientException | ServiceException | RemoteException e) {
            return Results.failure(e.errorCode, e.getErrorMessage());
        } catch (Exception e) {
            return Results.failure();
        }
    }

}
