package com.example.hao_bank.service;

import com.example.hao_bank.dto.CreateAccountRequest;
import com.example.hao_bank.dto.UpdateAccountRequest;
import com.example.hao_bank.entity.Account;
import com.example.hao_bank.enums.AccountStatus;
import com.example.hao_bank.enums.AccountType;
import com.example.hao_bank.exception.BizException;
import com.example.hao_bank.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 帳戶管理服務層
 *
 * 負責所有帳戶相關的業務邏輯：
 * 1. 開戶（建立新帳戶）
 * 2. 銷戶（關閉帳戶）
 * 3. 資訊變更（更新聯絡資料）
 * 4. 帳戶查詢
 *
 * @Service 標記此類別為 Spring 的服務元件，
 * Spring 會自動建立此類別的實例並管理其生命週期（IoC 容器）
 */
@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    /**
     * 帳號流水號計數器
     * AtomicLong 是執行緒安全的計數器，即使多個執行緒同時開戶也不會產生重複帳號
     */
    private final AtomicLong accountSequence = new AtomicLong(1);

    /** 帳戶資料存取層（透過建構子注入） */
    private final AccountRepository accountRepository;

    /**
     * 建構子注入（Constructor Injection）
     * 這是 Spring 推薦的依賴注入方式，優於 @Autowired 欄位注入，因為：
     * 1. 依賴關係明確，一目瞭然
     * 2. 可以宣告為 final，確保不可變性
     * 3. 方便單元測試（可以直接傳入 mock 物件）
     */
    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /**
     * 開戶（建立新帳戶）
     *
     * @Transactional 標記此方法需要在資料庫事務中執行：
     * - 方法正常結束 → 自動提交（commit）
     * - 方法拋出例外 → 自動回滾（rollback）
     *
     * @param request 開戶請求資料
     * @return 新建立的帳戶資訊
     */
    @Transactional
    public Account createAccount(CreateAccountRequest request) {
        log.info("開戶請求：戶名={}，類型={}，初始金額={}",
                request.getAccountName(), request.getAccountType(), request.getInitialBalance());

        // 1. 生成唯一帳號（格式：類型前綴-日期-流水號）
        String accountNo = generateAccountNo(request.getAccountType());

        // 2. 使用 Builder 模式建立帳戶實體
        Account account = Account.builder()
                .accountNo(accountNo)
                .accountName(request.getAccountName())
                .accountType(request.getAccountType())
                .balance(request.getInitialBalance())
                .status(AccountStatus.ACTIVE)
                .idNumber(request.getIdNumber())
                .phone(request.getPhone())
                .address(request.getAddress())
                .build();

        // 3. 儲存到資料庫
        Account saved = accountRepository.save(account);
        log.info("開戶成功：帳號={}", saved.getAccountNo());
        return saved;
    }

    /**
     * 銷戶（關閉帳戶）
     *
     * 業務規則：
     * 1. 帳戶必須存在
     * 2. 帳戶狀態必須是 ACTIVE
     * 3. 帳戶餘額必須為 0（需先將餘額提領或轉出）
     *
     * @param accountNo 要銷戶的帳號
     * @return 銷戶後的帳戶資訊
     */
    @Transactional
    public Account closeAccount(String accountNo) {
        log.info("銷戶請求：帳號={}", accountNo);

        Account account = accountRepository.findByAccountNo(accountNo)
                .orElseThrow(() -> new BizException("帳戶不存在：" + accountNo));

        // 檢查帳戶狀態
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new BizException("帳戶已經銷戶");
        }

        // 檢查餘額是否為 0
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new BizException("帳戶餘額不為零，請先將餘額提領或轉出後再銷戶。目前餘額：" + account.getBalance());
        }

        // 更新狀態為已銷戶
        account.setStatus(AccountStatus.CLOSED);
        Account saved = accountRepository.save(account);
        log.info("銷戶成功：帳號={}", accountNo);
        return saved;
    }

    /**
     * 帳戶資訊變更
     * 僅允許修改聯絡資訊，不允許修改帳號、類型、餘額等核心欄位
     *
     * @param accountNo 帳號
     * @param request 變更資料
     * @return 更新後的帳戶資訊
     */
    @Transactional
    public Account updateAccount(String accountNo, UpdateAccountRequest request) {
        log.info("資訊變更請求：帳號={}", accountNo);

        Account account = accountRepository.findByAccountNo(accountNo)
                .orElseThrow(() -> new BizException("帳戶不存在：" + accountNo));

        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new BizException("已銷戶的帳戶不可修改資訊");
        }

        // 只更新有提供的欄位（null 表示不修改）
        if (request.getAccountName() != null) {
            account.setAccountName(request.getAccountName());
        }
        if (request.getPhone() != null) {
            account.setPhone(request.getPhone());
        }
        if (request.getAddress() != null) {
            account.setAddress(request.getAddress());
        }

        Account saved = accountRepository.save(account);
        log.info("資訊變更成功：帳號={}", accountNo);
        return saved;
    }

    /**
     * 根據帳號查詢帳戶（不加鎖）
     */
    @Transactional(readOnly = true)
    public Account getAccount(String accountNo) {
        return accountRepository.findByAccountNo(accountNo)
                .orElseThrow(() -> new BizException("帳戶不存在：" + accountNo));
    }

    /**
     * 查詢所有帳戶
     * readOnly = true 告訴 Spring 這是唯讀操作，可優化效能
     */
    @Transactional(readOnly = true)
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    /**
     * 根據身分證字號查詢帳戶
     */
    @Transactional(readOnly = true)
    public List<Account> getAccountsByIdNumber(String idNumber) {
        return accountRepository.findByIdNumber(idNumber);
    }

    /**
     * 生成唯一帳號
     * 格式：{類型前綴}-{日期}-{5位流水號}
     * 範例：SAV-20250217-00001
     *
     * @param accountType 帳戶類型
     * @return 帳號字串
     */
    private String generateAccountNo(AccountType accountType) {
        // 根據帳戶類型決定前綴
        String prefix = switch (accountType) {
            case SAVINGS -> "SAV";        // 儲蓄帳戶
            case CHECKING -> "CHK";       // 支票帳戶
            case FIXED_DEPOSIT -> "FDP";  // 定期存款帳戶
        };

        // 取得今天日期
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        // 取得流水號（AtomicLong 保證執行緒安全）
        long seq = accountSequence.getAndIncrement();

        return String.format("%s-%s-%05d", prefix, date, seq);
    }
}
