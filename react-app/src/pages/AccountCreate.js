/**
 * 開戶頁面
 *
 * 功能：填寫開戶表單，提交後建立新帳戶
 *
 * 使用的 Ant Design 元件：
 * - Form：表單元件，內建驗證、提交等功能
 * - Input：輸入框
 * - Select：下拉選單
 * - InputNumber：數字輸入框（帶增減按鈕）
 * - Card：卡片容器
 *
 * Form 的使用方式：
 * 1. Form.useForm() 建立表單實例
 * 2. Form.Item 包裹每個表單欄位，定義驗證規則
 * 3. form.validateFields() 驗證所有欄位
 * 4. form.resetFields() 重置表單
 */
import React, { useState } from 'react';
import { Form, Input, Select, InputNumber, Button, Card, message, Typography, Result } from 'antd';
import { useNavigate } from 'react-router-dom';
import { createAccount } from '../api/api';

const { Title } = Typography;
const { Option } = Select;

const AccountCreate = () => {
  /**
   * Form.useForm() 回傳一個表單實例
   * 透過此實例可以程式化地操作表單（驗證、取值、重置等）
   */
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  /** 開戶成功後的帳戶資訊 */
  const [createdAccount, setCreatedAccount] = useState(null);
  const navigate = useNavigate();

  /**
   * 表單提交處理函式
   * @param {object} values - 表單欄位值（自動由 Ant Design Form 收集）
   */
  const handleSubmit = async (values) => {
    try {
      setLoading(true);
      const res = await createAccount(values);
      if (res.success) {
        message.success('開戶成功！');
        setCreatedAccount(res.data);
      } else {
        message.error(res.message);
      }
    } catch (error) {
      message.error('開戶失敗：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  // 開戶成功後顯示結果頁面
  if (createdAccount) {
    return (
      <Result
        status="success"
        title="開戶成功！"
        subTitle={`帳號：${createdAccount.accountNo}，戶名：${createdAccount.accountName}`}
        extra={[
          <Button
            type="primary"
            key="detail"
            onClick={() => navigate(`/accounts/${createdAccount.accountNo}`)}
          >
            查看帳戶詳情
          </Button>,
          <Button
            key="new"
            onClick={() => {
              setCreatedAccount(null);
              form.resetFields();
            }}
          >
            繼續開戶
          </Button>,
          <Button key="list" onClick={() => navigate('/accounts')}>
            回到帳戶列表
          </Button>,
        ]}
      />
    );
  }

  return (
    <div>
      <Title level={3}>開戶申請</Title>

      <Card style={{ maxWidth: 600 }}>
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
          initialValues={{
            accountType: 'SAVINGS',
            initialBalance: 0,
          }}
        >
          {/* 戶名 */}
          <Form.Item
            label="戶名"
            name="accountName"
            rules={[
              { required: true, message: '請輸入戶名' },
              { min: 2, max: 50, message: '戶名長度須為 2~50 字' },
            ]}
          >
            <Input placeholder="請輸入帳戶持有人姓名" />
          </Form.Item>

          {/* 帳戶類型 */}
          <Form.Item
            label="帳戶類型"
            name="accountType"
            rules={[{ required: true, message: '請選擇帳戶類型' }]}
          >
            <Select>
              <Option value="SAVINGS">儲蓄帳戶 — 一般存取款，有活期利息</Option>
              <Option value="CHECKING">支票帳戶 — 可開立支票</Option>
              <Option value="FIXED_DEPOSIT">定期存款帳戶 — 固定期限，利率較高</Option>
            </Select>
          </Form.Item>

          {/* 初始存款金額 */}
          <Form.Item
            label="初始存款金額（NT$）"
            name="initialBalance"
            rules={[
              { required: true, message: '請輸入初始存款金額' },
              {
                type: 'number',
                min: 0,
                message: '金額不能為負數',
              },
            ]}
          >
            <InputNumber
              style={{ width: '100%' }}
              min={0}
              step={100}
              precision={2}
              placeholder="0.00"
              formatter={(value) => `${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')}
              parser={(value) => value.replace(/,/g, '')}
            />
          </Form.Item>

          {/* 身分證字號 */}
          <Form.Item
            label="身分證字號"
            name="idNumber"
            rules={[
              { required: true, message: '請輸入身分證字號' },
              { max: 20, message: '長度不能超過 20 字' },
            ]}
          >
            <Input placeholder="例如：A123456789" />
          </Form.Item>

          {/* 聯絡電話 */}
          <Form.Item
            label="聯絡電話"
            name="phone"
            rules={[{ max: 20, message: '長度不能超過 20 字' }]}
          >
            <Input placeholder="例如：0912345678" />
          </Form.Item>

          {/* 聯絡地址 */}
          <Form.Item
            label="聯絡地址"
            name="address"
            rules={[{ max: 200, message: '長度不能超過 200 字' }]}
          >
            <Input.TextArea placeholder="請輸入聯絡地址" rows={2} />
          </Form.Item>

          {/* 按鈕區 */}
          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading} style={{ marginRight: 8 }}>
              確認開戶
            </Button>
            <Button onClick={() => form.resetFields()}>重置</Button>
          </Form.Item>
        </Form>
      </Card>
    </div>
  );
};

export default AccountCreate;
