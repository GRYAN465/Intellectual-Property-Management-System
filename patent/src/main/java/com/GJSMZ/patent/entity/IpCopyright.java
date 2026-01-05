package com.GJSMZ.patent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@TableName("ip_copyright")
public class IpCopyright implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "application_id")
    private Long applicationId;

    /** 知识产权名称 */
    private String ipName;

    /** 作品类型：1-文字，2-口述，…14-软件 */
    private Integer workType;

    /** 作者列表 */
    private String authors;

    /** 作者数量 */
    private Integer authorCount;

    /** 第一作者 */
    private String firstAuthor;

    /** 著作权人（权利主体） */
    private String copyrightOwner;

    /** 权利人类型：1-自然人，2-法人，3-其他组织 */
    private Integer ownerType;

    /** 保护期限（年） */
    private Integer protectionPeriod;

    /** 代理机构名称 */
    private String agencyName;

    /** 代理人姓名 */
    private String agentName;

    /** 登记费 */
    private BigDecimal registrationFee;

    /** 发表日 */
    private LocalDate publishDate;

    /** 到期日（保护期截止日） */
    private LocalDate expireDate;

    /** 是否过期 1-过期 0-未过期*/
    private Integer copyrightState;

    /** 知识产权状态：1-私密，2-组员可查看，3-公开 */
    private Integer previewStatus;
    /* 备注 */
    private String remark;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
