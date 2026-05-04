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
  Alert,
} from 'antd';
import { SaveOutlined, WarningOutlined, ClockCircleOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import dayjs from 'dayjs';
import { vesselApi, voyageApi } from '../services/api';
import { Vessel, Voyage, NoonReport } from '../types';

const { TextArea } = Input;

const NoonReportPage: React.FC = () => {
  const [form] = Form.useForm();
  const [vessels, setVessels] = useState<Vessel[]>([]);
  const [voyages, setVoyages] = useState<Voyage[]>([]);
  const [selectedVessel, setSelectedVessel] = useState<number | null>(null);
  const [selectedVoyage, setSelectedVoyage] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [reportList, setReportList] = useState<NoonReport[]>([]);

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

  const fetchReports = async (voyageId: number) => {
    try {
      const result = await voyageApi.getNoonReports(voyageId);
      if (result.success) {
        setReportList(result.data.records || result.data || []);
      }
    } catch (error) {
      console.error('获取中午报列表失败', error);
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
      fetchReports(selectedVoyage);
    }
  }, [selectedVoyage]);

  const handleVesselChange = (value: number) => {
    setSelectedVessel(value);
    form.setFieldValue('vesselId', value);
    form.setFieldValue('voyageId', undefined);
    setSelectedVoyage(null);
    setReportList([]);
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
      const position = values.latitude && values.longitude
        ? {
            latitude: values.latitude,
            longitude: values.longitude,
            latitudeStr: values.latitudeStr,
            longitudeStr: values.longitudeStr,
          }
        : undefined;

      const payload = {
        ...values,
        reportDate: values.reportDate?.format('YYYY-MM-DD'),
        eta: values.eta?.format('YYYY-MM-DD HH:mm'),
        position,
      };

      delete payload.latitude;
      delete payload.longitude;
      delete payload.latitudeStr;
      delete payload.longitudeStr;

      const result = await voyageApi.createNoonReport(values.voyageId, payload);
      if (result.success) {
        message.success('中午报提交成功');
        form.resetFields();
        if (values.voyageId) {
          fetchReports(values.voyageId);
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

  const columns: ColumnsType<NoonReport> = [
    {
      title: '报告日期',
      dataIndex: 'reportDate',
      key: 'reportDate',
    },
    {
      title: '位置',
      key: 'position',
      render: (_, record) => (
        <span>
          {record.position?.latitudeStr || '-'}, {record.position?.longitudeStr || '-'}
        </span>
      ),
    },
    {
      title: '航向',
      dataIndex: 'course',
      key: 'course',
      render: (val) => val ? `${val}°` : '-',
    },
    {
      title: '航速',
      dataIndex: 'speed',
      key: 'speed',
      render: (val) => val ? `${val} 节` : '-',
    },
    {
      title: '实际航程',
      dataIndex: 'distanceMadeGood',
      key: 'distanceMadeGood',
      render: (val) => val ? `${val.toLocaleString()} 海里` : '-',
    },
    {
      title: '剩余航程',
      dataIndex: 'distanceToGo',
      key: 'distanceToGo',
      render: (val) => val ? `${val.toLocaleString()} 海里` : '-',
    },
    {
      title: '燃油消耗',
      dataIndex: 'fuelConsumed',
      key: 'fuelConsumed',
      render: (val) => val ? `${val} 吨` : '-',
    },
    {
      title: '剩余燃油',
      dataIndex: 'fuelRemaining',
      key: 'fuelRemaining',
      render: (val) => val ? `${val} 吨` : '-',
    },
  ];

  return (
    <div className="space-y-6">
      <Alert
        message={
          <Space>
            <ClockCircleOutlined />
            <span>中午报需在每日 12:00 UTC 之前提交</span>
          </Space>
        }
        type="info"
        showIcon
      />

      <Card title="中午报录入">
        <Form
          form={form}
          layout="vertical"
          onFinish={onFinish}
          initialValues={{
            reportDate: dayjs(),
          }}
        >
          <Row gutter={16}>
            <Col span={6}>
              <Form.Item
                name="voyageId"
                label="航次"
                rules={[{ required: true, message: '请选择航次' }]}
              >
                <Select
                  placeholder="请选择船舶"
                  options={vessels.map(v => ({ label: v.name, value: v.id }))}
                  onChange={handleVesselChange}
                  style={{ marginBottom: 8 }}
                />
                <Select
                  placeholder="请选择航次"
                  options={voyages
                    .filter(v => !selectedVessel || v.vesselId === selectedVessel)
                    .map(v => ({ label: v.voyageNo, value: v.id }))}
                  onChange={handleVoyageChange}
                />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item
                name="reportDate"
                label="报告日期"
                rules={[{ required: true, message: '请选择日期' }]}
              >
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item name="eta" label="预计到港时间">
                <DatePicker
                  showTime
                  style={{ width: '100%' }}
                  format="YYYY-MM-DD HH:mm"
                  placeholder="预计到港时间"
                />
              </Form.Item>
            </Col>
          </Row>

          <Card size="small" title="位置与航行" className="mb-4">
            <Row gutter={16}>
              <Col span={4}>
                <Form.Item name="latitudeStr" label="纬度">
                  <Input placeholder="N 31°14.5'" />
                </Form.Item>
              </Col>
              <Col span={4}>
                <Form.Item name="longitudeStr" label="经度">
                  <Input placeholder="E 121°28.8'" />
                </Form.Item>
              </Col>
              <Col span={3}>
                <Form.Item name="latitude" label="纬度(度)">
                  <InputNumber style={{ width: '100%' }} placeholder="31.24" />
                </Form.Item>
              </Col>
              <Col span={3}>
                <Form.Item name="longitude" label="经度(度)">
                  <InputNumber style={{ width: '100%' }} placeholder="121.48" />
                </Form.Item>
              </Col>
              <Col span={3}>
                <Form.Item name="course" label="航向(度)">
                  <InputNumber style={{ width: '100%' }} min={0} max={360} />
                </Form.Item>
              </Col>
              <Col span={3}>
                <Form.Item name="speed" label="航速(节)">
                  <InputNumber style={{ width: '100%' }} min={0} />
                </Form.Item>
              </Col>
              <Col span={4}>
                <Form.Item name="distanceMadeGood" label="实际航程(海里)">
                  <InputNumber style={{ width: '100%' }} min={0} />
                </Form.Item>
              </Col>
              <Col span={4}>
                <Form.Item name="distanceToGo" label="剩余航程(海里)">
                  <InputNumber style={{ width: '100%' }} min={0} />
                </Form.Item>
              </Col>
            </Row>
          </Card>

          <Card size="small" title="燃油与货物" className="mb-4">
            <Row gutter={16}>
              <Col span={6}>
                <Form.Item name="fuelConsumed" label="自上次报告消耗(吨)">
                  <InputNumber style={{ width: '100%' }} min={0} />
                </Form.Item>
              </Col>
              <Col span={6}>
                <Form.Item name="fuelRemaining" label="剩余燃油(吨)">
                  <InputNumber style={{ width: '100%' }} min={0} />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item name="cargoStatus" label="货物状态">
                  <TextArea rows={1} placeholder="货物状态描述" />
                </Form.Item>
              </Col>
            </Row>
          </Card>

          <Card size="small" title="天气与备注">
            <Row gutter={16}>
              <Col span={12}>
                <Form.Item name="weatherSummary" label="天气摘要">
                  <TextArea rows={2} placeholder="今日天气情况摘要" />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item name="remarks" label="备注">
                  <TextArea rows={2} placeholder="其他备注信息" />
                </Form.Item>
              </Col>
            </Row>
          </Card>

          <Form.Item className="mt-4">
            <Button
              type="primary"
              htmlType="submit"
              icon={<SaveOutlined />}
              loading={loading}
              size="large"
            >
              提交中午报
            </Button>
          </Form.Item>
        </Form>
      </Card>

      <Card title="历史中午报">
        {selectedVoyage ? (
          <Table
            columns={columns}
            dataSource={reportList}
            rowKey="id"
            pagination={{ pageSize: 10 }}
          />
        ) : (
          <Alert
            message="请先选择航次查看历史中午报"
            type="info"
            showIcon
          />
        )}
      </Card>
    </div>
  );
};

export default NoonReportPage;
