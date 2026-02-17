/**
 * API 封裝模組
 *
 * 使用 axios 封裝所有與後端的 HTTP 請求。
 * 集中管理 API 呼叫有以下好處：
 * 1. 統一設定基礎 URL、超時時間等
 * 2. 統一處理錯誤回應
 * 3. 頁面元件只需呼叫函式，不需關心 HTTP 細節
 */
import axios from 'axios';

/**
 * 建立 axios 實例
 * baseURL：所有請求的基礎路徑，之後的請求只需寫相對路徑
 * timeout：請求超時時間（毫秒），超過 10 秒視為失敗
 */
const apiClient = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

/**
 * 回應攔截器（Response Interceptor）
 * 所有 API 回應都會先經過這裡處理，再回傳給呼叫方。
 * 成功時：直接回傳 response.data（即後端的 ApiResponse 物件）
 * 失敗時：統一提取錯誤訊息
 */
apiClient.interceptors.response.use(
  (response) => response.data,
  (error) => {
    // 從錯誤回應中提取訊息
    const message =
      error.response?.data?.message || // 後端回傳的錯誤訊息
      error.message ||                  // axios 的錯誤訊息
      '網路錯誤，請稍後再試';           // 預設訊息
    return Promise.reject(new Error(message));
  }
);

// ============================================
// 帳戶管理 API
// ============================================

/** 查詢所有帳戶 */
export const getAllAccounts = () => apiClient.get('/accounts');

/** 根據帳號查詢帳戶詳情 */
export const getAccount = (accountNo) => apiClient.get(`/accounts/${accountNo}`);

/** 開戶（建立新帳戶） */
export const createAccount = (data) => apiClient.post('/accounts', data);

/** 修改帳戶資訊 */
export const updateAccount = (accountNo, data) => apiClient.put(`/accounts/${accountNo}`, data);

/** 銷戶（關閉帳戶） */
export const closeAccount = (accountNo) => apiClient.delete(`/accounts/${accountNo}`);

/** 根據身分證字號搜尋帳戶 */
export const searchAccounts = (idNumber) => apiClient.get(`/accounts/search?idNumber=${idNumber}`);

// ============================================
// 交易處理 API
// ============================================

/** 存款 */
export const deposit = (data) => apiClient.post('/transactions/deposit', data);

/** 提款 */
export const withdraw = (data) => apiClient.post('/transactions/withdraw', data);

/** 轉帳 */
export const transfer = (data) => apiClient.post('/transactions/transfer', data);

/** 查詢指定帳號的交易記錄 */
export const getTransactions = (accountNo) => apiClient.get(`/transactions/${accountNo}`);
