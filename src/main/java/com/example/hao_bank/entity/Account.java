package com.example.hao_bank.entity;

import com.example.hao_bank.enums.AccountStatus;
import com.example.hao_bank.enums.AccountType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 帳戶實體類別
 * 對應資料庫中的 accounts 資料表
 *
 * 重要設計說明：
 * 1. @Version 用於「樂觀鎖」：當兩個執行緒同時修改同一筆資料時，
 *    Hibernate 會檢查版本號，若版本不一致則拋出 OptimisticLockException。
 * 2. 餘額 (balance) 使用 BigDecimal 而非 double，
 *    因為浮點數在金融計算中會有精度問題。
 * 3. 無參數建構子是 JPA 規範要求，Hibernate 透過它來建立實體實例。
 */
@Entity
@Table(name = "accounts")
public class Account {

    /** 主鍵，自動遞增 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 帳號（唯一）
     * 格式範例：SAV-20250217-00001（類型-日期-流水號）
     */
    @Column(name = "account_no", unique = true, nullable = false, length = 30)
    private String accountNo;

    /** 戶名（帳戶持有人姓名） */
    @Column(name = "account_name", nullable = false, length = 50)
    private String accountName;

    /**
     * 帳戶類型
     * @see AccountType
     * EnumType.STRING：在資料庫中存字串（如 "SAVINGS"）而非數字，更易讀
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;

    /**
     * 帳戶餘額
     * precision=15：總共 15 位數
     * scale=2：小數點後 2 位
     * 例如最大值：9,999,999,999,999.99
     */
    @Column(name = "balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal balance;

    /**
     * 帳戶狀態
     * @see AccountStatus
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private AccountStatus status;

    /** 身分證字號（用於身分識別） */
    @Column(name = "id_number", nullable = false, length = 20)
    private String idNumber;

    /** 聯絡電話 */
    @Column(name = "phone", length = 20)
    private String phone;

    /** 聯絡地址 */
    @Column(name = "address", length = 200)
    private String address;

    /**
     * 樂觀鎖版本號
     * 每次更新時 Hibernate 自動將版本號 +1
     * 若更新時版本號與讀取時不同，表示有其他交易已修改過此筆資料，
     * Hibernate 會拋出 OptimisticLockException，確保資料一致性
     */
    @Version
    @Column(name = "version")
    private Long version;

    /** 建立時間（自動填入，不可更新） */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /** 最後更新時間（每次修改自動更新） */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ============================================
    // 無參數建構子（JPA 規範要求）
    // ============================================
    public Account() {
    }

    // ============================================
    // 全參數建構子
    // ============================================
    public Account(Long id, String accountNo, String accountName, AccountType accountType,
                   BigDecimal balance, AccountStatus status, String idNumber,
                   String phone, String address, Long version,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.accountNo = accountNo;
        this.accountName = accountName;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
        this.idNumber = idNumber;
        this.phone = phone;
        this.address = address;
        this.version = version;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ============================================
    // Getter / Setter 方法
    // ============================================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }

    public AccountType getAccountType() { return accountType; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public AccountStatus getStatus() { return status; }
    public void setStatus(AccountStatus status) { this.status = status; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // ============================================
    // Builder 模式（建造者模式）
    // ============================================
    /**
     * 建造者模式讓你用鏈式呼叫的方式建立物件，例如：
     * Account account = Account.builder()
     *     .accountNo("SAV-20250217-00001")
     *     .accountName("王小明")
     *     .balance(new BigDecimal("10000"))
     *     .build();
     *
     * 好處：比巨大的建構子更易讀，且可以只設定需要的欄位
     */
    public static AccountBuilder builder() {
        return new AccountBuilder();
    }

    public static class AccountBuilder {
        private Long id;
        private String accountNo;
        private String accountName;
        private AccountType accountType;
        private BigDecimal balance;
        private AccountStatus status;
        private String idNumber;
        private String phone;
        private String address;
        private Long version;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public AccountBuilder id(Long id) { this.id = id; return this; }
        public AccountBuilder accountNo(String accountNo) { this.accountNo = accountNo; return this; }
        public AccountBuilder accountName(String accountName) { this.accountName = accountName; return this; }
        public AccountBuilder accountType(AccountType accountType) { this.accountType = accountType; return this; }
        public AccountBuilder balance(BigDecimal balance) { this.balance = balance; return this; }
        public AccountBuilder status(AccountStatus status) { this.status = status; return this; }
        public AccountBuilder idNumber(String idNumber) { this.idNumber = idNumber; return this; }
        public AccountBuilder phone(String phone) { this.phone = phone; return this; }
        public AccountBuilder address(String address) { this.address = address; return this; }
        public AccountBuilder version(Long version) { this.version = version; return this; }
        public AccountBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public AccountBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        /** 建立 Account 實例 */
        public Account build() {
            return new Account(id, accountNo, accountName, accountType, balance,
                    status, idNumber, phone, address, version, createdAt, updatedAt);
        }
    }
}
