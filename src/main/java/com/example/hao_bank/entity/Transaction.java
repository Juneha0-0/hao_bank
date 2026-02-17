package com.example.hao_bank.entity;

import com.example.hao_bank.enums.TransactionType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易記錄實體類別
 * 對應資料庫中的 transactions 資料表
 *
 * 設計說明：
 * 1. 交易記錄是「只寫」（Write-Only）的，建立後不應該修改或刪除，
 *    這是金融系統的基本原則——所有操作都必須留下完整的審計軌跡。
 * 2. 記錄了交易前後的餘額，方便對帳和審計。
 * 3. 轉帳交易會產生兩筆記錄：轉出方（TRANSFER_OUT）和轉入方（TRANSFER_IN），
 *    透過 counterpartAccountNo 關聯對方帳號。
 */
@Entity
@Table(name = "transactions", indexes = {
        // 建立索引加速按帳號查詢交易記錄
        @Index(name = "idx_account_no", columnList = "account_no"),
        // 建立索引加速按交易時間排序
        @Index(name = "idx_created_at", columnList = "created_at")
})
public class Transaction {

    /** 主鍵，自動遞增 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 交易編號（唯一）
     * 格式範例：TXN-20250217-143052-00001（TXN-日期-時間-流水號）
     */
    @Column(name = "transaction_no", unique = true, nullable = false, length = 40)
    private String transactionNo;

    /** 關聯的帳號（發生交易的帳戶） */
    @Column(name = "account_no", nullable = false, length = 30)
    private String accountNo;

    /**
     * 交易類型
     * @see TransactionType
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 20)
    private TransactionType transactionType;

    /** 交易金額（正數） */
    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    /** 交易前餘額（用於審計追蹤） */
    @Column(name = "balance_before", nullable = false, precision = 15, scale = 2)
    private BigDecimal balanceBefore;

    /** 交易後餘額（用於審計追蹤） */
    @Column(name = "balance_after", nullable = false, precision = 15, scale = 2)
    private BigDecimal balanceAfter;

    /**
     * 對方帳號（僅轉帳交易使用）
     * 存款和提款時此欄位為 null
     */
    @Column(name = "counterpart_account_no", length = 30)
    private String counterpartAccountNo;

    /** 交易摘要/備註 */
    @Column(name = "description", length = 200)
    private String description;

    /** 交易建立時間（不可修改） */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ============================================
    // 無參數建構子（JPA 規範要求）
    // ============================================
    public Transaction() {
    }

    // ============================================
    // 全參數建構子
    // ============================================
    public Transaction(Long id, String transactionNo, String accountNo,
                       TransactionType transactionType, BigDecimal amount,
                       BigDecimal balanceBefore, BigDecimal balanceAfter,
                       String counterpartAccountNo, String description,
                       LocalDateTime createdAt) {
        this.id = id;
        this.transactionNo = transactionNo;
        this.accountNo = accountNo;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceBefore = balanceBefore;
        this.balanceAfter = balanceAfter;
        this.counterpartAccountNo = counterpartAccountNo;
        this.description = description;
        this.createdAt = createdAt;
    }

    // ============================================
    // Getter / Setter
    // ============================================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTransactionNo() { return transactionNo; }
    public void setTransactionNo(String transactionNo) { this.transactionNo = transactionNo; }

    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }

    public TransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getBalanceBefore() { return balanceBefore; }
    public void setBalanceBefore(BigDecimal balanceBefore) { this.balanceBefore = balanceBefore; }

    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(BigDecimal balanceAfter) { this.balanceAfter = balanceAfter; }

    public String getCounterpartAccountNo() { return counterpartAccountNo; }
    public void setCounterpartAccountNo(String counterpartAccountNo) { this.counterpartAccountNo = counterpartAccountNo; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // ============================================
    // Builder 模式
    // ============================================
    public static TransactionBuilder builder() {
        return new TransactionBuilder();
    }

    public static class TransactionBuilder {
        private Long id;
        private String transactionNo;
        private String accountNo;
        private TransactionType transactionType;
        private BigDecimal amount;
        private BigDecimal balanceBefore;
        private BigDecimal balanceAfter;
        private String counterpartAccountNo;
        private String description;
        private LocalDateTime createdAt;

        public TransactionBuilder id(Long id) { this.id = id; return this; }
        public TransactionBuilder transactionNo(String transactionNo) { this.transactionNo = transactionNo; return this; }
        public TransactionBuilder accountNo(String accountNo) { this.accountNo = accountNo; return this; }
        public TransactionBuilder transactionType(TransactionType transactionType) { this.transactionType = transactionType; return this; }
        public TransactionBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public TransactionBuilder balanceBefore(BigDecimal balanceBefore) { this.balanceBefore = balanceBefore; return this; }
        public TransactionBuilder balanceAfter(BigDecimal balanceAfter) { this.balanceAfter = balanceAfter; return this; }
        public TransactionBuilder counterpartAccountNo(String counterpartAccountNo) { this.counterpartAccountNo = counterpartAccountNo; return this; }
        public TransactionBuilder description(String description) { this.description = description; return this; }
        public TransactionBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        /** 建立 Transaction 實例 */
        public Transaction build() {
            return new Transaction(id, transactionNo, accountNo, transactionType,
                    amount, balanceBefore, balanceAfter, counterpartAccountNo,
                    description, createdAt);
        }
    }
}
