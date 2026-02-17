package com.example.hao_bank.enums;

/**
 * 帳戶類型列舉
 * 定義銀行支援的三種帳戶類型
 */
public enum AccountType {

    /** 儲蓄帳戶：一般存取款用途，有活期利息 */
    SAVINGS("儲蓄帳戶"),

    /** 支票帳戶：可開立支票，通常無利息或低利息 */
    CHECKING("支票帳戶"),

    /** 定期存款帳戶：固定期限存款，利率較高但提前解約有罰息 */
    FIXED_DEPOSIT("定期存款帳戶");

    /** 帳戶類型的中文描述 */
    private final String description;

    AccountType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
