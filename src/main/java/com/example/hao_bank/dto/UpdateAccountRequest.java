package com.example.hao_bank.dto;

import jakarta.validation.constraints.Size;

/**
 * 帳戶資訊變更請求 DTO
 * 僅允許修改聯絡資訊（姓名、電話、地址），
 * 帳號、帳戶類型、餘額等核心欄位不可透過此 API 修改
 */
public class UpdateAccountRequest {

    /** 戶名（選填，若提供則更新） */
    @Size(min = 2, max = 50, message = "戶名長度須為 2~50 字")
    private String accountName;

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

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
