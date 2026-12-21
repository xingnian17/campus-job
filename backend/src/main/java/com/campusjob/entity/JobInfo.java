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
@TableName("job_info")
public class JobInfo {

    @TableId(value = "job_id", type = IdType.AUTO)
    private Long id;
    private Long entId;
    private String title;
    private String category;
    private BigDecimal salary;
    private Integer salaryUnit;
    private String workPlace;
    private String workTime;
    private Integer headCount;
    private String tag;
    private String description;
    private String requireText;
    private Integer auditStatus;
    private String auditRemark;
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}