package com.GJSMZ.patent.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

@Data
@TableName("ip_patent")
public class IpPatent implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "application_id")
    private Long applicationId;

    /** 知识产权名称 */
    private String ipName;

    /** 专利号/公开号 */
    private String patentCode;

    /** 发明人列表，JSON格式存储 */
    private String inventors;

    /** 发明人数量 */
    private Integer inventorCount;

    /** 第一发明人 */
    private String firstInventor;

    /** 技术领域 */
    private String technicalField;

    /** 申请费 */
    private BigDecimal applicationFee;

    /** 授权日 */
    private LocalDate authorizationDate;

    /** 到期日（保护期截止日） */
    private LocalDate expireDate;

    /** 权利主体（专利权人） */
    private String rightSubject;

    /** 专利状态 */
    private String patentState;

    /** 知识产权状态：1-私密，2-组员可查看，3-公开 */
    private Integer previewStatus;
}
