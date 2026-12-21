package com.campusjob.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 手机号与密码长度校验
 */
class ValidatorsTest {

    @Test
    @DisplayName("合法手机号通过校验")
    void phoneOk() {
        assertTrue(Validators.isPhone("13800000011"));
        assertTrue(Validators.isPhone("13912345678"));
    }

    @Test
    @DisplayName("长度不对、前缀不对、含非数字的手机号被拒绝")
    void phoneBad() {
        assertFalse(Validators.isPhone(null));
        assertFalse(Validators.isPhone(""));
        assertFalse(Validators.isPhone("1380000001"));
        assertFalse(Validators.isPhone("138000000112"));
        assertFalse(Validators.isPhone("12800000011"));
        assertFalse(Validators.isPhone("1380000001a"));
    }

    @Test
    @DisplayName("密码长度至少 6 位")
    void passwordLength() {
        assertTrue(Validators.isPasswordLengthOk("123456"));
        assertFalse(Validators.isPasswordLengthOk("12345"));
        assertFalse(Validators.isPasswordLengthOk(null));
    }
}
