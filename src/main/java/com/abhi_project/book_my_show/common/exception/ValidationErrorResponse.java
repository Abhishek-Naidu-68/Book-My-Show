
package com.abhi_project.book_my_show.common.exception;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ValidationErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, List<String>> fieldErrors) {
}
