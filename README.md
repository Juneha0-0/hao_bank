# 好銀行 — 核心帳務系統

基於 **Java 21 + Spring Boot + MySQL + React** 的銀行核心帳務系統，展示事務一致性與併發控制。

---

## 技術棧

| 層級 | 技術 |
|------|------|
| 後端框架 | Java 21、Spring Boot 3.2.5、Maven |
| 資料庫 | MySQL 8.x、Spring Data JPA (Hibernate 6) |
| 前端框架 | React 19、Ant Design、React Router |
| API 通訊 | RESTful API、Axios |

---

## 核心功能

### 帳戶管理
- **開戶**：支援儲蓄帳戶、支票帳戶、定期存款帳戶
- **銷戶**：餘額歸零後方可銷戶（軟刪除，保留審計軌跡）
- **資訊變更**：修改戶名、電話、地址等聯絡資訊

### 交易處理
- **存款**：將現金存入指定帳戶
- **提款**：從帳戶提取現金（含餘額檢查）
- **轉帳**：帳戶間資金轉移

---

## 核心技術亮點

### 1. 事務一致性（Transaction Consistency）

轉帳操作使用 `@Transactional` 確保 A 扣錢與 B 加錢同時成功或同時失敗：

```java
@Transactional
public Transaction transfer(TransferRequest request) {
    // 1. A 帳戶扣款
    fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
    // 2. B 帳戶加款
    toAccount.setBalance(toAccount.getBalance().add(amount));
    // 任一步驟失敗 → 全部回滾，資金不會「消失」
}
```

### 2. 併發控制（Concurrency Control）

使用**悲觀鎖**（`SELECT ... FOR UPDATE`）防止兩人同時提款導致餘額變負數：

```java
// Repository 層：加悲觀鎖查詢
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT a FROM Account a WHERE a.accountNo = :accountNo")
Optional<Account> findByAccountNoWithLock(@Param("accountNo") String accountNo);
```

**場景說明：帳戶餘額 1000，甲乙同時提款 800**

| 步驟 | 無鎖（危險） | 有悲觀鎖（安全） |
|------|-------------|----------------|
| 1 | 甲讀餘額 → 1000 | 甲鎖定並讀餘額 → 1000 |
| 2 | 乙讀餘額 → 1000 ← 舊值！ | 乙嘗試讀取 → **被阻塞等待** |
| 3 | 甲扣款 → 餘額 200 | 甲扣款 → 餘額 200 → 釋放鎖 |
| 4 | 乙扣款 → 餘額 200 ← 錯！ | 乙讀到最新餘額 200 → **餘額不足，拒絕！** |

### 3. 防止死鎖

轉帳時按帳號字母順序加鎖，避免 A→B 和 B→A 同時轉帳時互相等待。

---

## 專案結構

```
hao_bank/
├── pom.xml                              # Maven 設定
├── src/main/java/com/example/hao_bank/
│   ├── HaoBankApplication.java          # Spring Boot 啟動類別
│   ├── config/
│   │   └── WebConfig.java               # CORS 跨域設定
│   ├── enums/                           # 列舉類別
│   │   ├── AccountType.java             # 帳戶類型（儲蓄/支票/定存）
│   │   ├── AccountStatus.java           # 帳戶狀態（啟用/凍結/銷戶）
│   │   └── TransactionType.java         # 交易類型（存款/提款/轉出/轉入）
│   ├── entity/                          # JPA 實體
│   │   ├── Account.java                 # 帳戶（含樂觀鎖 @Version）
│   │   └── Transaction.java             # 交易記錄
│   ├── dto/                             # 資料傳輸物件
│   │   ├── CreateAccountRequest.java
│   │   ├── UpdateAccountRequest.java
│   │   ├── TransactionRequest.java
│   │   ├── TransferRequest.java
│   │   └── ApiResponse.java             # 統一回應格式
│   ├── repository/                      # 資料存取層
│   │   ├── AccountRepository.java       # 含悲觀鎖查詢
│   │   └── TransactionRepository.java
│   ├── service/                         # 業務邏輯層
│   │   ├── AccountService.java          # 帳戶管理邏輯
│   │   └── TransactionService.java      # 交易處理邏輯（核心）
│   ├── controller/                      # REST API 控制器
│   │   ├── AccountController.java
│   │   └── TransactionController.java
│   └── exception/                       # 例外處理
│       ├── BizException.java
│       └── GlobalExceptionHandler.java
├── src/main/resources/
│   ├── application.properties           # 應用設定
│   └── schema-reference.sql             # 資料庫結構參考
└── react-app/                           # React 前端
    └── src/
        ├── api/api.js                   # Axios API 封裝
        ├── components/AppLayout.js      # 側邊欄佈局
        ├── pages/
        │   ├── Dashboard.js             # 儀表板
        │   ├── AccountList.js           # 帳戶列表
        │   ├── AccountCreate.js         # 開戶
        │   ├── AccountDetail.js         # 帳戶詳情 + 交易記錄
        │   ├── Deposit.js               # 存款
        │   ├── Withdraw.js              # 提款
        │   └── Transfer.js              # 轉帳
        └── App.js                       # 主路由設定
```

---

## 快速啟動

### 前置條件
- Java 21+
- MySQL 8.x
- Node.js 18+
- Maven 3.9+

### 1. 設定資料庫

```bash
sudo mysql
```

```sql
CREATE USER IF NOT EXISTS 'hao_bank'@'localhost' IDENTIFIED BY '123456';
GRANT ALL PRIVILEGES ON hao_bank.* TO 'hao_bank'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

> 資料表會在應用啟動時由 JPA 自動建立。

### 2. 啟動後端

```bash
cd hao_bank
./mvnw spring-boot:run
```

後端啟動於 `http://localhost:8080`

### 3. 啟動前端

```bash
cd react-app
npm install
npm start
```

前端啟動於 `http://localhost:3000`

---

## API 文件

### 帳戶管理

| 方法 | 路徑 | 說明 |
|------|------|------|
| GET | `/api/accounts` | 查詢所有帳戶 |
| GET | `/api/accounts/{accountNo}` | 查詢單一帳戶 |
| POST | `/api/accounts` | 開戶 |
| PUT | `/api/accounts/{accountNo}` | 修改帳戶資訊 |
| DELETE | `/api/accounts/{accountNo}` | 銷戶 |
| GET | `/api/accounts/search?idNumber=xxx` | 根據身分證查詢 |

### 交易處理

| 方法 | 路徑 | 說明 |
|------|------|------|
| POST | `/api/transactions/deposit` | 存款 |
| POST | `/api/transactions/withdraw` | 提款 |
| POST | `/api/transactions/transfer` | 轉帳 |
| GET | `/api/transactions/{accountNo}` | 查詢交易記錄 |

### 請求範例

**開戶：**
```json
POST /api/accounts
{
  "accountName": "王小明",
  "accountType": "SAVINGS",
  "initialBalance": 10000.00,
  "idNumber": "A123456789",
  "phone": "0912345678",
  "address": "台北市中正區"
}
```

**轉帳：**
```json
POST /api/transactions/transfer
{
  "fromAccountNo": "SAV-20250217-00001",
  "toAccountNo": "CHK-20250217-00002",
  "amount": 5000.00,
  "description": "房租"
}
```

---

## 授權

此專案僅供學習用途。
