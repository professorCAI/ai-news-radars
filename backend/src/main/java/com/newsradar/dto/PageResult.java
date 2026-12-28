package com.newsradar.dto;

import java.util.List;
import java.util.function.Function;

/** 分页结果（不用 Spring 自带的 Page，返回结构更干净） */
public record PageResult<T>(List<T> content, long total, int page, int size) {

    public static <E, T> PageResult<T> of(org.springframework.data.domain.Page<E> p, Function<E, T> mapper) {
        return new PageResult<>(p.getContent().stream().map(mapper).toList(),
                p.getTotalElements(), p.getNumber(), p.getSize());
    }
}
