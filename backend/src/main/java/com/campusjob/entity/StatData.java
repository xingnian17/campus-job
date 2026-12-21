package com.campusjob.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("stat_data")
public class StatData {

    @TableId(value = "stat_id", type = IdType.AUTO)
    private Long id;
    private LocalDate statDate;
    private Integer studentCount;
    private Integer enterpriseCount;
    private Integer jobCount;
    private Integer deliveryCount;
    private Integer hireCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}