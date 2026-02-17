/**
 * 帳戶列表頁面
 *
 * 功能：
 * 1. 顯示所有帳戶的列表（支援分頁）
 * 2. 點擊帳號可查看帳戶詳情
 * 3. 可進行銷戶操作
 *
 * 使用的 Ant Design 元件：
 * - Table：資料表格（內建分頁、排序功能）
 * - Tag：標籤（用於顯示帳戶類型和狀態）
 * - Button：按鈕
 * - Popconfirm：確認氣泡框（防止誤操作）
 * - Space：間距控制
 */
import React, { useState, useEffect } from 'react';
import { Table, Tag, Button, Space, Popconfirm, message, Typography, Input } from 'antd';
import { SearchOutlined, ReloadOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { getAllAccounts, closeAccount } from '../api/api';

const { Title } = Typography;

const AccountList = () => {
  const [accounts, setAccounts] = useState([]);
  const [loading, setLoading] = useState(true);
  /** 搜尋關鍵字（用於前端過濾） */
  const [searchText, setSearchText] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    fetchAccounts();
  }, []);

  const fetchAccounts = async () => {
    try {
      setLoading(true);
      const res = await getAllAccounts();
      if (res.success) {
        setAccounts(res.data);
      }
    } catch (error) {
      message.error('載入帳戶失敗：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  /**
   * 銷戶操作
   * 呼叫後端 API 將帳戶狀態改為 CLOSED
   */
  const handleClose = async (accountNo) => {
    try {
      const res = await closeAccount(accountNo);
      if (res.success) {
        message.success('銷戶成功');
        fetchAccounts(); // 重新載入列表
      } else {
        message.error(res.message);
      }
    } catch (error) {
      message.error('銷戶失敗：' + error.message);
    }
  };

  /**
   * 前端搜尋過濾
   * 根據帳號、戶名、身分證字號進行模糊搜尋
   */
  const filteredAccounts = accounts.filter(
    (a) =>
      a.accountNo.toLowerCase().includes(searchText.toLowerCase()) ||
      a.accountName.toLowerCase().includes(searchText.toLowerCase()) ||
      a.idNumber.toLowerCase().includes(searchText.toLowerCase())
  );

  /**
   * Table 欄位定義
   * 每個欄位物件定義了標題、資料來源、排序方式、渲染方式等
   */
  const columns = [
    {
      title: '帳號',
      dataIndex: 'accountNo',
      key: 'accountNo',
      /** render 自訂渲染：將帳號顯示為可點擊的連結 */
      render: (text) => (
        <Button type="link" onClick={() => navigate(`/accounts/${text}`)}>
          {text}
        </Button>
      ),
    },
    {
      title: '戶名',
      dataIndex: 'accountName',
      key: 'accountName',
    },
    {
      title: '帳戶類型',
      dataIndex: 'accountType',
      key: 'accountType',
      /**
       * filters：表格內建的篩選功能
       * 使用者可以從下拉選單中選擇要顯示的類型
       */
      filters: [
        { text: '儲蓄帳戶', value: 'SAVINGS' },
        { text: '支票帳戶', value: 'CHECKING' },
        { text: '定存帳戶', value: 'FIXED_DEPOSIT' },
      ],
      onFilter: (value, record) => record.accountType === value,
      render: (type) => {
        const typeMap = {
          SAVINGS: { text: '儲蓄帳戶', color: 'blue' },
          CHECKING: { text: '支票帳戶', color: 'green' },
          FIXED_DEPOSIT: { text: '定存帳戶', color: 'orange' },
        };
        const info = typeMap[type] || { text: type, color: 'default' };
        return <Tag color={info.color}>{info.text}</Tag>;
      },
    },
    {
      title: '餘額',
      dataIndex: 'balance',
      key: 'balance',
      /** sorter：啟用欄位排序功能 */
      sorter: (a, b) => a.balance - b.balance,
      render: (val) => (
        <span style={{ fontWeight: 'bold', color: '#1677ff' }}>
          NT$ {Number(val).toLocaleString(undefined, { minimumFractionDigits: 2 })}
        </span>
      ),
    },
    {
      title: '狀態',
      dataIndex: 'status',
      key: 'status',
      filters: [
        { text: '啟用中', value: 'ACTIVE' },
        { text: '已凍結', value: 'FROZEN' },
        { text: '已銷戶', value: 'CLOSED' },
      ],
      onFilter: (value, record) => record.status === value,
      render: (status) => {
        const statusMap = {
          ACTIVE: { text: '啟用中', color: 'success' },
          FROZEN: { text: '已凍結', color: 'warning' },
          CLOSED: { text: '已銷戶', color: 'error' },
        };
        const info = statusMap[status] || { text: status, color: 'default' };
        return <Tag color={info.color}>{info.text}</Tag>;
      },
    },
    {
      title: '身分證字號',
      dataIndex: 'idNumber',
      key: 'idNumber',
    },
    {
      title: '開戶日期',
      dataIndex: 'createdAt',
      key: 'createdAt',
      sorter: (a, b) => new Date(a.createdAt) - new Date(b.createdAt),
      render: (val) => val ? new Date(val).toLocaleDateString('zh-TW') : '-',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          {/* 查看詳情按鈕 */}
          <Button
            type="primary"
            size="small"
            onClick={() => navigate(`/accounts/${record.accountNo}`)}
          >
            詳情
          </Button>

          {/* 銷戶按鈕（僅啟用中的帳戶顯示） */}
          {record.status === 'ACTIVE' && (
            <Popconfirm
              title="確定要銷戶嗎？"
              description="銷戶後帳戶將無法再進行任何交易。帳戶餘額必須為 0。"
              onConfirm={() => handleClose(record.accountNo)}
              okText="確定"
              cancelText="取消"
              okButtonProps={{ danger: true }}
            >
              <Button danger size="small">
                銷戶
              </Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <Title level={3} style={{ margin: 0 }}>帳戶列表</Title>
        <Space>
          {/* 搜尋框 */}
          <Input
            placeholder="搜尋帳號 / 戶名 / 身分證"
            prefix={<SearchOutlined />}
            value={searchText}
            onChange={(e) => setSearchText(e.target.value)}
            style={{ width: 250 }}
            allowClear
          />
          {/* 重新整理按鈕 */}
          <Button icon={<ReloadOutlined />} onClick={fetchAccounts}>
            重新整理
          </Button>
          {/* 新增帳戶按鈕 */}
          <Button type="primary" onClick={() => navigate('/accounts/create')}>
            開戶
          </Button>
        </Space>
      </div>

      {/* 帳戶資料表格 */}
      <Table
        columns={columns}
        dataSource={filteredAccounts}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 10,
          showSizeChanger: true,
          showTotal: (total) => `共 ${total} 個帳戶`,
        }}
      />
    </div>
  );
};

export default AccountList;
