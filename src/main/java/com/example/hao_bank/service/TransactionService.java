package com.example.hao_bank.service;

import com.example.hao_bank.dto.TransactionRequest;
import com.example.hao_bank.dto.TransferRequest;
import com.example.hao_bank.entity.Account;
import com.example.hao_bank.entity.Transaction;
import com.example.hao_bank.enums.AccountStatus;
import com.example.hao_bank.enums.TransactionType;
import com.example.hao_bank.exception.BizException;
import com.example.hao_bank.repository.AccountRepository;
import com.example.hao_bank.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 交易處理服務層
 *
 * 這是整個系統最核心的部分，負責處理所有金融交易。
 *
 * ============================================
 * 【核心概念一：事務一致性（Transaction Consistency）】
 * ============================================
 * 以轉帳為例：A 轉 1000 元給 B
 *   步驟1：A 的餘額 -1000
 *   步驟2：B 的餘額 +1000
 *
 * 如果步驟1成功但步驟2失敗（例如系統當機），
 * A 的錢就「消失」了——這是絕對不能接受的！
 *
 * 解決方案：使用 @Transactional 將兩個步驟包在同一個「事務」中：
 * - 兩個步驟都成功 → 一起提交（commit）
 * - 任一步驟失敗 → 全部回滾（rollback），恢復到操作前的狀態
 * 這就是 ACID 中的「原子性（Atomicity）」。
 *
 * ============================================
 * 【核心概念二：併發控制（Concurrency Control）】
 * ============================================
 * 假設帳戶餘額 1000 元，甲和乙同時各提款 800 元：
 *
 * 【沒有鎖的情況（危險！）】
 *   甲讀取餘額 → 1000（夠提 800）
 *   乙讀取餘額 → 1000（也夠提 800）← 讀到的是舊值！
 *   甲提款成功 → 餘額變 200
 *   乙提款成功 → 餘額變 200  ← 錯誤！應該餘額不足才對！
 *   結果：提了 1600 元，但帳戶只有 1000 元
 *
 * 【使用悲觀鎖的情況（安全）】
 *   甲讀取餘額並加鎖（FOR UPDATE）→ 1000（鎖定這筆資料）
 *   乙嘗試讀取 → 被阻塞，等待甲完成
 *   甲提款成功 → 餘額變 200 → 提交事務 → 釋放鎖
 *   乙獲得鎖，讀取餘額 → 200（最新值）→ 800 > 200 → 餘額不足！拒絕！
 *   結果：只提了 800 元，完全正確
 */
