package com.campus.pet.common;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 统一分页返回：{ total, list, page, size }
 */
public record PageResult<T>(long total, List<T> list, int page, int size) {

    public static <T> PageResult<T> of(Page<T> page) {
        return new PageResult<>(page.getTotalElements(), page.getContent(),
                page.getNumber() + 1, page.getSize());
    }

    public static <T> PageResult<T> of(long total, List<T> list, int page, int size) {
        return new PageResult<>(total, list, page, size);
    }
}
