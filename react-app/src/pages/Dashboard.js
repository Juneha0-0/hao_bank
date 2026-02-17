/**
 * 儀表板頁面
 *
 * 顯示系統概覽資訊：
 * - 帳戶總數、各狀態帳戶數量
 * - 各類型帳戶統計
 * - 總餘額
 *
 * 使用的 Ant Design 元件：
 * - Card：卡片容器
 * - Statistic：數值統計展示
 * - Row/Col：柵格佈局（響應式）
 * - Spin：載入中動畫
 */
import React, { useState, useEffect } from 'react';
import { Card, Row, Col, Statistic, Spin, Tag, Table, Typography, message } from 'antd';
import {
  BankOutlined,
  DollarOutlined,
  UserOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
  LockOutlined,
} from '@ant-design/icons';
import { getAllAccounts } from '../api/api';

const { Title } = Typography;

const Dashboard = () => {
  /** 帳戶列表資料 */
  const [accounts, setAccounts] = useState([]);
  /** 載入狀態 */
  const [loading, setLoading] = useState(true);

  /**
   * useEffect：React 的副作用 Hook
   * 第二個參數 [] 表示只在元件「掛載」時執行一次（類似 componentDidMount）
   * 用途：頁面載入時自動呼叫 API 取得帳戶資料
   */
  useEffect(() => {
    fetchAccounts();
  }, []);

  /** 取得所有帳戶資料 */
  const fetchAccounts = async () => {
    try {
      setLoading(true);
      const res = await getAllAccounts();
      if (res.success) {
        setAccounts(res.data);
      }
    } catch (error) {
      message.error('載入資料失敗：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  // ============================================
  // 統計計算
  // ============================================

  /** 啟用中的帳戶 */
  const activeAccounts = accounts.filter((a) => a.status === 'ACTIVE');
  /** 已凍結的帳戶 */
  const frozenAccounts = accounts.filter((a) => a.status === 'FROZEN');
  /** 已銷戶的帳戶 */
  const closedAccounts = accounts.filter((a) => a.status === 'CLOSED');

  /** 各類型帳戶數量 */
  const savingsCount = accounts.filter((a) => a.accountType === 'SAVINGS').length;
  const checkingCount = accounts.filter((a) => a.accountType === 'CHECKING').length;
  const fixedDepositCount = accounts.filter((a) => a.accountType === 'FIXED_DEPOSIT').length;

  /**
   * 計算啟用帳戶的總餘額
   * reduce：陣列聚合方法，將所有帳戶的餘額加總
   */
  const totalBalance = activeAccounts.reduce((sum, a) => sum + (a.balance || 0), 0);

  /** 最近開戶的帳戶（取前 5 筆） */
  const recentAccounts = [...accounts]
    .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
    .slice(0, 5);

  /** 表格欄位定義 */
  const columns = [
    {
      title: '帳號',
      dataIndex: 'accountNo',
      key: 'accountNo',
    },
    {
      title: '戶名',
      dataIndex: 'accountName',
      key: 'accountName',
    },
    {
      title: '類型',
      dataIndex: 'accountType',
      key: 'accountType',
      render: (type) => {
        const typeMap = {
          SAVINGS: { text: '儲蓄', color: 'blue' },
          CHECKING: { text: '支票', color: 'green' },
          FIXED_DEPOSIT: { text: '定存', color: 'orange' },
        };
        const info = typeMap[type] || { text: type, color: 'default' };
        return <Tag color={info.color}>{info.text}</Tag>;
      },
    },
    {
      title: '餘額',
      dataIndex: 'balance',
      key: 'balance',
      render: (val) => `NT$ ${Number(val).toLocaleString()}`,
    },
    {
      title: '狀態',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const statusMap = {
          ACTIVE: { text: '啟用', color: 'success' },
          FROZEN: { text: '凍結', color: 'warning' },
          CLOSED: { text: '銷戶', color: 'error' },
        };
        const info = statusMap[status] || { text: status, color: 'default' };
        return <Tag color={info.color}>{info.text}</Tag>;
      },
    },
  ];

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: 100 }}>
        <Spin size="large" tip="載入中..." />
      </div>
    );
  }

  return (
    <div>
      <Title level={3}>系統儀表板</Title>

      {/* 第一行：核心統計數據 */}
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} lg={6}>
          <Card hoverable>
            <Statistic
              title="帳戶總數"
              value={accounts.length}
              prefix={<UserOutlined />}
              suffix="個"
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card hoverable>
            <Statistic
              title="啟用帳戶"
              value={activeAccounts.length}
              prefix={<CheckCircleOutlined style={{ color: '#52c41a' }} />}
              suffix="個"
              valueStyle={{ color: '#52c41a' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card hoverable>
            <Statistic
              title="凍結帳戶"
              value={frozenAccounts.length}
              prefix={<LockOutlined style={{ color: '#faad14' }} />}
              suffix="個"
              valueStyle={{ color: '#faad14' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card hoverable>
            <Statistic
              title="已銷戶"
              value={closedAccounts.length}
              prefix={<CloseCircleOutlined style={{ color: '#ff4d4f' }} />}
              suffix="個"
              valueStyle={{ color: '#ff4d4f' }}
            />
          </Card>
        </Col>
      </Row>

      {/* 第二行：類型統計 + 總餘額 */}
      <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
        <Col xs={24} sm={12} lg={6}>
          <Card hoverable>
            <Statistic title="儲蓄帳戶" value={savingsCount} prefix={<BankOutlined />} suffix="個" />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card hoverable>
            <Statistic title="支票帳戶" value={checkingCount} prefix={<BankOutlined />} suffix="個" />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card hoverable>
            <Statistic title="定存帳戶" value={fixedDepositCount} prefix={<BankOutlined />} suffix="個" />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card hoverable>
            <Statistic
              title="啟用帳戶總餘額"
              value={totalBalance}
              prefix={<DollarOutlined />}
              precision={2}
              valueStyle={{ color: '#1677ff' }}
              formatter={(value) => `NT$ ${Number(value).toLocaleString()}`}
            />
          </Card>
        </Col>
      </Row>

      {/* 最近開戶的帳戶 */}
      <Card title="最近開戶" style={{ marginTop: 16 }}>
        <Table
          columns={columns}
          dataSource={recentAccounts}
          rowKey="id"
          pagination={false}
          size="small"
        />
      </Card>
    </div>
  );
};

export default Dashboard;
