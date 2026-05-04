import React, { useState, useEffect } from 'react';
import {
  Card,
  Form,
  Select,
  DatePicker,
  Input,
  Button,
  Row,
  Col,
  message,
  Table,
  Tag,
  Space,
  Tabs,
  Divider,
  Alert,
  Modal,
} from 'antd';
import { SaveOutlined, WarningOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import dayjs from 'dayjs';
import { vesselApi, voyageApi, safetyEventApi, maintenanceApi } from '../services/api';
import { Vessel, Voyage, SafetyEvent, MaintenanceRecord } from '../types';

const { TabPane } = Tabs;
const { TextArea } = Input;

const SafetyManagementPage: React.FC = () => {
  const [vessels, setVessels] = useState<Vessel[]>([]);
  const [voyages, setVoyages] = useState<Voyage[]>([]);
  const [safetyEvents, setSafetyEvents] = useState<SafetyEvent[]>([]);
  const [maintenanceRecords, setMaintenanceRecords] = useState<MaintenanceRecord[]>([]);
  const [selectedVessel, setSelectedVessel] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [activeTab, setActiveTab] = useState('event');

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

  const fetchVoyages = async (vesselId?: number) => {
    try {
      const params = vesselId ? { vesselId } : {};
      const result = await voyageApi.getList(params);
      if (result.success) {
        setVoyages(result.data.records || result.data || []);
      }
    } catch (error) {
      console.error('获取航次列表失败', error);
    }
  };

  const fetchSafetyEvents = async () => {
    try {
      const result = await safetyEventApi.getList();
      if (result.success) {
        setSafetyEvents(result.data.records || result.data || []);
      }
    } catch (error) {
      console.error('获取安全事件列表失败', error);
    }
  };

  const fetchMaintenanceRecords = async () => {
    try {
      const result = await maintenanceApi.getList();
      if (result.success) {
        setMaintenanceRecords(result.data.records || result.data || []);
      }
    } catch (error) {
      console.error('获取维护记录列表失败', error);
    }
  };

  useEffect(() => {
    fetchVessels();
    fetchVoyages();
    fetchSafetyEvents();
    fetchMaintenanceRecords();
  }, []);

  const onSafetyEventFinish = async (values: any) => {
    setLoading(true);
    try {
      const payload = {
        ...values,
        reportedAt: values.reportedAt?.format('YYYY-MM-DD HH:mm'),
      };

      const result = await safetyEventApi.create(payload);
      if (result.success) {
        message.success('安全事件上报成功');
        fetchSafetyEvents();
      } else {
        message.error(result.message || '提交失败');
      }
    } catch (error: any) {
      message.error(error.response?.data?.message || '提交失败');
    } finally {
      setLoading(false);
    }
  };

  const onMaintenanceFinish = async (values: any) => {
    setLoading(true);
    try {
      const payload = {
        ...values,
        startedAt: values.startedAt?.format('YYYY-MM-DD HH:mm'),
        completedAt: values.completedAt?.format('YYYY-MM-DD HH:mm'),
      };

      const result = await maintenanceApi.create(payload);
      if (result.success) {
        message.success('维护记录提交成功');
        fetchMaintenanceRecords();
      } else {
        message.error(result.message || '提交失败');
      }
    } catch (error: any) {
      message.error(error.response?.data?.message || '提交失败');
    } finally {
      setLoading(false);
    }
  };

  const getSeverityColor = (severity: string) => {
    const severityMap: Record<string, string> = {
      MINOR: 'blue',
      MODERATE: 'orange',
      MAJOR: 'red',
      CATASTROPHIC: 'purple',
    };
    return severityMap[severity] || 'default';
  };

  const getSeverityName = (severity: string) => {
    const severityMap: Record<string, string> = {
      MINOR: '轻微',
      MODERATE: '中等',
      MAJOR: '重大',
      CATASTROPHIC: '灾难性',
    };
    return severityMap[severity] || severity;
  };

  const getEventTypeColor = (type: string) => {
    const typeMap: Record<string, string> = {
      NEAR_MISS: 'gold',
      COLLISION_RISK: 'orange',
      GROUNDING_RISK: 'orange',
      FIRE_DRILL: 'blue',
      MAN_OVERBOARD_DRILL: 'blue',
      POLLUTION: 'red',
      MEDICAL_EMERGENCY: 'red',
      PIRACY_ENCOUNTER: 'purple',
      HEAVY_WEATHER: 'orange',
    };
    return typeMap[type] || 'default';
  };

  const getEventTypeName = (type: string) => {
    const typeMap: Record<string, string> = {
      NEAR_MISS: '未遂事件',
      COLLISION_RISK: '碰撞风险',
      GROUNDING_RISK: '搁浅风险',
      FIRE_DRILL: '消防演习',
      MAN_OVERBOARD_DRILL: '人员落水演习',
      POLLUTION: '污染事件',
      MEDICAL_EMERGENCY: '医疗紧急',
      PIRACY_ENCOUNTER: '海盗遭遇',
      HEAVY_WEATHER: '恶劣天气',
    };
    return typeMap[type] || type;
  };

  const safetyEventColumns: ColumnsType<SafetyEvent> = [
    {
      title: '事件类型',
      dataIndex: 'eventType',
      key: 'eventType',
      render: (type) => <Tag color={getEventTypeColor(type)}>{getEventTypeName(type)}</Tag>,
    },
    {
      title: '严重程度',
      dataIndex: 'severity',
      key: 'severity',
      render: (severity) => (
        <Tag color={getSeverityColor(severity)}>{getSeverityName(severity)}</Tag>
      ),
    },
    {
      title: '描述',
      dataIndex: 'description',
      key: 'description',
      ellipsis: true,
    },
    {
      title: '采取的措施',
      dataIndex: 'actions',
      key: 'actions',
      ellipsis: true,
    },
    {
      title: '报告人',
      dataIndex: 'reportedBy',
      key: 'reportedBy',
    },
    {
      title: '报告时间',
      dataIndex: 'reportedAt',
      key: 'reportedAt',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const colors: Record<string, string> = {
          REPORTED: 'orange',
          INVESTIGATED: 'blue',
          CLOSED: 'green',
        };
        return <Tag color={colors[status] || 'default'}>{status}</Tag>;
      },
    },
  ];

  const maintenanceColumns: ColumnsType<MaintenanceRecord> = [
    {
      title: '维护类型',
      dataIndex: 'maintenanceType',
      key: 'maintenanceType',
      render: (type) => {
        const typeMap: Record<string, string> = {
          PLANNED: '计划内',
          UNPLANNED: '计划外',
          EMERGENCY: '紧急',
        };
        const colors: Record<string, string> = {
          PLANNED: 'blue',
          UNPLANNED: 'orange',
          EMERGENCY: 'red',
        };
        return <Tag color={colors[type] || 'default'}>{typeMap[type] || type}</Tag>;
      },
    },
    {
      title: '描述',
      dataIndex: 'description',
      key: 'description',
      ellipsis: true,
    },
    {
      title: '执行人',
      dataIndex: 'performedBy',
      key: 'performedBy',
    },
    {
      title: '开始时间',
      dataIndex: 'startedAt',
      key: 'startedAt',
    },
    {
      title: '完成时间',
      dataIndex: 'completedAt',
      key: 'completedAt',
      render: (val) => val || '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const colors: Record<string, string> = {
          OPEN: 'red',
          IN_PROGRESS: 'orange',
          COMPLETED: 'green',
        };
        return <Tag color={colors[status] || 'default'}>{status}</Tag>;
      },
    },
  ];

  return (
    <div className="space-y-6">
      <Alert
        message={
          <Space>
            <ExclamationCircleOutlined />
            <span>重大(MAJOR)及以上严重程度的安全事件需在2小时内上报公司</span>
          </Space>
        }
        type="warning"
        showIcon
      />

      <Card>
        <Tabs activeKey={activeTab} onChange={setActiveTab}>
          <TabPane tab="安全事件上报" key="event">
            <Form layout="vertical" onFinish={onSafetyEventFinish}>
              <Row gutter={16}>
                <Col span={6}>
                  <Form.Item name="vesselId" label="船舶">
                    <Select
                      placeholder="请选择船舶"
                      options={vessels.map(v => ({ label: v.name, value: v.id }))}
                    />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item name="voyageId" label="航次">
                    <Select
                      placeholder="请选择航次"
                      options={voyages
                        .filter(v => !selectedVessel || v.vesselId === selectedVessel)
                        .map(v => ({ label: v.voyageNo, value: v.id }))}
                    />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item
                    name="eventType"
                    label="事件类型"
                    rules={[{ required: true, message: '请选择事件类型' }]}
                  >
                    <Select
                      placeholder="请选择事件类型"
                      options={[
                        { label: '未遂事件', value: 'NEAR_MISS' },
                        { label: '碰撞风险', value: 'COLLISION_RISK' },
                        { label: '搁浅风险', value: 'GROUNDING_RISK' },
                        { label: '消防演习', value: 'FIRE_DRILL' },
                        { label: '人员落水演习', value: 'MAN_OVERBOARD_DRILL' },
                        { label: '污染事件', value: 'POLLUTION' },
                        { label: '医疗紧急', value: 'MEDICAL_EMERGENCY' },
                        { label: '海盗遭遇', value: 'PIRACY_ENCOUNTER' },
                        { label: '恶劣天气', value: 'HEAVY_WEATHER' },
                      ]}
                    />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item
                    name="severity"
                    label="严重程度"
                    rules={[{ required: true, message: '请选择严重程度' }]}
                  >
                    <Select
                      placeholder="请选择严重程度"
                      options={[
                        { label: '轻微', value: 'MINOR' },
                        { label: '中等', value: 'MODERATE' },
                        { label: '重大', value: 'MAJOR' },
                        { label: '灾难性', value: 'CATASTROPHIC' },
                      ]}
                    />
                  </Form.Item>
                </Col>
              </Row>

              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item
                    name="description"
                    label="事件描述"
                    rules={[{ required: true, message: '请输入事件描述' }]}
                  >
                    <TextArea rows={4} placeholder="请详细描述事件经过" />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item name="actions" label="采取的措施">
                    <TextArea rows={4} placeholder="请描述已采取的措施" />
                  </Form.Item>
                </Col>
              </Row>

              <Row gutter={16}>
                <Col span={6}>
                  <Form.Item name="reportedBy" label="报告人">
                    <Input placeholder="报告人姓名" />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item
                    name="reportedAt"
                    label="报告时间"
                    initialValue={dayjs()}
                  >
                    <DatePicker
                      showTime
                      style={{ width: '100%' }}
                      format="YYYY-MM-DD HH:mm"
                    />
                  </Form.Item>
                </Col>
              </Row>

              <Form.Item>
                <Button
                  type="primary"
                  htmlType="submit"
                  icon={<SaveOutlined />}
                  loading={loading}
                  size="large"
                  danger
                >
                  上报安全事件
                </Button>
              </Form.Item>
            </Form>
          </TabPane>

          <TabPane tab="维护保养记录" key="maintenance">
            <Form layout="vertical" onFinish={onMaintenanceFinish}>
              <Row gutter={16}>
                <Col span={6}>
                  <Form.Item name="vesselId" label="船舶">
                    <Select
                      placeholder="请选择船舶"
                      options={vessels.map(v => ({ label: v.name, value: v.id }))}
                    />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item
                    name="maintenanceType"
                    label="维护类型"
                    rules={[{ required: true, message: '请选择维护类型' }]}
                  >
                    <Select
                      placeholder="请选择维护类型"
                      options={[
                        { label: '计划内', value: 'PLANNED' },
                        { label: '计划外', value: 'UNPLANNED' },
                        { label: '紧急', value: 'EMERGENCY' },
                      ]}
                    />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item
                    name="status"
                    label="状态"
                    initialValue="OPEN"
                  >
                    <Select
                      options={[
                        { label: '待开始', value: 'OPEN' },
                        { label: '进行中', value: 'IN_PROGRESS' },
                        { label: '已完成', value: 'COMPLETED' },
                      ]}
                    />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item name="performedBy" label="执行人">
                    <Input placeholder="执行人姓名" />
                  </Form.Item>
                </Col>
              </Row>

              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item
                    name="description"
                    label="维护描述"
                    rules={[{ required: true, message: '请输入维护描述' }]}
                  >
                    <TextArea rows={3} placeholder="请描述维护内容" />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item name="startedAt" label="开始时间">
                    <DatePicker
                      showTime
                      style={{ width: '100%' }}
                      format="YYYY-MM-DD HH:mm"
                    />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item name="completedAt" label="完成时间">
                    <DatePicker
                      showTime
                      style={{ width: '100%' }}
                      format="YYYY-MM-DD HH:mm"
                    />
                  </Form.Item>
                </Col>
              </Row>

              <Form.Item>
                <Button
                  type="primary"
                  htmlType="submit"
                  icon={<SaveOutlined />}
                  loading={loading}
                  size="large"
                >
                  提交维护记录
                </Button>
              </Form.Item>
            </Form>
          </TabPane>
        </Tabs>
      </Card>

      <Card title="安全事件记录">
        <Table
          columns={safetyEventColumns}
          dataSource={safetyEvents}
          rowKey="id"
          pagination={{ pageSize: 10 }}
          scroll={{ x: 1200 }}
        />
      </Card>

      <Card title="维护保养记录">
        <Table
          columns={maintenanceColumns}
          dataSource={maintenanceRecords}
          rowKey="id"
          pagination={{ pageSize: 10 }}
        />
      </Card>
    </div>
  );
};

export default SafetyManagementPage;
