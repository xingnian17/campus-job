package com.campusjob.common;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 分页响应结构：records / total / current / size
 */
@Data
public class PageResult<T> {

    private List<T> records = new ArrayList<>();
    private Long total = 0L;
    private Long current = 1L;
    private Long size = 10L;

    public PageResult() {
    }

    public PageResult(List<T> records, Long total, Long current, Long size) {
        this.records = records;
        this.total = total;
        this.current = current;
        this.size = size;
    }

    public static <T> PageResult<T> of(List<T> records, Long total, Long current, Long size) {
        return new PageResult<>(records, total, current, size);
    }
}