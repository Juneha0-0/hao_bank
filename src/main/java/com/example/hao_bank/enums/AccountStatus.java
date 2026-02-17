package com.example.hao_bank.enums;

/**
 * 帳戶狀態列舉
 * 用於追蹤帳戶的生命週期狀態
 */
public enum AccountStatus {

    /** 啟用中：帳戶正常運作，可進行所有交易 */
    ACTIVE("啟用中"),

    /** 已凍結：帳戶暫時無法進行交易（例如：涉及爭議） */
    FROZEN("已凍結"),

    /** 已銷戶：帳戶已關閉，不可再進行任何操作 */
    CLOSED("已銷戶");

    /** 狀態的中文描述 */
    private final String description;

    AccountStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
