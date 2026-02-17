/**
 * 應用程式主佈局元件
 *
 * 使用 Ant Design 的 Layout 元件建立側邊欄導航佈局。
 * 結構：
 * ┌──────────┬──────────────────────────┐
 * │          │        頁面標題           │
 * │  側邊欄   │                          │
 * │  選單     │       頁面內容           │
 * │          │                          │
 * │          │                          │
 * └──────────┴──────────────────────────┘
 */
import React, { useState } from 'react';
import { Layout, Menu } from 'antd';
import {
  BankOutlined,
  DashboardOutlined,
  UserAddOutlined,
  UnorderedListOutlined,
  DollarOutlined,
  SwapOutlined,
  TransactionOutlined,
} from '@ant-design/icons';
import { useNavigate, useLocation } from 'react-router-dom';

const { Sider, Content, Header } = Layout;

/**
 * AppLayout 元件
 * @param {object} props
 * @param {React.ReactNode} props.children - 子元件（各頁面內容）
 */
const AppLayout = ({ children }) => {
  /** 側邊欄收合狀態 */
  const [collapsed, setCollapsed] = useState(false);

  /**
   * useNavigate：React Router 提供的導航 Hook
   * 用於程式化地切換頁面路由
   */
  const navigate = useNavigate();

  /**
   * useLocation：取得目前的 URL 路徑
   * 用於標示側邊欄中目前選中的選單項目
   */
  const location = useLocation();

  /**
   * 側邊欄選單項目定義
   * key：對應路由路徑，點擊時用 navigate 跳轉
   * icon：選單圖示（來自 @ant-design/icons）
   * label：選單文字
   * children：子選單（展開式）
   */
  const menuItems = [
    {
      key: '/',
      icon: <DashboardOutlined />,
      label: '儀表板',
    },
    {
      key: 'account-mgmt',
      icon: <BankOutlined />,
      label: '帳戶管理',
      children: [
        {
          key: '/accounts',
          icon: <UnorderedListOutlined />,
          label: '帳戶列表',
        },
        {
          key: '/accounts/create',
          icon: <UserAddOutlined />,
          label: '開戶',
        },
      ],
    },
    {
      key: 'transaction-mgmt',
      icon: <TransactionOutlined />,
      label: '交易處理',
      children: [
        {
          key: '/deposit',
          icon: <DollarOutlined />,
          label: '存款',
        },
        {
          key: '/withdraw',
          icon: <DollarOutlined />,
          label: '提款',
        },
        {
          key: '/transfer',
          icon: <SwapOutlined />,
          label: '轉帳',
        },
      ],
    },
  ];

  return (
    <Layout style={{ minHeight: '100vh' }}>
      {/* 側邊欄 */}
      <Sider
        collapsible
        collapsed={collapsed}
        onCollapse={setCollapsed}
        theme="dark"
        width={220}
      >
        {/* Logo 區域 */}
        <div
          style={{
            height: 64,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: '#fff',
            fontSize: collapsed ? 16 : 20,
            fontWeight: 'bold',
            borderBottom: '1px solid rgba(255,255,255,0.1)',
          }}
        >
          <BankOutlined style={{ marginRight: collapsed ? 0 : 8 }} />
          {!collapsed && '浩銀行'}
        </div>

        {/* 導航選單 */}
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[location.pathname]}
          defaultOpenKeys={['account-mgmt', 'transaction-mgmt']}
          items={menuItems}
          onClick={({ key }) => {
            // 只有葉節點（有實際路由的項目）才觸發導航
            if (key.startsWith('/')) {
              navigate(key);
            }
          }}
        />
      </Sider>

      {/* 右側主內容區域 */}
      <Layout>
        {/* 頂部標題欄 */}
        <Header
          style={{
            background: '#fff',
            padding: '0 24px',
            fontSize: 18,
            fontWeight: 'bold',
            borderBottom: '1px solid #f0f0f0',
            display: 'flex',
            alignItems: 'center',
          }}
        >
          浩銀行核心帳務系統
        </Header>

        {/* 頁面內容區域 */}
        <Content
          style={{
            margin: 24,
            padding: 24,
            background: '#fff',
            borderRadius: 8,
            minHeight: 280,
          }}
        >
          {children}
        </Content>
      </Layout>
    </Layout>
  );
};

export default AppLayout;
