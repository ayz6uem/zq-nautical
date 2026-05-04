import React, { useState, useEffect } from 'react';
import {
  Card,
  Row,
  Col,
  Statistic,
  Table,
  Select,
  Button,
  message,
  Tabs,
  Tag,
  Space,
  DatePicker,
} from 'antd';
import {
  ShipOutlined,
  CompassOutlined,
  RiseOutlined,
  SafetyOutlined,
  TeamOutlined,
  DownloadOutlined,
  EnvironmentOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  BarChart,
  Bar,
  PieChart,
  Pie,
  Cell,
  ResponsiveContainer,
  AreaChart,
  Area,
} from 'recharts';
import dayjs from 'dayjs';
import { statisticsApi, vesselApi, voyageApi } from '../services/api';
import { Statistics as StatisticsType, Vessel, Voyage } from '../types';

const { TabPane } = Tabs;
const { RangePicker } = DatePicker;

const COLORS = ['#0088FE', '#00C49F', '#FFBB28', '#FF8042', '#8884d8', '#82ca9d'];

const StatisticsPage: React.FC = () => {
  const [stats, setStats] = useState<StatisticsType | null>(null);
  const [vessels, setVessels] = useState<Vessel[]>([]);
  const [voyages, setVoyages] = useState<Voyage[]>([]);
  const [selectedVoyage, setSelectedVoyage] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);

  const fetchStats = async () => {
    try {
      const result = await statisticsApi.getSummary();
      if (result.success) {
        setStats(result.data);
      }
    } catch (error) {
      console.error('获取统计数据失败', error);
    }
  };

  const fetchVessels = async () => {
    try {
      const result = await vesselApi.getList();
      if (result.success) {
        setVessels(result.data.records || result.data || []);
      }
    } catch (error) {
      message.error('获取船舶列表失败');
    }
  };

  const fetchVoyages = async () => {
    try {
      const result = await voyageApi.getList();
      if (result.success) {
        setVoyages(result.data.records || result.data || []);
      }
    } catch (error) {
      console.error('获取航次列表失败', error);
    }
  };

  useEffect(() => {
    fetchStats();
    fetchVessels();
    fetchVoyages();
  }, []);

  const handleExportReport = async () => {
    if (!selectedVoyage) {
      message.warning('请先选择航次');
      return;
    }
    setLoading(true);
    try {
      const blob = await statisticsApi.exportVoyageReport(selectedVoyage);
      const url = window.URL.createObjectURL(new Blob([blob]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `voyage-report-${selectedVoyage}.xlsx`);
      document.body.appendChild(link);
      link.click();
      link.remove();
      message.success('导出成功');
    } catch (error) {
      message.error('导出失败');
    } finally {
      setLoading(false);
    }
  };

  const mockMonthlyData = [
    { month: '1月', distance: 1200, fuel: 450 },
    { month: '2月', distance: 1500, fuel: 520 },
    { month: '3月', distance: 1800, fuel: 580 },
    { month: '4月', distance: 1600, fuel: 490 },
    { month: '5月', distance: 2100, fuel: 650 },
    { month: '6月', distance: 1900, fuel: 590 },
  ];

  const mockVesselTypeData = [
    { name: '货船', value: 8 },
    { name: '油轮', value: 5 },
    { name: '集装箱', value: 12 },
    { name: '客船', value: 3 },
    { name: '渔船', value: 2 },
    { name: '拖船', value: 4 },
  ];

  const mockSafetyEventData = [
    { type: '未遂事件', count: 12 },
    { type: '碰撞风险', count: 5 },
    { type: '搁浅风险', count: 3 },
    { type: '消防演习', count: 20 },
    { type: '人员落水演习', count: 8 },
    { type: '污染事件', count: 2 },
  ];

  const mockPortCallData = [
    { port: '上海港', count: 15 },
    { port: '宁波港', count: 12 },
    { port: '深圳港', count: 10 },
    { port: '青岛港', count: 8 },
    { port: '天津港', count: 6 },
    { port: '大连港', count: 5 },
  ];

  const mockAvgSpeedData = [
    { month: '1月', avgSpeed: 14.2 },
    { month: '2月', avgSpeed: 13.8 },
    { month: '3月', avgSpeed: 14.5 },
    { month: '4月', avgSpeed: 15.1 },
    { month: '5月', avgSpeed: 14.7 },
    { month: '6月', avgSpeed: 14.3 },
  ];

  const voyageColumns: ColumnsType<Voyage> = [
    {
      title: '航次号',
      dataIndex: 'voyageNo',
      key: 'voyageNo',
    },
    {
      title: '出发港',
      dataIndex: 'departurePort',
      key: 'departurePort',
    },
    {
      title: '目的港',
      dataIndex: 'arrivalPort',
      key: 'arrivalPort',
    },
    {
      title: '出发时间',
      dataIndex: 'departureTime',
      key: 'departureTime',
    },
    {
      title: '计划航程',
      dataIndex: 'distance',
      key: 'distance',
      render: (val) => val ? `${val.toLocaleString()} 海里` : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const colors: Record<string, string> = {
          PLANNED: 'orange',
          IN_PROGRESS: 'blue',
          COMPLETED: 'green',
          CANCELLED: 'red',
        };
        const names: Record<string, string> = {
          PLANNED: '计划中',
          IN_PROGRESS: '进行中',
          COMPLETED: '已完成',
          CANCELLED: '已取消',
        };
        return <Tag color={colors[status] || 'default'}>{names[status] || status}</Tag>;
      },
    },
  ];

  return (
    <div className="space-y-6">
      <Row gutter={16}>
        <Col span={4}>
          <Card>
            <Statistic
              title="船舶总数"
              value={stats?.totalVessels || 0}
              prefix={<ShipOutlined />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        <Col span={4}>
          <Card>
            <Statistic
              title="运营中船舶"
              value={stats?.activeVessels || 0}
              prefix={<EnvironmentOutlined />}
              valueStyle={{ color: '#52c41a' }}
            />
          </Card>
        </Col>
        <Col span={4}>
          <Card>
            <Statistic
              title="总航次"
              value={stats?.totalVoyages || 0}
              prefix={<CompassOutlined />}
              valueStyle={{ color: '#13c2c2' }}
            />
          </Card>
        </Col>
        <Col span={4}>
          <Card>
            <Statistic
              title="总航行里程"
              value={stats?.totalDistance || 0}
              suffix="海里"
              prefix={<RiseOutlined />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        <Col span={4}>
          <Card>
            <Statistic
              title="总燃油消耗"
              value={stats?.totalFuelConsumption || 0}
              suffix="吨"
              prefix={<RiseOutlined />}
              valueStyle={{ color: '#faad14' }}
            />
          </Card>
        </Col>
        <Col span={4}>
          <Card>
            <Statistic
              title="安全事件"
              value={stats?.safetyEventCount || 0}
              prefix={<SafetyOutlined />}
              valueStyle={{ color: '#ff4d4f' }}
            />
          </Card>
        </Col>
      </Row>

      <Card>
        <Tabs defaultActiveKey="distance">
          <TabPane tab="航行里程趋势" key="distance">
            <div style={{ height: 400 }}>
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={mockMonthlyData}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="month" />
                  <YAxis />
                  <Tooltip />
                  <Legend />
                  <Area
                    type="monotone"
                    dataKey="distance"
                    stroke="#1890ff"
                    fill="#1890ff"
                    fillOpacity={0.3}
                    name="航行里程(海里)"
                  />
                </AreaChart>
              </ResponsiveContainer>
            </div>
          </TabPane>

          <TabPane tab="燃油消耗趋势" key="fuel">
            <div style={{ height: 400 }}>
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={mockMonthlyData}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="month" />
                  <YAxis />
                  <Tooltip />
                  <Legend />
                  <Line
                    type="monotone"
                    dataKey="fuel"
                    stroke="#faad14"
                    strokeWidth={2}
                    name="燃油消耗(吨)"
                  />
                </LineChart>
              </ResponsiveContainer>
            </div>
          </TabPane>

          <TabPane tab="平均航速分析" key="speed">
            <div style={{ height: 400 }}>
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={mockAvgSpeedData}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="month" />
                  <YAxis domain={[10, 20]} />
                  <Tooltip formatter={(value) => [`${value} 节`, '平均航速']} />
                  <Legend />
                  <Line
                    type="monotone"
                    dataKey="avgSpeed"
                    stroke="#13c2c2"
                    strokeWidth={2}
                    name="平均航速(节)"
                    dot={{ r: 6 }}
                  />
                </LineChart>
              </ResponsiveContainer>
            </div>
          </TabPane>
        </Tabs>
      </Card>

      <Row gutter={16}>
        <Col span={12}>
          <Card title="船舶类型分布">
            <div style={{ height: 350 }}>
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={mockVesselTypeData}
                    cx="50%"
                    cy="50%"
                    labelLine={false}
                    label={({ name, percent }) => `${name}: ${(percent * 100).toFixed(0)}%`}
                    outerRadius={120}
                    fill="#8884d8"
                    dataKey="value"
                  >
                    {mockVesselTypeData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            </div>
          </Card>
        </Col>
        <Col span={12}>
          <Card title="港口停靠频率">
            <div style={{ height: 350 }}>
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={mockPortCallData} layout="vertical">
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis type="number" />
                  <YAxis dataKey="port" type="category" width={80} />
                  <Tooltip />
                  <Bar dataKey="count" fill="#1890ff" name="停靠次数" />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </Card>
        </Col>
      </Row>

      <Card title="安全事件统计">
        <div style={{ height: 350 }}>
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={mockSafetyEventData}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="type" />
              <YAxis />
              <Tooltip />
              <Bar dataKey="count" fill="#ff4d4f" name="事件数量">
                {mockSafetyEventData.map((entry, index) => (
                  <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                ))}
              </Bar>
            </BarChart>
          </ResponsiveContainer>
        </div>
      </Card>

      <Card title="航次报告导出">
        <Space style={{ marginBottom: 16 }}>
          <Select
            style={{ width: 300 }}
            placeholder="请选择航次"
            value={selectedVoyage}
            onChange={setSelectedVoyage}
            options={voyages.map((v) => ({
              label: `${v.voyageNo} - ${v.departurePort} → ${v.arrivalPort}`,
              value: v.id,
            }))}
            allowClear
          />
          <Button
            type="primary"
            icon={<DownloadOutlined />}
            onClick={handleExportReport}
            loading={loading}
          >
            导出航次报告 (Excel)
          </Button>
        </Space>
        <Table
          columns={voyageColumns}
          dataSource={voyages}
          rowKey="id"
          pagination={{ pageSize: 5 }}
        />
      </Card>
    </div>
  );
};

export default StatisticsPage;
