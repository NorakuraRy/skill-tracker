package com.example.skilltracker.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** API設計書「3.2 エラーレスポンス共通フォーマット」。 */
public record ApiErrorResponse(
        String timestamp,
        int status,
        String error,
        String code,
        String message,
        String path,
        List<FieldDetail> errors) {

    public record FieldDetail(String field, String message) {
    }

    public static ApiErrorResponse of(int status, String error, String code, String message,
                                      String path, List<FieldDetail> errors) {
        String now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        return new ApiErrorResponse(now, status, error, code, message, path, errors);
    }
}
