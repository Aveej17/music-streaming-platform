package com.jeeva.musicstreaming.common.exception;

import java.util.Set;

public class InvalidSortFieldException extends RuntimeException {

    public InvalidSortFieldException(
            String field,
            Set<String> allowedFields) {

        super("Invalid sort field '" + field +
                "'. Allowed fields: " + allowedFields);
    }
}