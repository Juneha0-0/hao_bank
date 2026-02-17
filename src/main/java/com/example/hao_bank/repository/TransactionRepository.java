package com.example.hao_bank.repository;

import com.example.hao_bank.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 交易記錄資料存取層
 * 主要提供交易記錄的查詢功能
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * 根據帳號查詢所有交易記錄，按建立時間降序排列（最新的在前面）
     * Spring Data JPA 自動生成：
     * SELECT * FROM transactions WHERE account_no = ? ORDER BY created_at DESC
     */
    List<Transaction> findByAccountNoOrderByCreatedAtDesc(String accountNo);

    /** 根據交易編號查詢（唯一） */
    Transaction findByTransactionNo(String transactionNo);
}
