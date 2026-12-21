package com.campusjob.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 分页参数归一化：页码兜底、单页上限 50
 */
class PageUtilTest {

    @Test
    @DisplayName("页码小于 1 时归一到 1")
    void normalizeCurrent() {
        assertEquals(1L, PageUtil.normalizeCurrent(0));
        assertEquals(1L, PageUtil.normalizeCurrent(-5));
        assertEquals(3L, PageUtil.normalizeCurrent(3));
    }

    @Test
    @DisplayName("每页条数为空或非法时回落到默认 10")
    void normalizeSizeDefault() {
        assertEquals(10L, PageUtil.normalizeSize(0));
        assertEquals(10L, PageUtil.normalizeSize(-1));
    }

    @Test
    @DisplayName("每页条数超过上限时截断为 50")
    void normalizeSizeMax() {
        assertEquals(50L, PageUtil.normalizeSize(100000));
        assertEquals(50L, PageUtil.normalizeSize(51));
        assertEquals(20L, PageUtil.normalizeSize(20));
    }

    @Test
    @DisplayName("构造出的分页对象使用归一化后的参数")
    void pageOf() {
        Page<Object> page = PageUtil.of(0, 100000);
        assertEquals(1L, page.getCurrent());
        assertEquals(50L, page.getSize());
    }
}
