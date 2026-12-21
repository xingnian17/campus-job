package com.campusjob.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDTO {

    @NotBlank(message = "请输入登录账号")
    @Size(min = 4, max = 20, message = "账号长度需在 4 到 20 位之间")
    private String username;

    @NotBlank(message = "请输入密码")
    @Size(min = 6, max = 20, message = "密码长度需在 6 到 20 位之间")
    private String password;

    @NotNull(message = "请选择注册角色")
    private Integer role;

    private String phone;
    private String email;

    // 学生注册字段
    private String realName;
    private String studentNo;
    private String college;
    private String major;
    private String grade;

    // 企业注册字段
    private String entName;
    private String contactName;
    private String contactPhone;
    private String address;
}