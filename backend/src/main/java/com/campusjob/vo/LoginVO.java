package com.campusjob.vo;

import lombok.Data;

@Data
public class LoginVO {

    private String token;
    private Integer role;
    private Long userId;
    private String username;
    /** 学生真实姓名或企业名称，用于顶部栏展示 */
    private String name;
    private String avatar;
}