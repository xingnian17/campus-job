package com.campusjob.common;

import java.util.regex.Pattern;

/**
 * 通用字段校验：手机号格式等，纯函数便于单元测试
 */
public final class Validators {

    private static final Pattern PHONE = Pattern.compile("^1[3-9]\\d{9}$");

    private Validators() {
    }

    public static boolean isPhone(String value) {
        return value != null && PHONE.matcher(value).matches();
    }

    public static boolean isPasswordLengthOk(String value) {
        return value != null && value.length() >= 6;
    }
}
