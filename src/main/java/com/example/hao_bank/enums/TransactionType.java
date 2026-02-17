package com.example.hao_bank.enums;

/**
 * 交易類型列舉
 * 定義系統支援的所有交易種類
 */
public enum TransactionType {

    /** 存款：將現金存入帳戶 */
    DEPOSIT("存款"),

    /** 提款：從帳戶中提取現金 */
    WITHDRAWAL("提款"),

    /** 轉出：從本帳戶轉錢到其他帳戶（扣款方） */
    TRANSFER_OUT("轉出"),

    /** 轉入：從其他帳戶轉錢到本帳戶（收款方） */
    TRANSFER_IN("轉入");

    /** 交易類型的中文描述 */
    private final String description;

    TransactionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
