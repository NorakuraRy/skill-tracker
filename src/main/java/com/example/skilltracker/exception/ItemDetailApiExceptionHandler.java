package com.example.skilltracker.exception;

import com.example.skilltracker.controller.ItemDetailApiController;
import com.example.skilltracker.dto.ApiErrorResponse;
import com.example.skilltracker.dto.ApiErrorResponse.FieldDetail;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * ItemDetailApiController 用のエラーハンドラ。
 * 既存の共通ハンドラがある場合は、そちらへ統合してよい。
 */
@RestControllerAdvice(assignableTypes = ItemDetailApiController.class)
public class ItemDetailApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ItemDetailApiExceptionHandler.class);

    private static final List<String> FIELD_ORDER = List.of("itemName", "itemTypeId", "isCompleted");
    private static final Map<String, String> FIELD_LABEL =
            Map.of("itemName", "項目名", "itemTypeId", "項目種別", "isCompleted", "完了状態");

    @ExceptionHandler(ItemBusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusiness(ItemBusinessException e, HttpServletRequest req) {
        ItemErrorCode code = e.getErrorCode();
        return build(code, e.getMessage(), req, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException e,
                                                             HttpServletRequest req) {
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparingInt(fe -> FIELD_ORDER.indexOf(fe.getField())))
                .toList();

        List<FieldDetail> details = fieldErrors.stream()
                .map(fe -> new FieldDetail(fe.getField(), toMessage(fe)))
                .toList();

        FieldError first = fieldErrors.get(0);
        ItemErrorCode code = "Size".equals(first.getCode()) ? ItemErrorCode.ERR_COM_002 : ItemErrorCode.ERR_COM_001;
        return build(code, toMessage(first), req, details);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(Exception e, HttpServletRequest req) {
        log.error("予期せぬエラー path={}", req.getRequestURI(), e);
        return build(ItemErrorCode.ERR_COM_004, ItemErrorCode.ERR_COM_004.format(), req, List.of());
    }

    private String toMessage(FieldError fe) {
        String label = FIELD_LABEL.getOrDefault(fe.getField(), fe.getField());
        return "Size".equals(fe.getCode())
                ? ItemErrorCode.ERR_COM_002.format(label, 50)
                : ItemErrorCode.ERR_COM_001.format(label);
    }

    private ResponseEntity<ApiErrorResponse> build(ItemErrorCode code, String message,
                                                   HttpServletRequest req, List<FieldDetail> errors) {
        HttpStatus status = code.getStatus();
        ApiErrorResponse body = ApiErrorResponse.of(
                status.value(), status.getReasonPhrase(), code.name(), message, req.getRequestURI(), errors);
        return ResponseEntity.status(status).body(body);
    }
}
