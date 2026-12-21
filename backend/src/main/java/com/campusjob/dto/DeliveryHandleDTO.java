package com.campusjob.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 投递处理：1 已查看 / 2 录用 / 3 拒绝
 */
@Data
public class DeliveryHandleDTO {

    @NotNull(message = "请选择处理结果")
    private Integer status;

    private String handleRemark;
}