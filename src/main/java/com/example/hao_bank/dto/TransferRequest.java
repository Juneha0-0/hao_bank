package com.example.hao_bank.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * 轉帳請求 DTO
 * 用於帳戶間的轉帳操作
 *
 * 轉帳涉及兩個帳戶：
 * - fromAccountNo（轉出帳戶）：餘額減少
 * - toAccountNo（轉入帳戶）：餘額增加
 * 這兩個操作必須在同一個事務中完成，確保一致性
 */
public class TransferRequest {

    /** 轉出帳號（扣款方）：必填 */
    @NotBlank(message = "轉出帳號不能為空")
    private String fromAccountNo;

    /** 轉入帳號（收款方）：必填 */
    @NotBlank(message = "轉入帳號不能為空")
    private String toAccountNo;

    /** 轉帳金額：必須大於 0 */
    @NotNull(message = "轉帳金額不能為空")
    @DecimalMin(value = "0.01", message = "轉帳金額必須大於 0")
    private BigDecimal amount;

    /** 轉帳摘要/備註（選填） */
    @Size(max = 200, message = "摘要長度不能超過 200 字")
    private String description;

    // ============================================
    // Getter / Setter
    // ============================================

    public String getFromAccountNo() { return fromAccountNo; }
    public void setFromAccountNo(String fromAccountNo) { this.fromAccountNo = fromAccountNo; }

    public String getToAccountNo() { return toAccountNo; }
    public void setToAccountNo(String toAccountNo) { this.toAccountNo = toAccountNo; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
