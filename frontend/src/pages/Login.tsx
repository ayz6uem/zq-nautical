import React, { useState } from 'react';
import { Form, Input, Button, Card, message } from 'antd';
import { UserOutlined, LockOutlined, ShipOutlined } from '@ant-design/icons';
import { authApi } from '../services/api';

interface LoginProps {
  onLogin: (username: string, token: string) => void;
}

const Login: React.FC<LoginProps> = ({ onLogin }) => {
  const [loading, setLoading] = useState(false);

  const onFinish = async (values: { username: string; password: string }) => {
    setLoading(true);
    try {
      const result = await authApi.login(values.username, values.password);
      if (result.success) {
        message.success('登录成功');
        onLogin(values.username, result.data.token);
      } else {
        message.error(result.message || '登录失败');
      }
    } catch (error: any) {
      message.error(error.response?.data?.message || '登录失败，请检查用户名和密码');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-blue-500 to-blue-700">
      <Card className="w-96 shadow-2xl">
        <div className="text-center mb-8">
          <ShipOutlined className="text-6xl text-blue-500 mb-4" />
          <h1 className="text-2xl font-bold text-gray-800">船舶航海日志系统</h1>
          <p className="text-gray-500 mt-2">Vessel Navigation Log System</p>
        </div>
        <Form
          name="login"
          onFinish={onFinish}
          autoComplete="off"
          size="large"
        >
          <Form.Item
            name="username"
            rules={[{ required: true, message: '请输入用户名' }]}
          >
            <Input prefix={<UserOutlined />} placeholder="用户名" />
          </Form.Item>

          <Form.Item
            name="password"
            rules={[{ required: true, message: '请输入密码' }]}
          >
            <Input.Password prefix={<LockOutlined />} placeholder="密码" />
          </Form.Item>

          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading} block className="h-12 text-lg">
              登录
            </Button>
          </Form.Item>
        </Form>
        <div className="text-center text-gray-500 text-sm">
          <p>默认账号: admin / admin123</p>
          <p>船长账号: captain / captain123</p>
          <p>驾驶员账号: officer / officer123</p>
        </div>
      </Card>
    </div>
  );
};

export default Login;
