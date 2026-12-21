package com.campusjob.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("job_delivery")
public class JobDelivery {

    @TableId(value = "delivery_id", type = IdType.AUTO)
    private Long id;
    private Long jobId;
    private Long studentId;
    private Long entId;
    private Integer status;
    private String applyRemark;
    private String handleRemark;
    private LocalDateTime applyTime;
    private LocalDateTime handleTime;
}