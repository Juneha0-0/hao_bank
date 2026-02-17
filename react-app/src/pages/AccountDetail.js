/**
 * 帳戶詳情頁面
 *
 * 功能：
 * 1. 顯示帳戶基本資訊
 * 2. 編輯帳戶聯絡資訊（姓名、電話、地址）
 * 3. 顯示該帳戶的交易記錄
 * 4. 快速操作（存款、提款、轉帳捷徑）
 *
 * 路由參數：
 * URL 格式為 /accounts/:accountNo
 * 使用 useParams() 從 URL 中取得 accountNo
 */
import React, { useState, useEffect, useCallback } from 'react';
import {
  Card, Descriptions, Tag, Table, Button, Space, Modal,
  Form, Input, message, Typography, Spin, Divider, Statistic, Row, Col,
} from 'antd';
import {
  EditOutlined, DollarOutlined, SwapOutlined, ArrowLeftOutlined,
} from '@ant-design/icons';
import { useParams, useNavigate } from 'react-router-dom';
import { getAccount, updateAccount, getTransactions } from '../api/api';

const { Title } = Typography;

const AccountDetail = () => {
  /**
   * useParams：React Router 提供的 Hook
   * 從 URL 路徑中擷取動態參數
   * 例如 URL 為 /accounts/SAV-20250217-00001
   * 則 accountNo = "SAV-20250217-00001"
   */
  const { accountNo } = useParams();
  const navigate = useNavigate();

  const [account, setAccount] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  /** 編輯彈窗是否顯示 */
  const [editModalVisible, setEditModalVisible] = useState(false);
  const [editLoading, setEditLoading] = useState(false);
  const [form] = Form.useForm();

  /**
   * useCallback：記憶化函式，避免不必要的重新建立
   * 依賴 [accountNo]，只有 accountNo 變化時才重新建立函式
   */
  const fetchData = useCallback(async () => {
    try {
      setLoading(true);
      // 同時呼叫兩個 API（Promise.all 並行請求，提升效率）
      const [accountRes, txnRes] = await Promise.all([
        getAccount(accountNo),
        getTransactions(accountNo),
      ]);
      if (accountRes.success) setAccount(accountRes.data);
      if (txnRes.success) setTransactions(txnRes.data);
    } catch (error) {
      message.error('載入資料失敗：' + error.message);
    } finally {
      setLoading(false);
    }
  }, [accountNo]);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  /**
   * 編輯帳戶資訊
   * 點擊「儲存」時觸發
   */
  const handleEdit = async (values) => {
    try {
      setEditLoading(true);
      const res = await updateAccount(accountNo, values);
      if (res.success) {
        message.success('資訊變更成功');
        setEditModalVisible(false);
        fetchData(); // 重新載入資料
      } else {
        message.error(res.message);
      }
    } catch (error) {
      message.error('變更失敗：' + error.message);
    } finally {
      setEditLoading(false);
    }
  };

  /** 帳戶類型對照表 */
  const accountTypeMap = {
    SAVINGS: '儲蓄帳戶',
    CHECKING: '支票帳戶',
    FIXED_DEPOSIT: '定期存款帳戶',
  };

  /** 帳戶狀態對照表 */
  const statusMap = {
    ACTIVE: { text: '啟用中', color: 'success' },
    FROZEN: { text: '已凍結', color: 'warning' },
    CLOSED: { text: '已銷戶', color: 'error' },
  };

  /** 交易類型對照表 */
  const txnTypeMap = {
    DEPOSIT: { text: '存款', color: 'green' },
    WITHDRAWAL: { text: '提款', color: 'red' },
    TRANSFER_OUT: { text: '轉出', color: 'orange' },
    TRANSFER_IN: { text: '轉入', color: 'blue' },
  };

  /** 交易記錄表格欄位 */
  const txnColumns = [
    {
      title: '交易編號',
      dataIndex: 'transactionNo',
      key: 'transactionNo',
      width: 220,
    },
    {
      title: '類型',
      dataIndex: 'transactionType',
      key: 'transactionType',
      render: (type) => {
        const info = txnTypeMap[type] || { text: type, color: 'default' };
        return <Tag color={info.color}>{info.text}</Tag>;
      },
    },
    {
      title: '金額',
      dataIndex: 'amount',
      key: 'amount',
      render: (val, record) => {
        // 存款和轉入顯示為正數（綠色），提款和轉出顯示為負數（紅色）
        const isIncome = ['DEPOSIT', 'TRANSFER_IN'].includes(record.transactionType);
        return (
          <span style={{ color: isIncome ? '#52c41a' : '#ff4d4f', fontWeight: 'bold' }}>
            {isIncome ? '+' : '-'} NT$ {Number(val).toLocaleString(undefined, { minimumFractionDigits: 2 })}
          </span>
        );
      },
    },
    {
      title: '交易前餘額',
      dataIndex: 'balanceBefore',
      key: 'balanceBefore',
      render: (val) => `NT$ ${Number(val).toLocaleString(undefined, { minimumFractionDigits: 2 })}`,
    },
    {
      title: '交易後餘額',
      dataIndex: 'balanceAfter',
      key: 'balanceAfter',
      render: (val) => `NT$ ${Number(val).toLocaleString(undefined, { minimumFractionDigits: 2 })}`,
    },
    {
      title: '對方帳號',
      dataIndex: 'counterpartAccountNo',
      key: 'counterpartAccountNo',
      render: (val) => val || '-',
    },
    {
      title: '摘要',
      dataIndex: 'description',
      key: 'description',
    },
    {
      title: '交易時間',
      dataIndex: 'createdAt',
      key: 'createdAt',
      render: (val) => val ? new Date(val).toLocaleString('zh-TW') : '-',
    },
  ];

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: 100 }}>
        <Spin size="large" tip="載入中..." />
      </div>
    );
  }

  if (!account) {
    return <div>帳戶不存在</div>;
  }

  const statusInfo = statusMap[account.status] || { text: account.status, color: 'default' };

  return (
    <div>
      {/* 頂部標題與返回按鈕 */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <Space>
          <Button icon={<ArrowLeftOutlined />} onClick={() => navigate('/accounts')}>
            返回列表
          </Button>
          <Title level={3} style={{ margin: 0 }}>帳戶詳情</Title>
        </Space>
        {account.status === 'ACTIVE' && (
          <Space>
            <Button
              icon={<EditOutlined />}
              onClick={() => {
                form.setFieldsValue({
                  accountName: account.accountName,
                  phone: account.phone,
                  address: account.address,
                });
                setEditModalVisible(true);
              }}
            >
              編輯資訊
            </Button>
          </Space>
        )}
      </div>

      {/* 餘額卡片 */}
      <Row gutter={16} style={{ marginBottom: 16 }}>
        <Col span={8}>
          <Card>
            <Statistic
              title="帳戶餘額"
              value={account.balance}
              precision={2}
              prefix="NT$"
              valueStyle={{ color: '#1677ff', fontSize: 28 }}
            />
          </Card>
        </Col>
        <Col span={16}>
          {/* 快速操作按鈕 */}
          {account.status === 'ACTIVE' && (
            <Card title="快速操作">
              <Space size="middle">
                <Button
                  type="primary"
                  icon={<DollarOutlined />}
                  onClick={() => navigate('/deposit', { state: { accountNo: account.accountNo } })}
                >
                  存款
                </Button>
                <Button
                  icon={<DollarOutlined />}
                  onClick={() => navigate('/withdraw', { state: { accountNo: account.accountNo } })}
                >
                  提款
                </Button>
                <Button
                  icon={<SwapOutlined />}
                  onClick={() => navigate('/transfer', { state: { fromAccountNo: account.accountNo } })}
                >
                  轉帳
                </Button>
              </Space>
            </Card>
          )}
        </Col>
      </Row>

      {/* 帳戶基本資訊 */}
      <Card title="帳戶資訊" style={{ marginBottom: 16 }}>
        <Descriptions column={2} bordered size="small">
          <Descriptions.Item label="帳號">{account.accountNo}</Descriptions.Item>
          <Descriptions.Item label="戶名">{account.accountName}</Descriptions.Item>
          <Descriptions.Item label="帳戶類型">
            {accountTypeMap[account.accountType] || account.accountType}
          </Descriptions.Item>
          <Descriptions.Item label="狀態">
            <Tag color={statusInfo.color}>{statusInfo.text}</Tag>
          </Descriptions.Item>
          <Descriptions.Item label="身分證字號">{account.idNumber}</Descriptions.Item>
          <Descriptions.Item label="聯絡電話">{account.phone || '-'}</Descriptions.Item>
          <Descriptions.Item label="聯絡地址" span={2}>{account.address || '-'}</Descriptions.Item>
          <Descriptions.Item label="開戶日期">
            {account.createdAt ? new Date(account.createdAt).toLocaleString('zh-TW') : '-'}
          </Descriptions.Item>
          <Descriptions.Item label="最後更新">
            {account.updatedAt ? new Date(account.updatedAt).toLocaleString('zh-TW') : '-'}
          </Descriptions.Item>
        </Descriptions>
      </Card>

      {/* 交易記錄 */}
      <Card title={`交易記錄（共 ${transactions.length} 筆）`}>
        <Table
          columns={txnColumns}
          dataSource={transactions}
          rowKey="id"
          pagination={{ pageSize: 10, showTotal: (total) => `共 ${total} 筆` }}
          scroll={{ x: 1100 }}
          size="small"
        />
      </Card>

      {/* 編輯帳戶資訊的彈窗 */}
      <Modal
        title="編輯帳戶資訊"
        open={editModalVisible}
        onCancel={() => setEditModalVisible(false)}
        footer={null}
      >
        <Form form={form} layout="vertical" onFinish={handleEdit}>
          <Form.Item
            label="戶名"
            name="accountName"
            rules={[
              { required: true, message: '請輸入戶名' },
              { min: 2, max: 50, message: '戶名長度須為 2~50 字' },
            ]}
          >
            <Input />
          </Form.Item>
          <Form.Item
            label="聯絡電話"
            name="phone"
          >
            <Input placeholder="請輸入聯絡電話" />
          </Form.Item>
          <Form.Item
            label="聯絡地址"
            name="address"
          >
            <Input.TextArea placeholder="請輸入聯絡地址" rows={2} />
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit" loading={editLoading}>
                儲存
              </Button>
              <Button onClick={() => setEditModalVisible(false)}>取消</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default AccountDetail;
