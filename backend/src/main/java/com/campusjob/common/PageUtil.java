package com.campusjob.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 分页参数归一化：页码最小 1，每页条数限制在 1~50，避免 size 传超大值一次拉全表
 */
public final class PageUtil {

    /** 单页最大条数 */
    public static final long MAX_SIZE = 50;
    /** 默认每页条数 */
    public static final long DEFAULT_SIZE = 10;

    private PageUtil() {
    }

    public static long normalizeCurrent(long current) {
        return current < 1 ? 1 : current;
    }

    public static long normalizeSize(long size) {
        if (size < 1) {
            return DEFAULT_SIZE;
        }
        return Math.min(size, MAX_SIZE);
    }

    public static <T> Page<T> of(long current, long size) {
        return new Page<>(normalizeCurrent(current), normalizeSize(size));
    }
}
