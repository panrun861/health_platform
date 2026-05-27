package com.pariys.HealthPlatform.biz.fileservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pariys.HealthPlatform.biz.fileservice.dao.entity.FileDO;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.FileDeleteRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.FileDownloadRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.FileQueryRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.FileCreateResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.FileDeleteResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.FileDownloadResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.FileQueryResponse;
import org.springframework.web.multipart.MultipartFile;


public interface FileService {

    // 增
    FileCreateResponse uploadFile(MultipartFile file, Long userId);

    // 删
    FileDeleteResponse deleteFile(FileDeleteRequest fileDeleteRequest);

    //todo 改

    // 全量 查询
    FileQueryResponse queryFile(FileQueryRequest fileQueryRequest);

    // 分页 查询
    IPage<FileDO> pageQueryFile(FileQueryRequest fileQueryRequest);

    // 下载
    FileDownloadResponse getFile(FileDownloadRequest fileDownloadRequest);
}