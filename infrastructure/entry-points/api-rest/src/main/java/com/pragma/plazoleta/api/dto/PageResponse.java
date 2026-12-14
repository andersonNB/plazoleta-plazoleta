package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.model.commons.PageResult;

import java.util.List;
import java.util.function.Function;

public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <E, T> PageResponse<T> from(PageResult<E> result, Function<E, T> mapper) {
        return new PageResponse<>(
                result.getContent().stream().map(mapper).toList(),
                result.getPage(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }

}
