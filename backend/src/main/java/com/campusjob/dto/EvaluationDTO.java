package com.campusjob.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 评价提交：1 至 5 星
 */
@Data
public class EvaluationDTO {

    @NotNull(message = "请选择投递记录")
    private Long deliveryId;

    @NotNull(message = "请选择评分")
    @Min(value = 1, message = "评分最低 1 星")
    @Max(value = 5, message = "评分最高 5 星")
    private Integer score;

    private String content;
}