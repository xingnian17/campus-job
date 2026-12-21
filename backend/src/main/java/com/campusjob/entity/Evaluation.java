package com.campusjob.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("evaluation")
public class Evaluation {

    @TableId(value = "eval_id", type = IdType.AUTO)
    private Long id;
    private Long deliveryId;
    private Long fromUserId;
    private Long toUserId;
    private Integer direction;
    private Integer score;
    private String content;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}