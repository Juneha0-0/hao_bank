/**
 * 存款頁面
 *
 * 功能：選擇帳號並輸入金額進行存款
 *
 * 特色：
 * 1. 帳號下拉選單顯示帳戶名稱和餘額，方便識別
 * 2. 存款成功後顯示交易結果
 * 3. 支援從帳戶詳情頁帶入帳號（透過 React Router 的 state）
 *
 * useLocation().state：
 * React Router 允許在導航時傳遞額外資料（state），
 * 例如從帳戶詳情頁點「存款」按鈕時，會帶入 accountNo，
 * 這裡自動填入表單，省去使用者重新選擇的步驟。
 */
import React, { useState, useEffect } from 'react';
import {
  Form, InputNumber, Button, Card, message, Typography, Select, Input, Result,
} from 'antd';
import { useLocation, useNavigate } from 'react-router-dom';
import { deposit, getAllAccounts } from '../api/api';

const { Title } = Typography;
const { Option } = Select;

const Deposit = () => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [accounts, setAccounts] = useState([]);
  /** 存款成功的交易結果 */
  const [result, setResult] = useState(null);
  const location = useLocation();
  const navigate = useNavigate();

  useEffect(() => {
    fetchAccounts();
  }, []);

  const fetchAccounts = async () => {
    try {
      const res = await getAllAccounts();
      if (res.success) {
        // 只顯示啟用中的帳戶
        setAccounts(res.data.filter((a) => a.status === 'ACTIVE'));
      }
    } catch (error) {
      message.error('載入帳戶失敗：' + error.message);
    }
  };

  /**
   * 如果從其他頁面帶入了帳號，自動填入表單
   * location.state?.accountNo 是可選鏈式存取（Optional Chaining）
   */
  useEffect(() => {
    if (location.state?.accountNo) {
      form.setFieldValue('accountNo', location.state.accountNo);
    }
  }, [location.state, form]);

  /** 提交存款 */
  const handleSubmit = async (values) => {
    try {
      setLoading(true);
      const res = await deposit(values);
      if (res.success) {
        message.success('存款成功！');
        setResult(res.data);
      } else {
        message.error(res.message);
      }
    } catch (error) {
      message.error('存款失敗：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  // 存款成功後顯示結果
  if (result) {
    return (
      <Result
        status="success"
        title="存款成功！"
        subTitle={
          <div>
            <p>帳號：{result.accountNo}</p>
            <p>存款金額：NT$ {Number(result.amount).toLocaleString(undefined, { minimumFractionDigits: 2 })}</p>
            <p>交易前餘額：NT$ {Number(result.balanceBefore).toLocaleString(undefined, { minimumFractionDigits: 2 })}</p>
            <p>交易後餘額：NT$ {Number(result.balanceAfter).toLocaleString(undefined, { minimumFractionDigits: 2 })}</p>
            <p>交易編號：{result.transactionNo}</p>
          </div>
        }
        extra={[
          <Button type="primary" key="again" onClick={() => { setResult(null); form.resetFields(); }}>
            繼續存款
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
      <Title level={3}>存款</Title>
      <Card style={{ maxWidth: 500 }}>
        <Form form={form} layout="vertical" onFinish={handleSubmit}>
          {/* 帳號選擇 */}
          <Form.Item
            label="帳號"
            name="accountNo"
            rules={[{ required: true, message: '請選擇帳號' }]}
          >
            <Select
              showSearch
              placeholder="請選擇或搜尋帳號"
              optionFilterProp="children"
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

          {/* 存款金額 */}
          <Form.Item
            label="存款金額（NT$）"
            name="amount"
            rules={[
              { required: true, message: '請輸入存款金額' },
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
            <Input placeholder="例如：薪資存入（選填）" />
          </Form.Item>

          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading} block>
              確認存款
            </Button>
          </Form.Item>
        </Form>
      </Card>
    </div>
  );
};

export default Deposit;
