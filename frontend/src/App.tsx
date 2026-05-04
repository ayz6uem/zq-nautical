import React, { useState, useEffect } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { Layout, Menu, theme, Button, Dropdown, Avatar, Space } from 'antd';
import {
  DashboardOutlined,
  FileTextOutlined,
  CalendarOutlined,
  AnchorOutlined,
  SafetyOutlined,
  TeamOutlined,
  BarChartOutlined,
  UserOutlined,
  LogoutOutlined,
  ShipOutlined,
} from '@ant-design/icons';
import type { MenuProps } from 'antd';
import Navigation from './pages/Navigation';
import LogEntry from './pages/LogEntry';
import NoonReport from './pages/NoonReport';
import PortCall from './pages/PortCall';
import SafetyManagement from './pages/SafetyManagement';
import CrewManagement from './pages/CrewManagement';
import Statistics from './pages/Statistics';
import Login from './pages/Login';
import { authApi } from './services/api';

const { Header, Sider, Content } = Layout;

const menuItems: MenuProps['items'] = [
  {
    key: '/navigation',
    icon: <DashboardOutlined />,
    label: '航行监控',
  },
  {
    key: '/log-entry',
    icon: <FileTextOutlined />,
    label: '航海日志',
  },
  {
    key: '/noon-report',
    icon: <CalendarOutlined />,
    label: '中午报',
  },
  {
    key: '/port-call',
    icon: <AnchorOutlined />,
    label: '港口停靠',
  },
  {
    key: '/safety',
    icon: <SafetyOutlined />,
    label: '安全管理',
  },
  {
    key: '/crew',
    icon: <TeamOutlined />,
    label: '船员管理',
  },
  {
    key: '/statistics',
    icon: <BarChartOutlined />,
    label: '数据统计',
  },
];

const App: React.FC = () => {
  const [collapsed, setCollapsed] = useState(false);
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [currentUser, setCurrentUser] = useState<string>('');
  const [selectedKey, setSelectedKey] = useState('/navigation');

  useEffect(() => {
    const token = localStorage.getItem('token');
    const username = localStorage.getItem('username');
    if (token && username) {
      setIsLoggedIn(true);
      setCurrentUser(username);
    }
  }, []);

  const handleLogin = (username: string, token: string) => {
    localStorage.setItem('token', token);
    localStorage.setItem('username', username);
    setIsLoggedIn(true);
    setCurrentUser(username);
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    setIsLoggedIn(false);
    setCurrentUser('');
  };

  const userMenuItems: MenuProps['items'] = [
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: '退出登录',
      onClick: handleLogout,
    },
  ];

  if (!isLoggedIn) {
    return <Login onLogin={handleLogin} />;
  }

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider
        collapsible
        collapsed={collapsed}
        onCollapse={(value) => setCollapsed(value)}
        theme="dark"
      >
        <div className="flex items-center justify-center h-16 bg-primary-500">
          <ShipOutlined className="text-white text-2xl" />
          {!collapsed && (
            <span className="text-white text-lg font-semibold ml-2">航海日志系统</span>
          )}
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[selectedKey]}
          items={menuItems}
          onClick={({ key }) => setSelectedKey(key)}
        />
      </Sider>
      <Layout>
        <Header className="bg-white px-6 flex items-center justify-between shadow-sm">
          <h2 className="text-lg font-semibold text-gray-700">
            {menuItems.find(item => item?.key === selectedKey)?.label}
          </h2>
          <Dropdown menu={{ items: userMenuItems }} placement="bottomRight">
            <Space className="cursor-pointer hover:bg-gray-100 px-3 py-2 rounded-lg">
              <Avatar icon={<UserOutlined />} />
              <span className="text-gray-700">{currentUser}</span>
            </Space>
          </Dropdown>
        </Header>
        <Content className="m-6 p-6 bg-white rounded-lg shadow-sm min-h-[calc(100vh-184px)]">
          <Routes>
            <Route path="/" element={<Navigate to="/navigation" replace />} />
            <Route path="/navigation" element={<Navigation />} />
            <Route path="/log-entry" element={<LogEntry />} />
            <Route path="/noon-report" element={<NoonReport />} />
            <Route path="/port-call" element={<PortCall />} />
            <Route path="/safety" element={<SafetyManagement />} />
            <Route path="/crew" element={<CrewManagement />} />
            <Route path="/statistics" element={<Statistics />} />
          </Routes>
        </Content>
      </Layout>
    </Layout>
  );
};

export default App;
