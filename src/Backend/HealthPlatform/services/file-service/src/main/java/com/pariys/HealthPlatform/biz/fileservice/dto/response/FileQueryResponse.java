package com.pariys.HealthPlatform.biz.fileservice.dto.response;

import com.pariys.HealthPlatform.biz.fileservice.dao.entity.FileDO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileQueryResponse {
    List<FileDO> fileDOList;    // 文件列表
}
