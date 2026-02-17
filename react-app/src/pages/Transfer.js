/**
 * 轉帳頁面
 *
 * 功能：從一個帳戶轉帳到另一個帳戶
 *
 * 【事務一致性展示】
 * 轉帳操作涉及兩個帳戶的餘額變動：
 *   1. 轉出帳戶餘額 -N
 *   2. 轉入帳戶餘額 +N
 *
 * 後端使用 @Transactional 確保：
 * - 兩個操作同時成功 → 提交（commit）
 * - 任一操作失敗 → 全部回滾（rollback）
 *
 * 例如：如果轉入帳戶已銷戶導致加款失敗，
 * 轉出帳戶的扣款也會自動回滾，錢不會「消失」。
 *
 * 【防止死鎖】
 * 後端按帳號字母順序加鎖，避免 A→B 和 B→A 同時轉帳時互相等待。
 */
import React, { useState, useEffect } from 'react';
import {
  Form, InputNumber, Button, Card, message, Typography, Select, Input, Result, Alert, Divider,
} from 'antd';
import { SwapOutlined } from '@ant-design/icons';
import { useLocation, useNavigate } from 'react-router-dom';
import { transfer, getAllAccounts } from '../api/api';

const { Title } = Typography;
const { Option } = Select;

const Transfer = () => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [accounts, setAccounts] = useState([]);
  const [result, setResult] = useState(null);
  const [selectedFromAccount, setSelectedFromAccount] = useState(null);
  const location = useLocation();
  const navigate = useNavigate();

  useEffect(() => {
    fetchAccounts();
  }, []);

  const fetchAccounts = async () => {
    try {
      const res = await getAllAccounts();
      if (res.success) {
        setAccounts(res.data.filter((a) => a.status === 'ACTIVE'));
      }
    } catch (error) {
      message.error('載入帳戶失敗：' + error.message);
    }
  };

  useEffect(() => {
    if (location.state?.fromAccountNo) {
      form.setFieldValue('fromAccountNo', location.state.fromAccountNo);
      const acc = accounts.find((a) => a.accountNo === location.state.fromAccountNo);
      if (acc) setSelectedFromAccount(acc);
    }
  }, [location.state, form, accounts]);

  const handleFromChange = (accountNo) => {
    const acc = accounts.find((a) => a.accountNo === accountNo);
    setSelectedFromAccount(acc);
  };

  /**
   * 表單自訂驗證：轉出和轉入帳號不能相同
   * 這是前端驗證，後端也有同樣的檢查（雙重保險）
   */
  const handleSubmit = async (values) => {
    if (values.fromAccountNo === values.toAccountNo) {
      message.error('轉出帳號和轉入帳號不能相同！');
      return;
    }

    try {
      setLoading(true);
      const res = await transfer(values);
      if (res.success) {
        message.success('轉帳成功！');
        setResult(res.data);
      } else {
        message.error(res.message);
      }
    } catch (error) {
      message.error('轉帳失敗：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  if (result) {
    return (
      <Result
        status="success"
        title="轉帳成功！"
        subTitle={
          <div>
            <p>轉出帳號：{result.accountNo}</p>
            <p>轉帳金額：NT$ {Number(result.amount).toLocaleString(undefined, { minimumFractionDigits: 2 })}</p>
            <p>交易前餘額：NT$ {Number(result.balanceBefore).toLocaleString(undefined, { minimumFractionDigits: 2 })}</p>
            <p>交易後餘額：NT$ {Number(result.balanceAfter).toLocaleString(undefined, { minimumFractionDigits: 2 })}</p>
            <p>交易編號：{result.transactionNo}</p>
          </div>
        }
        extra={[
          <Button type="primary" key="again" onClick={() => { setResult(null); form.resetFields(); setSelectedFromAccount(null); }}>
            繼續轉帳
          </Button>,
          <Button key="detail" onClick={() => navigate(`/accounts/${result.accountNo}`)}>
            查看帳戶
          </Button>,
        ]}
      />
    );
  }

  return (
    <div>
      <Title level={3}>轉帳</Title>

      {/* 事務一致性提示 */}
      <Alert
        message="事務一致性保證"
        description="轉帳操作使用資料庫事務（Transaction）保護。轉出方扣款與轉入方加款會同時成功或同時失敗，確保資金不會「憑空消失」或「無中生有」。"
        type="info"
        showIcon
        style={{ marginBottom: 16 }}
      />

      <Card style={{ maxWidth: 500 }}>
        <Form form={form} layout="vertical" onFinish={handleSubmit}>
          {/* 轉出帳號 */}
          <Form.Item
            label="轉出帳號（扣款方）"
            name="fromAccountNo"
            rules={[{ required: true, message: '請選擇轉出帳號' }]}
          >
            <Select
              showSearch
              placeholder="請選擇轉出帳號"
              optionFilterProp="children"
              onChange={handleFromChange}
              filterOption={(input, option) =>
                option.children.toLowerCase().includes(input.toLowerCase())
              }
            >
              {accounts.map((a) => (
                <Option key={a.accountNo} value={a.accountNo}>
                  {a.accountNo} — {a.accountName}（餘額：NT$ {Number(a.balance).toLocaleString()}）
                </Option>
              ))}
            </Select>
          </Form.Item>

          {selectedFromAccount && (
            <Alert
              message={`可用餘額：NT$ ${Number(selectedFromAccount.balance).toLocaleString(undefined, { minimumFractionDigits: 2 })}`}
              type="warning"
              style={{ marginBottom: 16 }}
            />
          )}

          <Divider>
            <SwapOutlined /> 轉帳至
          </Divider>

          {/* 轉入帳號 */}
          <Form.Item
            label="轉入帳號（收款方）"
            name="toAccountNo"
            rules={[{ required: true, message: '請選擇轉入帳號' }]}
          >
            <Select
              showSearch
              placeholder="請選擇轉入帳號"
              optionFilterProp="children"
              filterOption={(input, option) =>
                option.children.toLowerCase().includes(input.toLowerCase())
              }
            >
              {accounts.map((a) => (
                <Option key={a.accountNo} value={a.accountNo}>
                  {a.accountNo} — {a.accountName}
                </Option>
              ))}
            </Select>
          </Form.Item>

          {/* 轉帳金額 */}
          <Form.Item
            label="轉帳金額（NT$）"
            name="amount"
            rules={[
              { required: true, message: '請輸入轉帳金額' },
              { type: 'number', min: 0.01, message: '金額必須大於 0' },
            ]}
          >
            <InputNumber
              style={{ width: '100%' }}
              min={0.01}
              step={100}
              precision={2}
              placeholder="0.00"
              formatter={(value) => `${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')}
              parser={(value) => value.replace(/,/g, '')}
            />
          </Form.Item>

          {/* 摘要 */}
          <Form.Item label="摘要" name="description">
            <Input placeholder="例如：房租（選填）" />
          </Form.Item>

          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading} block>
              確認轉帳
            </Button>
          </Form.Item>
        </Form>
      </Card>
    </div>
  );
};

export default Transfer;
