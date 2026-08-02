package com.jeeva.musicstreaming.common.validation;

import com.jeeva.musicstreaming.common.exception.InvalidSortFieldException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class PageableValidator {

    private PageableValidator() {
    }

    public static void validateSortFields(
            Pageable pageable,
            Set<String> allowedFields) {

        for (Sort.Order order : pageable.getSort()) {

            if (!allowedFields.contains(order.getProperty())) {
                throw new InvalidSortFieldException(
                        order.getProperty(),
                        allowedFields
                );
            }
        }
    }
}