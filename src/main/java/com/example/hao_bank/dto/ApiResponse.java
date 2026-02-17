package com.example.hao_bank.dto;

/**
 * 統一 API 回應格式
 * 所有 API 回傳都使用此格式，方便前端統一處理
 *
 * 泛型 <T> 代表 data 欄位的型別，可以是任何物件
 * 例如：ApiResponse<Account> 表示 data 是 Account 物件
 *       ApiResponse<List<Account>> 表示 data 是帳戶列表
 *
 * 回傳範例（JSON）：
 * {
 *   "success": true,
 *   "message": "開戶成功",
 *   "data": { ... 帳戶資訊 ... }
 * }
 */
public class ApiResponse<T> {

    /** 是否成功 */
    private boolean success;

    /** 回應訊息（成功或錯誤描述） */
    private String message;

    /** 回應資料（可為 null） */
    private T data;

    // ============================================
    // 建構子
    // ============================================

    public ApiResponse() {
    }

    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    // ============================================
    // Getter / Setter
    // ============================================

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }

    // ============================================
    // 靜態工廠方法（方便快速建立回應）
    // ============================================

    /**
     * 快速建立成功回應（帶資料）
     * @param message 成功訊息
     * @param data 回傳資料
     * @return ApiResponse 實例
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    /**
     * 快速建立成功回應（不帶資料）
     * @param message 成功訊息
     * @return ApiResponse 實例
     */
    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(true, message, null);
    }

    /**
     * 快速建立失敗回應
     * @param message 錯誤訊息
     * @return ApiResponse 實例
     */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }
}
