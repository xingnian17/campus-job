package com.campusjob.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("student_info")
public class StudentInfo {

    @TableId(value = "student_id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String realName;
    private String studentNo;
    private String college;
    private String major;
    private String grade;
    private String skillTags;
    private String expectJob;
    private BigDecimal expectSalary;
    private String resume;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}