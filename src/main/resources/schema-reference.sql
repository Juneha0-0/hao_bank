-- ============================================
-- 浩銀行核心帳務系統 - 資料庫結構參考
-- ============================================
-- 注意：此檔案僅供參考，實際資料表由 JPA 自動建立
-- （因為 application.properties 中設定了 spring.jpa.hibernate.ddl-auto=update）
--
-- 如果你想手動建立資料庫和資料表，可以執行以下 SQL

-- 建立資料庫（如果不存在）
CREATE DATABASE IF NOT EXISTS hao_bank
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE hao_bank;

-- ============================================
-- 帳戶資料表
-- ============================================
CREATE TABLE IF NOT EXISTS accounts (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主鍵',
    account_no      VARCHAR(30)    NOT NULL UNIQUE COMMENT '帳號（唯一）',
    account_name    VARCHAR(50)    NOT NULL COMMENT '戶名',
    account_type    VARCHAR(20)    NOT NULL COMMENT '帳戶類型：SAVINGS/CHECKING/FIXED_DEPOSIT',
    balance         DECIMAL(15, 2) NOT NULL DEFAULT 0.00 COMMENT '餘額',
    status          VARCHAR(10)    NOT NULL DEFAULT 'ACTIVE' COMMENT '狀態：ACTIVE/FROZEN/CLOSED',
    id_number       VARCHAR(20)    NOT NULL COMMENT '身分證字號',
    phone           VARCHAR(20)    COMMENT '聯絡電話',
    address         VARCHAR(200)   COMMENT '聯絡地址',
    version         BIGINT         DEFAULT 0 COMMENT '樂觀鎖版本號',
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帳戶資料表';

-- ============================================
-- 交易記錄資料表
-- ============================================
CREATE TABLE IF NOT EXISTS transactions (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主鍵',
    transaction_no          VARCHAR(40)    NOT NULL UNIQUE COMMENT '交易編號（唯一）',
    account_no              VARCHAR(30)    NOT NULL COMMENT '關聯帳號',
    transaction_type        VARCHAR(20)    NOT NULL COMMENT '交易類型：DEPOSIT/WITHDRAWAL/TRANSFER_OUT/TRANSFER_IN',
    amount                  DECIMAL(15, 2) NOT NULL COMMENT '交易金額',
    balance_before          DECIMAL(15, 2) NOT NULL COMMENT '交易前餘額',
    balance_after           DECIMAL(15, 2) NOT NULL COMMENT '交易後餘額',
    counterpart_account_no  VARCHAR(30)    COMMENT '對方帳號（轉帳用）',
    description             VARCHAR(200)   COMMENT '摘要/備註',
    created_at              DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '交易時間',

    -- 索引：加速按帳號和時間查詢
    INDEX idx_account_no (account_no),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易記錄資料表';
