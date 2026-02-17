package com.example.hao_bank.repository;

import com.example.hao_bank.entity.Account;
import com.example.hao_bank.enums.AccountStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 帳戶資料存取層（Repository）
 *
 * 繼承 JpaRepository 後自動獲得基本的 CRUD 方法：
 * - save()：新增或更新
 * - findById()：根據主鍵查詢
 * - findAll()：查詢所有
 * - deleteById()：根據主鍵刪除
 * 等等...
 *
 * 【重點】悲觀鎖 (Pessimistic Lock) 說明：
 * PESSIMISTIC_WRITE 會在 SQL 查詢後面加上 "FOR UPDATE"，
 * 這表示：「我正在讀取這筆資料，而且等一下要修改它，其他人先不要動」。
 *
 * 應用場景：
 * 當兩個人同時對同一帳戶提款時：
 *   1. 執行緒 A 執行 findByAccountNoWithLock → 鎖定該列資料
 *   2. 執行緒 B 也要執行 findByAccountNoWithLock → 被阻塞，等待 A 完成
 *   3. 執行緒 A 完成提款、提交事務 → 釋放鎖
 *   4. 執行緒 B 獲得鎖 → 讀到最新餘額 → 正確判斷餘額是否足夠
 *
 * 這樣就能防止「兩人同時提款導致餘額變負數」的問題。
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    /**
     * 根據帳號查詢帳戶（不加鎖，用於一般查詢）
     * Spring Data JPA 會自動根據方法名稱生成 SQL：
     * SELECT * FROM accounts WHERE account_no = ?
     */
    Optional<Account> findByAccountNo(String accountNo);

    /**
     * 根據帳號查詢帳戶（加悲觀鎖）
     * 用於需要修改餘額的操作（存款、提款、轉帳）
     *
     * @Lock(LockModeType.PESSIMISTIC_WRITE) 會生成：
     * SELECT * FROM accounts WHERE account_no = ? FOR UPDATE
     *
     * "FOR UPDATE" 會鎖定查詢到的資料列，直到當前事務結束才釋放
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.accountNo = :accountNo")
    Optional<Account> findByAccountNoWithLock(@Param("accountNo") String accountNo);

    /** 根據帳戶狀態查詢帳戶列表 */
    List<Account> findByStatus(AccountStatus status);

    /** 根據身分證字號查詢該人名下所有帳戶 */
    List<Account> findByIdNumber(String idNumber);

    /** 檢查帳號是否已存在 */
    boolean existsByAccountNo(String accountNo);
}
