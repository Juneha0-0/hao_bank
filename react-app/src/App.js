/**
 * App.js — 應用程式主入口
 *
 * 職責：
 * 1. 設定 React Router 路由（定義 URL 與頁面元件的對應關係）
 * 2. 套用全域佈局（側邊欄 + 主內容區域）
 *
 * React Router 核心概念：
 * - BrowserRouter：使用 HTML5 History API 的路由器
 * - Routes：路由容器，根據 URL 選擇要渲染的元件
 * - Route：定義單一路由規則（path → element）
 *
 * 路由表：
 * /                    → 儀表板
 * /accounts            → 帳戶列表
 * /accounts/create     → 開戶
 * /accounts/:accountNo → 帳戶詳情（:accountNo 是動態參數）
 * /deposit             → 存款
 * /withdraw            → 提款
 * /transfer            → 轉帳
 */
import React from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import AppLayout from './components/AppLayout';
import Dashboard from './pages/Dashboard';
import AccountList from './pages/AccountList';
import AccountCreate from './pages/AccountCreate';
import AccountDetail from './pages/AccountDetail';
import Deposit from './pages/Deposit';
import Withdraw from './pages/Withdraw';
import Transfer from './pages/Transfer';

function App() {
  return (
    <BrowserRouter>
      <AppLayout>
        <Routes>
          {/* 首頁 → 儀表板 */}
          <Route path="/" element={<Dashboard />} />

          {/* 帳戶管理路由 */}
          <Route path="/accounts" element={<AccountList />} />
          <Route path="/accounts/create" element={<AccountCreate />} />
          {/* :accountNo 是路由參數，對應的頁面可用 useParams() 取得 */}
          <Route path="/accounts/:accountNo" element={<AccountDetail />} />

          {/* 交易處理路由 */}
          <Route path="/deposit" element={<Deposit />} />
          <Route path="/withdraw" element={<Withdraw />} />
          <Route path="/transfer" element={<Transfer />} />
        </Routes>
      </AppLayout>
    </BrowserRouter>
  );
}

export default App;
