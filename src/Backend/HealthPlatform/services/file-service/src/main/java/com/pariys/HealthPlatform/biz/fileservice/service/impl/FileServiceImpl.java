package com.pariys.HealthPlatform.biz.fileservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pariys.HealthPlatform.biz.fileservice.dao.entity.FileDO;
import com.pariys.HealthPlatform.biz.fileservice.dao.mapper.FileMapper;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.FileDeleteRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.FileDownloadRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.request.FileQueryRequest;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.FileCreateResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.FileDeleteResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.FileDownloadResponse;
import com.pariys.HealthPlatform.biz.fileservice.dto.response.FileQueryResponse;
import com.pariys.HealthPlatform.biz.fileservice.service.FileService;

import io.minio.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.InputStream;

import com.pariys.HealthPlatform.framework.starter.error.exception.*;

import static com.pariys.HealthPlatform.framework.starter.error.errorcode.BaseErrorCode.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final MinioClient minioClient;          // MinIO 客户端

    @Value("${minio.bucket-name}")
    private String bucketName;                      // 注入Minio存储桶名称

    @Value("${minio.endpoint}")
    private String endpoint;                        // 注入Minio端口

    private final FileMapper fileMapper;            // 文件表mapper


    /**
     * 确认Minio存储桶存在，如果不存在则自动创建
     */
    private void verifyMinioBucketExists() throws Exception {
        // 检查存储桶是否存在
        boolean bucketExists = minioClient.bucketExists(
                BucketExistsArgs.builder()
                        .bucket(bucketName)
                        .build()
        );
        if (!bucketExists) {
            // 存储桶不存在，尝试创建
            minioClient.makeBucket(
                    MakeBucketArgs.builder()
                            .bucket(bucketName)
                            .build()
            );
            log.info("成功创建存储桶: {}", bucketName);
        }
    }

    /**
     * 获取添加时间戳与uuid的文件名
     *
     * @param originalFileName 原文件名
     * @return 添加了时间戳与uuid的文件名
     *
     */
    private String getFileNameWithTimestamp(String originalFileName) {
        // 使用 Path 接口安全地处理路径和文件名
        Path path = Paths.get(originalFileName);
        String baseName = path.getFileName().toString(); // 获取文件名（含扩展名）

        // 使用 DateTimeFormatter 生成时间戳（线程安全）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        // 生成UUID并去除连字符
        String uuid = UUID.randomUUID().toString().replace("-", "");

        // 拆分文件名和扩展名
        int dotIndex = baseName.indexOf('.');
        if (dotIndex > 0) {
            String name = baseName.substring(0, dotIndex);
            String extension = baseName.substring(dotIndex);
            return name + "_" + timestamp + "_" + uuid + extension;
        } else {
            return baseName + "_" + timestamp + "_" + uuid;
        }
    }

    /**
     * 校验上传文件的合法性
     * 包含文件基础校验、类型白名单验证、大小限制、文件名安全处理
     *
     * @param file 上传的文件对象
     * @throws IllegalArgumentException 当文件不满足校验条件时
     */
    private void verifyUploadFile(MultipartFile file) throws IllegalArgumentException {
        // 1. 基础校验
        if (file == null) {
            throw new IllegalArgumentException("上传文件不能为null");
        }

        if (file.isEmpty()) {
            throw new IllegalArgumentException("上传文件内容为空");
        }

        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null || originalFileName.trim().isEmpty()) {
            throw new IllegalArgumentException("上传的文件名不能为空或空白");
        }

        if (originalFileName.contains("..") || originalFileName.contains("/") || originalFileName.contains("\\")) {
            throw new IllegalArgumentException("文件名包含非法路径字符");
        }

        //todo 文件类型白名单校验
        //todo 文件大小限制校验
        //todo 文件名安全校验
        //todo 文件内容安全校验（可选，针对高危场景）
        log.info("文件校验通过: 文件名={}, 大小={}字节, 类型={}", file.getOriginalFilename(), file.getSize(), file.getContentType());
    }

    /**
     * 上传文件到MinIO对象存储
     *
     * @param file       上传的MultipartFile文件对象
     * @param objectName 文件在MinIO中存储的对象名称（可包含路径，如 "user-avatars/12345.jpg"）
     */
    private void uploadToMinio(MultipartFile file, String objectName) throws Exception {
        InputStream inputStream = file.getInputStream();
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .stream(inputStream, file.getSize(), -1) // -1表示使用默认分片大小(5MB)
                        .contentType(file.getContentType())
                        .build()
        );
    }

    /**
     * 从Minio中删除存储对象
     *
     * @param objectName 文件路由
     *
     */
    private void deleteFromMinio(String objectName) throws Exception {
        minioClient.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .build()
        );
    }

    /**
     * 上传文件
     *
     * @param file   上传的文件
     * @param userId 用户id
     * @return Map<Boolean, String> true-上传成功 string-文件名 false-上传失败 string-失败信息
     *
     */
    @Override
    public FileCreateResponse uploadFile(MultipartFile file, Long userId) {
        // 1. 确认Minio存储桶状态
        try {
            verifyMinioBucketExists();
        } catch (Exception e) {
            log.error("Minio存储桶发生错误:", e);
            throw new ServiceException(MINIO_BUCKET_EXIST_ERROR);
        }

        // 2. 校验文件
        try {
            verifyUploadFile(file);
        } catch (Exception e) {
            log.error("文件校验发生错误:", e);
            throw new ClientException(USER_FILE_VERIFY_ERROR);
        }

        // 3. 为原始文件名加上日期
        String fileNameWithDate = getFileNameWithTimestamp(file.getOriginalFilename());

        // 4. 获取上传到Minio存储桶的完整路径
        String objectName = userId + "/files/" + fileNameWithDate;

        // 5. 执行文件上传
        try {
            uploadToMinio(file, objectName);
        } catch (Exception e) {
            log.error("文件上传Minio发生错误:", e);
            throw new ServiceException(MINIO_BUCKET_UPLOAD_ERROR);
        }

        // 6. 创建数据项
        FileDO fileDO = FileDO.builder()
                .userId(userId)
                .filePath(objectName)
                .fileSize(file.getSize())
                .hashValue("")
                .build();

        // 6. 持久化文件元数据到数据库
        try {
            fileMapper.insert(fileDO);
            log.info("文件元数据保存成功，文件ID: {}", fileDO.getFileId());

            FileCreateResponse fileCreateResponse = new FileCreateResponse();
            fileCreateResponse.setSuccess(true);
            fileCreateResponse.setMessage("文件上传成功");
            fileCreateResponse.setFileId(fileDO.getFileId());
            return fileCreateResponse;
        } catch (Exception e) {
            log.error("保存文件元数据失败，用户ID: {}, 文件名: {}", userId, fileNameWithDate, e);
            throw new ServiceException(MYSQL_INSERT_ERROR);
        }
    }

    /**
     * 判断存储桶中的某个文件是否存在
     *
     * @param bucketName 存储桶名称
     * @param objectName 文件再存储桶中的路径名称
     * @return true-文件存在 false-文件不存在
     *
     */
    private boolean isFileExists(String bucketName, String objectName) {
        try {
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
            return true;
        } catch (Exception e) {
            log.error("查找存储桶={}, 文件={}, 失败", bucketName, objectName, e);
            return false;
        }
    }

    /**
     * 获取Minio中存储文件的下载路由
     *
     * @param fileDownloadRequest 文件下载请求体
     * @return fileDownloadResponse 文件下载返回体
     * @see FileDownloadRequest
     * @see FileDownloadResponse
     */
    @Override
    public FileDownloadResponse getFile(FileDownloadRequest fileDownloadRequest) {
        // 获取文件存储路径
        LambdaQueryWrapper<FileDO> fileQueryWrapper = new LambdaQueryWrapper<>();
        fileQueryWrapper.eq(FileDO::getFileId, fileDownloadRequest.getFileId())
                .eq(FileDO::getDelFlag, 0);
        FileDO fileDO = fileMapper.selectOne(fileQueryWrapper);
        String objectName = fileDO.getFilePath();

        // 确认Minio存储桶状态
        try {
            verifyMinioBucketExists();
        } catch (Exception e) {
            log.error("Minio存储桶发生错误:", e);
            throw new ServiceException(MINIO_BUCKET_EXIST_ERROR);
        }

        // 2. 确认文件存在
        if (isFileExists(bucketName, objectName)) {
            FileDownloadResponse fileDownloadResponse = new FileDownloadResponse();
            fileDownloadResponse.setSuccess(true);
            fileDownloadResponse.setMessage("获取下载链接成功");
            fileDownloadResponse.setDownloadUrl(endpoint + "/" + bucketName + "/" + objectName);
            return fileDownloadResponse;
        } else {
            throw new ServiceException(MINIO_FILE_EXIST_ERROR);
        }
    }

    /**
     * 从Minio中删除数据
     *
     * @param fileDeleteRequest 用户删除请求体
     * @return fileDeleteResponse 用户删除返回体
     * @see FileDeleteRequest
     * @see FileDeleteResponse
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public FileDeleteResponse deleteFile(FileDeleteRequest fileDeleteRequest) {
        // 查询待删除文件
        LambdaQueryWrapper<FileDO> fileQueryWrapper = new LambdaQueryWrapper<>();
        fileQueryWrapper.eq(FileDO::getFileId, fileDeleteRequest.getFileId())
                .eq(FileDO::getDelFlag, 0);
        FileDO fileDO = fileMapper.selectOne(fileQueryWrapper);

        // 获取对象存储路径
        String objectName = fileDO.getFilePath();

        // 2. 更新数据库：执行逻辑删除
        LambdaUpdateWrapper<FileDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(FileDO::getFileId, fileDeleteRequest.getFileId())
                .eq(FileDO::getDelFlag, 0) // 仅更新未删除的记录，避免重复操作
                .set(FileDO::getDelFlag, 1);

        int affectedRows;
        try {
            affectedRows = fileMapper.update(null, updateWrapper);
        } catch (Exception e) {
            log.error("更新数据库文件记录失败，文件路径：{}", objectName, e);
            throw new ServiceException(MYSQL_UPDATE_ERROR);
        }

        if (affectedRows == 0) {
            log.warn("尝试删除不存在的文件记录或重复删除，路径：{}", objectName);
            throw new ServiceException(MYSQL_ERROR);
        }

        // 4. 数据库更新成功后，尝试清理Minio物理文件。注意：此操作已不在数据库事务内，且失败不应回滚事务。
        try {
            // 二次确认存储桶和文件是否存在，避免不必要的删除请求
            verifyMinioBucketExists();
            if (isFileExists(bucketName, objectName)) {
                deleteFromMinio(objectName);
                log.info("Minio物理文件删除成功:{}", objectName);
            } else {
                // 文件已缺失，但数据库逻辑删除已完成，可视为成功或记录异常数据
                log.warn("数据库记录对应的Minio物理文件不存在，路径:{}", objectName);
            }
        } catch (Exception e) {
            log.error("Minio存储桶不存在，检查物理文件地址，文件路径：{}。需关注并手动清理。", objectName, e);
            throw new ServiceException(MINIO_BUCKET_EXIST_ERROR);
        }

        // 返回删除详情
        FileDeleteResponse fileDeleteResponse = new FileDeleteResponse();
        fileDeleteResponse.setSuccess(true);
        fileDeleteResponse.setMessage("删除成功");
        return fileDeleteResponse;
    }

    /**
     * 全量文件信息查询
     *
     * @param fileQueryRequest 文件信息详情查询请求体
     * @return fileQueryResponse 文件信息详情查询返回体
     * @see FileQueryRequest
     * @see FileQueryResponse
     *
     */
    @Override
    public FileQueryResponse queryFile(FileQueryRequest fileQueryRequest) {
        LambdaQueryWrapper<FileDO> fileQueryWrapper = new LambdaQueryWrapper<>();
        if (fileQueryRequest == null) {
            throw new ServiceException(SERVICE_ERROR);
        } else if (!(fileQueryRequest.getFileId() == null)) {
            // 仅查询fileId
            fileQueryWrapper.eq(FileDO::getFileId, fileQueryRequest.getFileId())
                    .eq(FileDO::getDelFlag, 0);
        } else if (!(fileQueryRequest.getUserId() == null) && !(fileQueryRequest.getTaskId() == null)) {
            // 查询 userId 和 taskId 组合
            fileQueryWrapper.eq(FileDO::getUserId, fileQueryRequest.getUserId())
                    .eq(FileDO::getTaskId, fileQueryRequest.getTaskId())
                    .eq(FileDO::getDelFlag, 0);
        } else if (!(fileQueryRequest.getTaskId() == null)) {
            // 仅查询 taskId
            fileQueryWrapper.eq(FileDO::getTaskId, fileQueryRequest.getTaskId())
                    .eq(FileDO::getDelFlag, 0);
        } else if (!(fileQueryRequest.getUserId() == null)) {
            // 仅查询 userId
            fileQueryWrapper.eq(FileDO::getUserId, fileQueryRequest.getUserId());
        } else {
            throw new ServiceException(SERVICE_ERROR);
        }
        List<FileDO> fileDOList = fileMapper.selectList(fileQueryWrapper);

        FileQueryResponse fileQueryResponse = new FileQueryResponse();
        fileQueryResponse.setFileDOList(fileDOList);
        return fileQueryResponse;
    }

    /**
     * 分页文件信息查询
     *
     * @param fileQueryRequest 文件信息详情查询请求体
     * @return IPage<FileDO>文件信息详情查询返回体
     * @see FileQueryRequest
     * @see FileQueryResponse
     *
     */
    @Override
    public IPage<FileDO> pageQueryFile(FileQueryRequest fileQueryRequest) {
        Page<FileDO> page = new Page<>(fileQueryRequest.getPageNum(), fileQueryRequest.getPageSize());

        LambdaQueryWrapper<FileDO> fileQueryWrapper = new LambdaQueryWrapper<>();
        if (!(fileQueryRequest.getFileId() == null)) {
            // 仅查询fileId
            fileQueryWrapper.eq(FileDO::getFileId, fileQueryRequest.getFileId())
                    .eq(FileDO::getDelFlag, 0);
        } else if (!(fileQueryRequest.getUserId() == null) && !(fileQueryRequest.getTaskId() == null)) {
            // 查询 userId 和 taskId 组合
            fileQueryWrapper.eq(FileDO::getUserId, fileQueryRequest.getUserId())
                    .eq(FileDO::getTaskId, fileQueryRequest.getTaskId())
                    .eq(FileDO::getDelFlag, 0);
        } else if (!(fileQueryRequest.getTaskId() == null)) {
            // 仅查询 taskId
            fileQueryWrapper.eq(FileDO::getTaskId, fileQueryRequest.getTaskId())
                    .eq(FileDO::getDelFlag, 0);
        } else if (!(fileQueryRequest.getUserId() == null)) {
            // 仅查询 userId
            fileQueryWrapper.eq(FileDO::getUserId, fileQueryRequest.getUserId());
        } else {
            throw new ServiceException(SERVICE_ERROR);
        }

        return fileMapper.selectPage(page, fileQueryWrapper);
    }
}
