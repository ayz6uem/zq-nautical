import React, { useState, useEffect } from 'react';
import {
  Card,
  Form,
  Select,
  DatePicker,
  Input,
  InputNumber,
  Button,
  Row,
  Col,
  message,
  Table,
  Tag,
  Space,
  Tabs,
  Divider,
} from 'antd';
import { SaveOutlined, PlusOutlined, ArrowRightOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import dayjs from 'dayjs';
import { vesselApi, voyageApi } from '../services/api';
import { Vessel, Voyage, PortCall } from '../types';

const { TabPane } = Tabs;
const { TextArea } = Input;

const PortCallPage: React.FC = () => {
  const [form] = Form.useForm();
  const [vessels, setVessels] = useState<Vessel[]>([]);
  const [voyages, setVoyages] = useState<Voyage[]>([]);
  const [selectedVessel, setSelectedVessel] = useState<number | null>(null);
  const [selectedVoyage, setSelectedVoyage] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [portCallList, setPortCallList] = useState<PortCall[]>([]);
  const [activeTab, setActiveTab] = useState('arrival');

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

  const fetchPortCalls = async (voyageId: number) => {
    try {
      const result = await voyageApi.getPortCalls(voyageId);
      if (result.success) {
        setPortCallList(result.data.records || result.data || []);
      }
    } catch (error) {
      console.error('获取港口停靠列表失败', error);
    }
  };

  useEffect(() => {
    fetchVessels();
    fetchVoyages();
  }, []);

  useEffect(() => {
    if (selectedVessel) {
      fetchVoyages(selectedVessel);
    }
  }, [selectedVessel]);

  useEffect(() => {
    if (selectedVoyage) {
      fetchPortCalls(selectedVoyage);
    }
  }, [selectedVoyage]);

  const handleVesselChange = (value: number) => {
    setSelectedVessel(value);
  };

  const handleVoyageChange = (value: number) => {
    setSelectedVoyage(value);
  };

  const onFinish = async (values: any) => {
    if (!values.voyageId) {
      message.warning('请选择航次');
      return;
    }

    setLoading(true);
    try {
      const payload = {
        ...values,
        arrivalTime: values.arrivalTime?.format('YYYY-MM-DD HH:mm'),
        departureTime: values.departureTime?.format('YYYY-MM-DD HH:mm'),
      };

      const result = await voyageApi.createPortCall(values.voyageId, payload);
      if (result.success) {
        message.success('港口停靠记录提交成功');
        form.resetFields();
        if (values.voyageId) {
          fetchPortCalls(values.voyageId);
        }
      } else {
        message.error(result.message || '提交失败');
      }
    } catch (error: any) {
      message.error(error.response?.data?.message || '提交失败');
    } finally {
      setLoading(false);
    }
  };

  const getCallTypeColor = (type: string) => {
    const typeMap: Record<string, string> = {
      LOADING: 'blue',
      DISCHARGING: 'green',
      BUNKERING: 'orange',
      REPAIR: 'red',
      CREW_CHANGE: 'purple',
    };
    return typeMap[type] || 'default';
  };

  const getCallTypeName = (type: string) => {
    const typeMap: Record<string, string> = {
      LOADING: '装货',
      DISCHARGING: '卸货',
      BUNKERING: '加油',
      REPAIR: '修理',
      CREW_CHANGE: '船员调换',
    };
    return typeMap[type] || type;
  };

  const getStatusColor = (status: string) => {
    const statusMap: Record<string, string> = {
      ARRIVED: 'orange',
      IN_PORT: 'blue',
      DEPARTED: 'green',
    };
    return statusMap[status] || 'default';
  };

  const getStatusName = (status: string) => {
    const statusMap: Record<string, string> = {
      ARRIVED: '已到港',
      IN_PORT: '在港',
      DEPARTED: '已离港',
    };
    return statusMap[status] || status;
  };

  const columns: ColumnsType<PortCall> = [
    {
      title: '港口名称',
      dataIndex: 'portName',
      key: 'portName',
    },
    {
      title: '港口代码',
      dataIndex: 'portCode',
      key: 'portCode',
      render: (val) => val || '-',
    },
    {
      title: '停靠类型',
      dataIndex: 'callType',
      key: 'callType',
      render: (type) => <Tag color={getCallTypeColor(type)}>{getCallTypeName(type)}</Tag>,
    },
    {
      title: '到达时间',
      dataIndex: 'arrivalTime',
      key: 'arrivalTime',
    },
    {
      title: '离港时间',
      dataIndex: 'departureTime',
      key: 'departureTime',
      render: (val) => val || '-',
    },
    {
      title: '装货量',
      dataIndex: 'cargoLoaded',
      key: 'cargoLoaded',
      render: (val) => val ? `${val.toLocaleString()} 吨` : '-',
    },
    {
      title: '卸货量',
      dataIndex: 'cargoDischarged',
      key: 'cargoDischarged',
      render: (val) => val ? `${val.toLocaleString()} 吨` : '-',
    },
    {
      title: '加油量',
      dataIndex: 'bunkerQuantity',
      key: 'bunkerQuantity',
      render: (val) => val ? `${val} 吨` : '-',
    },
    {
      title: '港口费用',
      dataIndex: 'portExpenses',
      key: 'portExpenses',
      render: (val) => val ? `$${val.toLocaleString()}` : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => <Tag color={getStatusColor(status)}>{getStatusName(status)}</Tag>,
    },
  ];

  return (
    <div className="space-y-6">
      <Card>
        <Tabs activeKey={activeTab} onChange={setActiveTab}>
          <TabPane tab="进港记录" key="arrival">
            <Form
              form={form}
              layout="vertical"
              onFinish={onFinish}
            >
              <Row gutter={16}>
                <Col span={6}>
                  <Form.Item
                    name="vesselId"
                    label="船舶"
                    rules={[{ required: true, message: '请选择船舶' }]}
                  >
                    <Select
                      placeholder="请选择船舶"
                      options={vessels.map(v => ({ label: v.name, value: v.id }))}
                      onChange={handleVesselChange}
                    />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item
                    name="voyageId"
                    label="航次"
                    rules={[{ required: true, message: '请选择航次' }]}
                  >
                    <Select
                      placeholder="请选择航次"
                      options={voyages
                        .filter(v => !selectedVessel || v.vesselId === selectedVessel)
                        .map(v => ({ label: v.voyageNo, value: v.id }))}
                      onChange={handleVoyageChange}
                    />
                  </Form.Item>
                </Col>
              </Row>

              <Divider orientation="left">港口信息</Divider>

              <Row gutter={16}>
                <Col span={6}>
                  <Form.Item
                    name="portName"
                    label="港口名称"
                    rules={[{ required: true, message: '请输入港口名称' }]}
                  >
                    <Input placeholder="例如: 上海港" />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item name="portCode" label="UN/LOCODE">
                    <Input placeholder="例如: CNSHA" />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item
                    name="callType"
                    label="停靠类型"
                    rules={[{ required: true, message: '请选择停靠类型' }]}
                  >
                    <Select
                      placeholder="请选择停靠类型"
                      options={[
                        { label: '装货', value: 'LOADING' },
                        { label: '卸货', value: 'DISCHARGING' },
                        { label: '加油', value: 'BUNKERING' },
                        { label: '修理', value: 'REPAIR' },
                        { label: '船员调换', value: 'CREW_CHANGE' },
                      ]}
                    />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item name="agentName" label="代理名称">
                    <Input placeholder="港口代理名称" />
                  </Form.Item>
                </Col>
              </Row>

              <Divider orientation="left">时间记录</Divider>

              <Row gutter={16}>
                <Col span={6}>
                  <Form.Item
                    name="arrivalTime"
                    label="到达时间 (UTC)"
                    rules={[{ required: true, message: '请选择到达时间' }]}
                  >
                    <DatePicker
                      showTime
                      style={{ width: '100%' }}
                      format="YYYY-MM-DD HH:mm"
                    />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item name="departureTime" label="离港时间 (UTC)">
                    <DatePicker
                      showTime
                      style={{ width: '100%' }}
                      format="YYYY-MM-DD HH:mm"
                      placeholder="离港时填写"
                    />
                  </Form.Item>
                </Col>
              </Row>

              <Divider orientation="left">货物与费用</Divider>

              <Row gutter={16}>
                <Col span={4}>
                  <Form.Item name="cargoLoaded" label="装货量(吨)">
                    <InputNumber style={{ width: '100%' }} min={0} />
                  </Form.Item>
                </Col>
                <Col span={4}>
                  <Form.Item name="cargoDischarged" label="卸货量(吨)">
                    <InputNumber style={{ width: '100%' }} min={0} />
                  </Form.Item>
                </Col>
                <Col span={4}>
                  <Form.Item name="bunkerQuantity" label="加油量(吨)">
                    <InputNumber style={{ width: '100%' }} min={0} />
                  </Form.Item>
                </Col>
                <Col span={4}>
                  <Form.Item name="portExpenses" label="港口费用">
                    <InputNumber style={{ width: '100%' }} min={0} prefix="$" />
                  </Form.Item>
                </Col>
              </Row>

              <Form.Item className="mt-4">
                <Button
                  type="primary"
                  htmlType="submit"
                  icon={<SaveOutlined />}
                  loading={loading}
                  size="large"
                >
                  提交记录
                </Button>
              </Form.Item>
            </Form>
          </TabPane>

          <TabPane tab="历史记录" key="history">
            {selectedVoyage ? (
              <Table
                columns={columns}
                dataSource={portCallList}
                rowKey="id"
                pagination={{ pageSize: 10 }}
                scroll={{ x: 1200 }}
              />
            ) : (
              <Card>
                <p className="text-gray-500 text-center py-8">请先选择航次查看历史港口停靠记录</p>
              </Card>
            )}
          </TabPane>
        </Tabs>
      </Card>
    </div>
  );
};

export default PortCallPage;
