package com.campusjob.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 找回密码：手机号 + 固定验证码 123456
 */
@Data
public class ResetPasswordDTO {

    @NotBlank(message = "请输入手机号")
    private String phone;

    @NotBlank(message = "请输入验证码")
    private String code;

    @NotBlank(message = "请输入新密码")
    private String newPassword;
}