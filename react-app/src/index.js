/**
 * index.js — React 應用程式的進入點
 *
 * ReactDOM.createRoot：React 18+ 的新 API，用於建立根節點
 * StrictMode：開發模式下啟用額外的檢查和警告
 */
import React from 'react';
import ReactDOM from 'react-dom/client';
import './index.css';
import './App.css';
import App from './App';

const root = ReactDOM.createRoot(document.getElementById('root'));
root.render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);
