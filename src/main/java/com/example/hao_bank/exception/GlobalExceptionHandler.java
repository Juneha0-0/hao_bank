package com.example.hao_bank.exception;

import com.example.hao_bank.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全域例外處理器
 *
 * @RestControllerAdvice 是 Spring 提供的全域例外攔截機制：
 * 當 Controller 層拋出例外時，會自動被這裡的對應 Handler 捕獲，
 * 轉換成統一的 API 回應格式回傳給前端。
 *
 * 這樣做的好處：
 * 1. Controller 和 Service 不需要處處 try-catch
 * 2. 所有錯誤回應格式統一，前端容易處理
 * 3. 集中管理錯誤日誌
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 處理業務邏輯例外
     * 例如：餘額不足、帳戶不存在等
     * 回傳 HTTP 400（Bad Request）
     */
    @ExceptionHandler(BizException.class)
    public ResponseEntity<ApiResponse<Void>> handleBizException(BizException e) {
        log.warn("業務例外：{}", e.getMessage());
        return ResponseEntity
                .badRequest()
                .body(ApiResponse.error(e.getMessage()));
    }

    /**
     * 處理參數驗證失敗例外
     * 當 @Valid 驗證不通過時觸發（例如：金額為負數、戶名為空等）
     * 將所有驗證錯誤訊息合併成一個字串回傳
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException e) {
        // 收集所有欄位的驗證錯誤訊息，用逗號分隔
        String errorMessage = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("參數驗證失敗：{}", errorMessage);
        return ResponseEntity
                .badRequest()
                .body(ApiResponse.error(errorMessage));
    }

    /**
     * 處理所有未預期的例外（兜底處理）
     * 回傳 HTTP 500（Internal Server Error）
     * 不將詳細錯誤暴露給前端，僅記錄到日誌
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception e) {
        log.error("系統異常", e);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("系統發生異常，請稍後再試"));
    }
}
