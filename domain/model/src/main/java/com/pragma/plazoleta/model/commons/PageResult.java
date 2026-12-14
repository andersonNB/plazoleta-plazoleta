package com.pragma.plazoleta.model.commons;


import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.exception.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PageResult<T> {

    private final List<T> content;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;


    public static void validate(int page, int size) {
        if (page < 0 || size <= 0) {
            throw new BusinessException(ErrorMessages.INVALID_PAGINATION);
        }

    }

}
