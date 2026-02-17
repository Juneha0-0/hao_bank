package com.example.hao_bank.controller;

import com.example.hao_bank.dto.ApiResponse;
import com.example.hao_bank.dto.TransactionRequest;
import com.example.hao_bank.dto.TransferRequest;
import com.example.hao_bank.entity.Transaction;
import com.example.hao_bank.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 交易處理 REST API 控制器
 *
 * API 路徑：
 * - POST /api/transactions/deposit    → 存款
 * - POST /api/transactions/withdraw   → 提款
 * - POST /api/transactions/transfer   → 轉帳
 * - GET  /api/transactions/{accountNo} → 查詢交易記錄
 */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * 存款
     * POST /api/transactions/deposit
     * 請求範例：
     * {
     *   "accountNo": "SAV-20250217-00001",
     *   "amount": 5000.00,
     *   "description": "薪資存入"
     * }
     */
    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<Transaction>> deposit(
            @Valid @RequestBody TransactionRequest request) {
        Transaction transaction = transactionService.deposit(request);
        return ResponseEntity.ok(ApiResponse.success("存款成功", transaction));
    }

    /**
     * 提款
     * POST /api/transactions/withdraw
     * 請求範例：
     * {
     *   "accountNo": "SAV-20250217-00001",
     *   "amount": 1000.00,
     *   "description": "生活費"
     * }
     */
    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<Transaction>> withdraw(
            @Valid @RequestBody TransactionRequest request) {
        Transaction transaction = transactionService.withdraw(request);
        return ResponseEntity.ok(ApiResponse.success("提款成功", transaction));
    }

    /**
     * 轉帳
     * POST /api/transactions/transfer
     * 請求範例：
     * {
     *   "fromAccountNo": "SAV-20250217-00001",
     *   "toAccountNo": "CHK-20250217-00002",
     *   "amount": 2000.00,
     *   "description": "房租"
     * }
     *
     * 此操作展示了事務一致性：
     * 轉出方扣款和轉入方加款在同一事務中完成
     */
    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<Transaction>> transfer(
            @Valid @RequestBody TransferRequest request) {
        Transaction transaction = transactionService.transfer(request);
        return ResponseEntity.ok(ApiResponse.success("轉帳成功", transaction));
    }

    /**
     * 查詢指定帳號的交易記錄
     * GET /api/transactions/{accountNo}
     *
     * @param accountNo 帳號
     * @return 該帳號的所有交易記錄（最新的在前）
     */
    @GetMapping("/{accountNo}")
    public ResponseEntity<ApiResponse<List<Transaction>>> getTransactions(
            @PathVariable String accountNo) {
        List<Transaction> transactions = transactionService.getTransactionsByAccountNo(accountNo);
        return ResponseEntity.ok(ApiResponse.success("查詢成功", transactions));
    }
}
