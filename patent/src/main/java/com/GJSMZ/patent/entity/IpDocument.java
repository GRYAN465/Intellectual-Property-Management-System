package com.GJSMZ.patent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * ip文件类
 * @author zhuyixin
 */
@Data
@TableName("ip_document")
public class IpDocument {
    /**
     * 文件id，唯一辨识
     */
    @TableId(type = IdType.AUTO)
    private Integer docId;

    /**
     * 关联ip的id
     */
    private int ipId;

    /**
     * 文档名
     */
    private String docName;

    /**
     * 文档扩展名
     */
    private String docType;

    /**
     * 文档存放地址
     */
    private String docUrl;

    /**
     * 文档大小
     */
    private int docSize;

    /**
     * 上传者id
     */
    private String uploadUserId;

    /**
     * ip状态
     */
    private int ipState;

    /**
     * 文件隐私状态
     */
    private int previewStatus;
}
