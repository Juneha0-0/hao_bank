package com.example.hao_bank.dto;

import com.example.hao_bank.enums.AccountType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * 開戶請求 DTO（Data Transfer Object）
 *
 * DTO 的作用：
 * 1. 將前端傳來的 JSON 資料映射為 Java 物件
 * 2. 透過 @Valid 搭配驗證註解，在 Controller 層自動驗證資料合法性
 * 3. 隔離 Entity 與外部請求，避免直接暴露資料庫結構
 *
 * 驗證註解說明：
 * - @NotBlank：字串不能為 null 且不能為空白
 * - @NotNull：欄位不能為 null
 * - @DecimalMin：數值最小值限制
 * - @Size：字串長度限制
 */
public class CreateAccountRequest {

    /** 戶名：必填，長度 2~50 字 */
    @NotBlank(message = "戶名不能為空")
    @Size(min = 2, max = 50, message = "戶名長度須為 2~50 字")
    private String accountName;

    /** 帳戶類型：必填 */
    @NotNull(message = "帳戶類型不能為空")
    private AccountType accountType;

    /** 初始存款金額：必須 >= 0 */
    @NotNull(message = "初始存款金額不能為空")
    @DecimalMin(value = "0.00", message = "初始存款金額不能為負數")
    private BigDecimal initialBalance;

    /** 身分證字號：必填 */
    @NotBlank(message = "身分證字號不能為空")
    @Size(max = 20, message = "身分證字號長度不能超過 20 字")
    private String idNumber;

    /** 聯絡電話（選填） */
    @Size(max = 20, message = "電話長度不能超過 20 字")
    private String phone;

    /** 聯絡地址（選填） */
    @Size(max = 200, message = "地址長度不能超過 200 字")
    private String address;

    // ============================================
    // Getter / Setter
    // ============================================

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }

    public AccountType getAccountType() { return accountType; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }

    public BigDecimal getInitialBalance() { return initialBalance; }
    public void setInitialBalance(BigDecimal initialBalance) { this.initialBalance = initialBalance; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
