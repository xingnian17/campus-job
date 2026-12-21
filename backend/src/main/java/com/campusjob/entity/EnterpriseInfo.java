package com.campusjob.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("enterprise_info")
public class EnterpriseInfo {

    @TableId(value = "ent_id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String entName;
    private String contactName;
    private String contactPhone;
    private String address;
    private String licenseImg;
    private String intro;
    private Integer auditStatus;
    private String auditRemark;
    private LocalDateTime auditTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}