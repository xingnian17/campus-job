package com.campusjob.vo;

import com.campusjob.entity.EnterpriseInfo;
import com.campusjob.entity.StudentInfo;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProfileVO {

    private Long id;
    private String username;
    private Integer role;
    private String phone;
    private String email;
    private String avatar;
    private Integer status;
    private LocalDateTime createTime;

    /** 角色为 1 时返回 */
    private StudentInfo studentInfo;
    /** 角色为 2 时返回 */
    private EnterpriseInfo enterpriseInfo;
}