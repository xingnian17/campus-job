package com.campusjob.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 审核请求：企业审核与岗位审核共用
 */
@Data
public class AuditDTO {

    @NotNull(message = "请选择审核结果")
    private Integer auditStatus;

    private String auditRemark;
}