@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    /** 交易編號流水號（執行緒安全） */
    private final AtomicLong txnSequence = new AtomicLong(1);

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    /** 建構子注入兩個 Repository */
    public TransactionService(AccountRepository accountRepository,
                              TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    /**
     * 存款操作
     *
     * 流程：
     * 1. 使用悲觀鎖查詢帳戶（防止併發問題）
     * 2. 驗證帳戶狀態
     * 3. 增加餘額
     * 4. 記錄交易明細
     *
     * @param request 存款請求（包含帳號、金額、摘要）
     * @return 交易記錄
     */
    @Transactional
    public Transaction deposit(TransactionRequest request) {
        log.info("存款請求：帳號={}，金額={}", request.getAccountNo(), request.getAmount());

        // 1. 使用悲觀鎖查詢帳戶
        //    findByAccountNoWithLock 會執行 SELECT ... FOR UPDATE
        //    鎖定該筆資料，防止其他交易同時修改
        Account account = accountRepository.findByAccountNoWithLock(request.getAccountNo())
                .orElseThrow(() -> new BizException("帳戶不存在：" + request.getAccountNo()));

        // 2. 檢查帳戶狀態（已銷戶或凍結的帳戶不能存款）
        validateAccountActive(account);

        // 3. 記錄交易前餘額（用於審計）
        BigDecimal balanceBefore = account.getBalance();

        // 4. 增加餘額
        BigDecimal balanceAfter = balanceBefore.add(request.getAmount());
        account.setBalance(balanceAfter);
        accountRepository.save(account);

        // 5. 建立並儲存交易記錄
        Transaction transaction = buildTransaction(
                account.getAccountNo(),
                TransactionType.DEPOSIT,
                request.getAmount(),
                balanceBefore,
                balanceAfter,
                null,
                request.getDescription() != null ? request.getDescription() : "現金存款"
        );
        Transaction saved = transactionRepository.save(transaction);

        log.info("存款成功：帳號={}，金額={}，餘額 {} → {}",
                account.getAccountNo(), request.getAmount(), balanceBefore, balanceAfter);
        return saved;
    }

    /**
     * 提款操作
     *
     * 【併發控制的關鍵場景】
     * 此方法使用悲觀鎖確保：即使兩人同時對同一帳戶提款，
     * 也不會出現餘額變負數的問題。
     *
     * 流程：
     * 1. 悲觀鎖查詢帳戶 → 鎖定資料列
     * 2. 驗證帳戶狀態
     * 3. 檢查餘額是否足夠（在鎖的保護下讀取，保證讀到最新值）
     * 4. 扣減餘額
     * 5. 記錄交易明細
     * 6. 提交事務 → 釋放鎖
     *
     * @param request 提款請求
     * @return 交易記錄
     */
    @Transactional
    public Transaction withdraw(TransactionRequest request) {
        log.info("提款請求：帳號={}，金額={}", request.getAccountNo(), request.getAmount());

        // 1. 悲觀鎖查詢 —— 這是防止併發超額提款的關鍵！
        Account account = accountRepository.findByAccountNoWithLock(request.getAccountNo())
                .orElseThrow(() -> new BizException("帳戶不存在：" + request.getAccountNo()));

        // 2. 檢查帳戶狀態
        validateAccountActive(account);

        // 3. 檢查餘額是否足夠
        //    因為有悲觀鎖的保護，此時讀到的餘額一定是最新的
        //    其他想要操作同一帳戶的交易會被阻塞，直到此事務完成
        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BizException(
                    String.format("餘額不足！目前餘額：%s，提款金額：%s",
                            account.getBalance(), request.getAmount()));
        }

        // 4. 扣減餘額
        BigDecimal balanceBefore = account.getBalance();
        BigDecimal balanceAfter = balanceBefore.subtract(request.getAmount());
        account.setBalance(balanceAfter);
        accountRepository.save(account);

        // 5. 記錄交易
        Transaction transaction = buildTransaction(
                account.getAccountNo(),
                TransactionType.WITHDRAWAL,
                request.getAmount(),
                balanceBefore,
                balanceAfter,
                null,
                request.getDescription() != null ? request.getDescription() : "現金提款"
        );
        Transaction saved = transactionRepository.save(transaction);

        log.info("提款成功：帳號={}，金額={}，餘額 {} → {}",
                account.getAccountNo(), request.getAmount(), balanceBefore, balanceAfter);
        return saved;
    }

    /**
     * 轉帳操作
     *
     * 【事務一致性的關鍵場景】
     * 整個方法在同一個 @Transactional 事務中執行：
     * - A 扣錢和 B 加錢必須同時成功或同時失敗
     * - 任何一步失敗，整個操作自動回滾
     *
     * 【防止死鎖（Deadlock）的技巧】
     * 假設 A→B 和 B→A 同時發生：
     *   交易1：鎖 A → 嘗試鎖 B（等待交易2釋放）
     *   交易2：鎖 B → 嘗試鎖 A（等待交易1釋放）
     *   結果：互相等待 → 死鎖！
     *
     * 解決方案：按帳號字母順序加鎖，確保所有交易的加鎖順序一致
     *   交易1：鎖 A → 鎖 B（按順序）
     *   交易2：鎖 A → 鎖 B（也按順序）← 交易2 會等交易1 先完成
     *   結果：不會死鎖
     *
     * @param request 轉帳請求（包含轉出帳號、轉入帳號、金額）
     * @return 轉出方的交易記錄
     */
    @Transactional
    public Transaction transfer(TransferRequest request) {
        log.info("轉帳請求：{} → {}，金額={}",
                request.getFromAccountNo(), request.getToAccountNo(), request.getAmount());

        // 0. 不能轉帳給自己
        if (request.getFromAccountNo().equals(request.getToAccountNo())) {
            throw new BizException("不能轉帳給自己");
        }

        // 1. 按帳號排序後依序加鎖（防止死鎖）
        Account fromAccount;
        Account toAccount;

        if (request.getFromAccountNo().compareTo(request.getToAccountNo()) < 0) {
            // fromAccountNo 字母序較小，先鎖 from 再鎖 to
            fromAccount = accountRepository.findByAccountNoWithLock(request.getFromAccountNo())
                    .orElseThrow(() -> new BizException("轉出帳戶不存在：" + request.getFromAccountNo()));
            toAccount = accountRepository.findByAccountNoWithLock(request.getToAccountNo())
                    .orElseThrow(() -> new BizException("轉入帳戶不存在：" + request.getToAccountNo()));
        } else {
            // toAccountNo 字母序較小，先鎖 to 再鎖 from
            toAccount = accountRepository.findByAccountNoWithLock(request.getToAccountNo())
                    .orElseThrow(() -> new BizException("轉入帳戶不存在：" + request.getToAccountNo()));
            fromAccount = accountRepository.findByAccountNoWithLock(request.getFromAccountNo())
                    .orElseThrow(() -> new BizException("轉出帳戶不存在：" + request.getFromAccountNo()));
        }

        // 2. 驗證兩個帳戶的狀態
        validateAccountActive(fromAccount);
        validateAccountActive(toAccount);

        // 3. 檢查轉出帳戶餘額是否足夠
        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BizException(
                    String.format("餘額不足！目前餘額：%s，轉帳金額：%s",
                            fromAccount.getBalance(), request.getAmount()));
        }

        // ============================================
        // 4. 執行轉帳（這兩個操作在同一個事務中，保證一致性）
        // ============================================

        // 4a. 轉出帳戶扣款
        BigDecimal fromBefore = fromAccount.getBalance();
        BigDecimal fromAfter = fromBefore.subtract(request.getAmount());
        fromAccount.setBalance(fromAfter);
        accountRepository.save(fromAccount);

        // 4b. 轉入帳戶加款
        BigDecimal toBefore = toAccount.getBalance();
        BigDecimal toAfter = toBefore.add(request.getAmount());
        toAccount.setBalance(toAfter);
        accountRepository.save(toAccount);

        // 如果上面任一步驟拋出例外，整個事務會回滾：
        // fromAccount 和 toAccount 的餘額都會恢復到操作前的狀態

        // 5. 記錄轉出方的交易明細
        String desc = request.getDescription() != null ? request.getDescription() : "帳戶轉帳";
        Transaction fromTransaction = buildTransaction(
                fromAccount.getAccountNo(),
                TransactionType.TRANSFER_OUT,
                request.getAmount(),
                fromBefore,
                fromAfter,
                toAccount.getAccountNo(),
                desc + "（轉出至 " + toAccount.getAccountNo() + "）"
        );
        transactionRepository.save(fromTransaction);

        // 6. 記錄轉入方的交易明細
        Transaction toTransaction = buildTransaction(
                toAccount.getAccountNo(),
                TransactionType.TRANSFER_IN,
                request.getAmount(),
                toBefore,
                toAfter,
                fromAccount.getAccountNo(),
                desc + "（從 " + fromAccount.getAccountNo() + " 轉入）"
        );
        transactionRepository.save(toTransaction);

        log.info("轉帳成功：{} (-{}) → {} (+{})，餘額 {} → {} / {} → {}",
                fromAccount.getAccountNo(), request.getAmount(),
                toAccount.getAccountNo(), request.getAmount(),
                fromBefore, fromAfter, toBefore, toAfter);

        return fromTransaction;
    }

    /**
     * 查詢指定帳號的所有交易記錄
     *
     * @param accountNo 帳號
     * @return 交易記錄列表（最新的在前）
     */
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByAccountNo(String accountNo) {
        return transactionRepository.findByAccountNoOrderByCreatedAtDesc(accountNo);
    }

    /**
     * 驗證帳戶是否為啟用狀態
     * 如果帳戶已銷戶或凍結，則拋出業務例外
     */
    private void validateAccountActive(Account account) {
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new BizException("帳戶已銷戶，無法進行交易：" + account.getAccountNo());
        }
        if (account.getStatus() == AccountStatus.FROZEN) {
            throw new BizException("帳戶已凍結，無法進行交易：" + account.getAccountNo());
        }
    }

    /**
     * 建立交易記錄物件（工廠方法）
     * 使用 Builder 模式，程式碼更清晰易讀
     */
    private Transaction buildTransaction(String accountNo, TransactionType type,
                                         BigDecimal amount, BigDecimal balanceBefore,
                                         BigDecimal balanceAfter, String counterpartAccountNo,
                                         String description) {
        return Transaction.builder()
                .transactionNo(generateTransactionNo())
                .accountNo(accountNo)
                .transactionType(type)
                .amount(amount)
                .balanceBefore(balanceBefore)
                .balanceAfter(balanceAfter)
                .counterpartAccountNo(counterpartAccountNo)
                .description(description)
                .build();
    }

    /**
     * 生成唯一交易編號
     * 格式：TXN-{日期時間}-{5位流水號}
     * 範例：TXN-20250217143052-00001
     */
    private String generateTransactionNo() {
        String datetime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        long seq = txnSequence.getAndIncrement();
        return String.format("TXN-%s-%05d", datetime, seq);
    }
}
