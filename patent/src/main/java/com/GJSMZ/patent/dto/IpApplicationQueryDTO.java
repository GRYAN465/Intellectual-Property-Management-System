package com.GJSMZ.patent.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

@Data
@ParameterObject
@Schema(description = "知识产权申请查询DTO")
public class IpApplicationQueryDTO {

    @Schema(description = "申请ID")
    private Long applicationId;

    @Schema(description = "知识产权类型：1-专利，2-商标，3-著作权")
    private Integer ipType;

    @Schema(description = "知识产权名称（支持模糊查询）")
    private String ipName;

    @Schema(description = "申请人ID")
    private Long applicantId;

    @Schema(description = "申请部门ID")
    private Long applyDeptId;

    @Schema(description = "审批状态：0-待审核，1-已提交")
    private Integer approvalStatus;

    @Schema(description = "当前步骤：1-申请，2-组长审批，3-管理员审批")
    private Integer currentStep;

    @Schema(description = "开始时间（申请时间范围）",
            example = "2024-01-01 00:00:00",
            type = "string",
            format = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "结束时间（申请时间范围）",
            example = "2024-12-31 23:59:59",
            type = "string",
            format = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Schema(description = "页码", defaultValue = "1", minimum = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", defaultValue = "10", minimum = "1", maximum = "100")
    private Integer pageSize = 10;

    @Schema(description = "排序字段", allowableValues = {"application_id", "apply_time", "ip_name"})
    private String sortField = "apply_time";

    @Schema(description = "排序方向", allowableValues = {"asc", "desc"}, defaultValue = "desc")
    private String sortDirection = "desc";

    @Schema(description = "是否包含扩展信息", defaultValue = "false")
    private Boolean includeDetail = false;

    @Schema(description = "是否包含审批流程", defaultValue = "false")
    private Boolean includeProcess = false;

    @Schema(description = "是否包含文档", defaultValue = "false")
    private Boolean includeDocuments = false;
}