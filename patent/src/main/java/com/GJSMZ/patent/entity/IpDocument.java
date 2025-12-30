package com.GJSMZ.patent.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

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
    private int docId;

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
    private String userId;

    /**
     * 上传时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date uploadTime;

    /**
     * 文件隐私状态
     */
    private int status;
}
