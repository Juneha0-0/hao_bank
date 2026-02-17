package com.example.hao_bank.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * 存款/提款交易請求 DTO
 * 用於單一帳戶的存款或提款操作
 */
public class TransactionRequest {

    /** 帳號：必填 */
    @NotBlank(message = "帳號不能為空")
    private String accountNo;

    /** 交易金額：必須大於 0 */
    @NotNull(message = "金額不能為空")
    @DecimalMin(value = "0.01", message = "交易金額必須大於 0")
    private BigDecimal amount;

    /** 交易摘要/備註（選填） */
    @Size(max = 200, message = "摘要長度不能超過 200 字")
    private String description;

    // ============================================
    // Getter / Setter
    // ============================================

    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
