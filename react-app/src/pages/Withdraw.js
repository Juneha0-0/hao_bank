/**
 * 提款頁面
 *
 * 功能：選擇帳號並輸入金額進行提款
 *
 * 【併發控制展示】
 * 當兩個人同時對同一帳戶提款時，後端使用「悲觀鎖」來防止餘額變負數：
 * 1. 第一個請求鎖定帳戶資料列 → 讀取餘額 → 扣款 → 釋放鎖
 * 2. 第二個請求等待第一個完成 → 讀取最新餘額 → 若餘額不足則拒絕
 *
 * 前端不需要特別處理併發，這是後端的職責。
 * 前端只需要正確處理「餘額不足」的錯誤回應即可。
 */
import React, { useState, useEffect } from 'react';
import {
  Form, InputNumber, Button, Card, message, Typography, Select, Input, Result, Alert,
} from 'antd';
import { useLocation, useNavigate } from 'react-router-dom';
import { withdraw, getAllAccounts } from '../api/api';

const { Title } = Typography;
const { Option } = Select;

const Withdraw = () => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [accounts, setAccounts] = useState([]);
  const [result, setResult] = useState(null);
  /** 當前選擇的帳戶（用於顯示可用餘額） */
  const [selectedAccount, setSelectedAccount] = useState(null);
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
    if (location.state?.accountNo) {
      form.setFieldValue('accountNo', location.state.accountNo);
      // 找到對應帳戶並設為已選擇
      const acc = accounts.find((a) => a.accountNo === location.state.accountNo);
      if (acc) setSelectedAccount(acc);
    }
  }, [location.state, form, accounts]);

  /** 帳號選擇改變時，更新已選帳戶（顯示餘額提示） */
  const handleAccountChange = (accountNo) => {
    const acc = accounts.find((a) => a.accountNo === accountNo);
    setSelectedAccount(acc);
  };

  const handleSubmit = async (values) => {
    try {
      setLoading(true);
      const res = await withdraw(values);
      if (res.success) {
        message.success('提款成功！');
        setResult(res.data);
      } else {
        message.error(res.message);
      }
    } catch (error) {
      message.error('提款失敗：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  if (result) {
    return (
      <Result
        status="success"
        title="提款成功！"
        subTitle={
          <div>
            <p>帳號：{result.accountNo}</p>
            <p>提款金額：NT$ {Number(result.amount).toLocaleString(undefined, { minimumFractionDigits: 2 })}</p>
            <p>交易前餘額：NT$ {Number(result.balanceBefore).toLocaleString(undefined, { minimumFractionDigits: 2 })}</p>
            <p>交易後餘額：NT$ {Number(result.balanceAfter).toLocaleString(undefined, { minimumFractionDigits: 2 })}</p>
            <p>交易編號：{result.transactionNo}</p>
          </div>
        }
        extra={[
          <Button type="primary" key="again" onClick={() => { setResult(null); form.resetFields(); setSelectedAccount(null); }}>
            繼續提款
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
      <Title level={3}>提款</Title>

      {/* 併發控制提示訊息 */}
      <Alert
        message="併發安全保護"
        description="系統使用悲觀鎖（Pessimistic Lock）保護提款操作。即使多人同時提款，系統也能正確處理，不會出現餘額變負數的情況。"
        type="info"
        showIcon
        style={{ marginBottom: 16 }}
      />

      <Card style={{ maxWidth: 500 }}>
        <Form form={form} layout="vertical" onFinish={handleSubmit}>
          <Form.Item
            label="帳號"
            name="accountNo"
            rules={[{ required: true, message: '請選擇帳號' }]}
          >
            <Select
              showSearch
              placeholder="請選擇或搜尋帳號"
              optionFilterProp="children"
              onChange={handleAccountChange}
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

          {/* 顯示選擇帳戶的可用餘額 */}
          {selectedAccount && (
            <Alert
              message={`可用餘額：NT$ ${Number(selectedAccount.balance).toLocaleString(undefined, { minimumFractionDigits: 2 })}`}
              type="warning"
              style={{ marginBottom: 16 }}
            />
          )}

          <Form.Item
            label="提款金額（NT$）"
            name="amount"
            rules={[
              { required: true, message: '請輸入提款金額' },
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

          <Form.Item label="摘要" name="description">
            <Input placeholder="例如：生活費（選填）" />
          </Form.Item>

          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading} block>
              確認提款
            </Button>
          </Form.Item>
        </Form>
      </Card>
    </div>
  );
};

export default Withdraw;
