package com.example.hao_bank.exception;

/**
 * 業務邏輯例外（Business Exception）
 *
 * 用於表示業務規則違反的情況，例如：
 * - 餘額不足
 * - 帳戶不存在
 * - 帳戶已銷戶
 * - 不能轉帳給自己
 *
 * 繼承 RuntimeException（非受檢例外），
 * 這樣在 Service 層拋出時不需要在方法簽名中宣告 throws，
 * 由全域例外處理器統一捕獲並回傳友善的錯誤訊息給前端。
 */
public class BizException extends RuntimeException {

    public BizException(String message) {
        super(message);
    }

    public BizException(String message, Throwable cause) {
        super(message, cause);
    }
}
