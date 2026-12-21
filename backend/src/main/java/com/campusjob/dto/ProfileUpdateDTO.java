package com.campusjob.dto;

import lombok.Data;

/**
 * 个人信息修改：手机号、邮箱、头像
 */
@Data
public class ProfileUpdateDTO {

    private String phone;
    private String email;
    private String avatar;
}