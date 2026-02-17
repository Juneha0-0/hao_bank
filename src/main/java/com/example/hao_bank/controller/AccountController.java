package com.example.hao_bank.controller;

import com.example.hao_bank.dto.ApiResponse;
import com.example.hao_bank.dto.CreateAccountRequest;
import com.example.hao_bank.dto.UpdateAccountRequest;
import com.example.hao_bank.entity.Account;
import com.example.hao_bank.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 帳戶管理 REST API 控制器
 *
 * @RestController = @Controller + @ResponseBody
 * 表示此類別的所有方法回傳值會自動序列化為 JSON
 *
 * @RequestMapping("/api/accounts") 設定此控制器的基礎路徑
 * 所有 API 路徑都以 /api/accounts 開頭
 *
 * RESTful API 設計規範：
 * - GET    /api/accounts          → 查詢所有帳戶
 * - GET    /api/accounts/{帳號}    → 查詢單一帳戶
 * - POST   /api/accounts          → 開戶（新增帳戶）
 * - PUT    /api/accounts/{帳號}    → 修改帳戶資訊
 * - DELETE /api/accounts/{帳號}    → 銷戶（關閉帳戶）
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    /** 建構子注入 AccountService */
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * 查詢所有帳戶
     * GET /api/accounts
     *
     * @return 帳戶列表
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Account>>> getAllAccounts() {
        List<Account> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(ApiResponse.success("查詢成功", accounts));
    }

    /**
     * 根據帳號查詢帳戶詳情
     * GET /api/accounts/{accountNo}
     *
     * @PathVariable 從 URL 路徑中擷取參數
     * 例如：GET /api/accounts/SAV-20250217-00001
     * accountNo 的值就是 "SAV-20250217-00001"
     */
    @GetMapping("/{accountNo}")
    public ResponseEntity<ApiResponse<Account>> getAccount(@PathVariable String accountNo) {
        Account account = accountService.getAccount(accountNo);
        return ResponseEntity.ok(ApiResponse.success("查詢成功", account));
    }

    /**
     * 開戶（建立新帳戶）
     * POST /api/accounts
     *
     * @RequestBody 將 HTTP 請求的 JSON body 自動轉為 Java 物件
     * @Valid 觸發 DTO 中定義的驗證規則（如 @NotBlank, @DecimalMin 等）
     *        驗證失敗會拋出 MethodArgumentNotValidException，
     *        由 GlobalExceptionHandler 統一處理
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Account>> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        Account account = accountService.createAccount(request);
        return ResponseEntity.ok(ApiResponse.success("開戶成功", account));
    }

    /**
     * 修改帳戶資訊
     * PUT /api/accounts/{accountNo}
     */
    @PutMapping("/{accountNo}")
    public ResponseEntity<ApiResponse<Account>> updateAccount(
            @PathVariable String accountNo,
            @Valid @RequestBody UpdateAccountRequest request) {
        Account account = accountService.updateAccount(accountNo, request);
        return ResponseEntity.ok(ApiResponse.success("資訊變更成功", account));
    }

    /**
     * 銷戶（關閉帳戶）
     * DELETE /api/accounts/{accountNo}
     *
     * 注意：這裡不是真的從資料庫刪除，而是將狀態改為 CLOSED
     * 金融系統通常不會真正刪除資料，而是「軟刪除」以保留審計軌跡
     */
    @DeleteMapping("/{accountNo}")
    public ResponseEntity<ApiResponse<Account>> closeAccount(@PathVariable String accountNo) {
        Account account = accountService.closeAccount(accountNo);
        return ResponseEntity.ok(ApiResponse.success("銷戶成功", account));
    }

    /**
     * 根據身分證字號查詢帳戶
     * GET /api/accounts/search?idNumber=A123456789
     *
     * @RequestParam 從 URL 查詢參數中擷取值
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Account>>> searchByIdNumber(
            @RequestParam String idNumber) {
        List<Account> accounts = accountService.getAccountsByIdNumber(idNumber);
        return ResponseEntity.ok(ApiResponse.success("查詢成功", accounts));
    }
}
