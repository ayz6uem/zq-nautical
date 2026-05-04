import React, { useState, useEffect } from 'react';
import {
  Card,
  Form,
  Select,
  DatePicker,
  TimePicker,
  Input,
  InputNumber,
  Button,
  Row,
  Col,
  message,
  Tabs,
  List,
  Tag,
  Timeline,
  Divider,
  Space,
  Modal,
} from 'antd';
import { PlusOutlined, SaveOutlined, ClockCircleOutlined, WarningOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import type { Dayjs } from 'dayjs';
import { vesselApi, voyageApi } from '../services/api';
import { Vessel, Voyage, LogEntry, LogTemplate } from '../types';

const { TextArea } = Input;
const { TabPane } = Tabs;

const LogEntryPage: React.FC = () => {
  const [form] = Form.useForm();
  const [vessels, setVessels] = useState<Vessel[]>([]);
  const [voyages, setVoyages] = useState<Voyage[]>([]);
  const [selectedVessel, setSelectedVessel] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [logList, setLogList] = useState<LogEntry[]>([]);
  const [activeTab, setActiveTab] = useState('form');
  const [templatesVisible, setTemplatesVisible] = useState(false);

  const logTemplates: LogTemplate[] = [
    {
      name: '常规航行值班',
      data: {
        entryType: 'NAVIGATION',
        visibility: 'GOOD',
        seaState: 2,
      },
    },
    {
      name: '锚泊状态',
      data: {
        entryType: 'PORT',
        speed: 0,
        course: 0,
        visibility: 'GOOD',
      },
    },
    {
      name: '大风天气',
      data: {
        entryType: 'WEATHER',
        windForce: 8,
        seaState: 6,
        visibility: 'MODERATE',
      },
    },
    {
      name: '安全检查',
      data: {
        entryType: 'SAFETY',
        visibility: 'GOOD',
      },
    },
  ];

  const watchHours = [
    { label: '00:00 - 04:00', value: '00:00' },
    { label: '04:00 - 08:00', value: '04:00' },
    { label: '08:00 - 12:00', value: '08:00' },
    { label: '12:00 - 16:00', value: '12:00' },
    { label: '16:00 - 20:00', value: '16:00' },
    { label: '20:00 - 24:00', value: '20:00' },
  ];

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

  const fetchLogEntries = async (voyageId: number) => {
    try {
      const result = await voyageApi.getLogEntries(voyageId);
      if (result.success) {
        setLogList(result.data.records || result.data || []);
      }
    } catch (error) {
      console.error('获取日志列表失败', error);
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

  const handleVesselChange = (value: number) => {
    setSelectedVessel(value);
    form.setFieldValue('vesselId', value);
    form.setFieldValue('voyageId', undefined);
    setLogList([]);
  };

  const handleVoyageChange = (value: number) => {
    if (value) {
      fetchLogEntries(value);
    } else {
      setLogList([]);
    }
  };

  const handleTemplateSelect = (template: LogTemplate) => {
    form.setFieldsValue(template.data);
    setTemplatesVisible(false);
    message.success(`已应用模板: ${template.name}`);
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
        entryDate: values.entryDateTime?.format('YYYY-MM-DD'),
        entryTime: values.entryDateTime?.format('HH:mm:ss'),
        position,
      };

      delete payload.entryDateTime;
      delete payload.latitude;
      delete payload.longitude;
      delete payload.latitudeStr;
      delete payload.longitudeStr;

      const result = await voyageApi.createLogEntry(values.voyageId, payload);
      if (result.success) {
        message.success('日志提交成功');
        form.resetFields();
        if (values.voyageId) {
          fetchLogEntries(values.voyageId);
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

  const getEntryTypeColor = (type: string) => {
    const typeMap: Record<string, string> = {
      NAVIGATION: 'blue',
      WEATHER: 'cyan',
      CARGO: 'green',
      SAFETY: 'red',
      MAINTENANCE: 'orange',
      PORT: 'purple',
      OTHER: 'default',
    };
    return typeMap[type] || 'default';
  };

  const getEntryTypeName = (type: string) => {
    const typeMap: Record<string, string> = {
      NAVIGATION: '航行',
      WEATHER: '气象',
      CARGO: '货物',
      SAFETY: '安全',
      MAINTENANCE: '维护',
      PORT: '港口',
      OTHER: '其他',
    };
    return typeMap[type] || type;
  };

  return (
    <div className="space-y-6">
      <Card>
        <Tabs activeKey={activeTab} onChange={setActiveTab}>
          <TabPane tab="日志录入" key="form">
            <Form
              form={form}
              layout="vertical"
              onFinish={onFinish}
              initialValues={{
                entryDateTime: dayjs(),
              }}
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
                <Col span={6}>
                  <Form.Item
                    name="entryDateTime"
                    label="日期时间 (UTC)"
                    rules={[{ required: true, message: '请选择日期时间' }]}
                  >
                    <DatePicker
                      showTime
                      style={{ width: '100%' }}
                      format="YYYY-MM-DD HH:mm"
                    />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item
                    name="entryType"
                    label="日志类型"
                    rules={[{ required: true, message: '请选择日志类型' }]}
                  >
                    <Select
                      placeholder="请选择日志类型"
                      options={[
                        { label: '航行', value: 'NAVIGATION' },
                        { label: '气象', value: 'WEATHER' },
                        { label: '货物', value: 'CARGO' },
                        { label: '安全', value: 'SAFETY' },
                        { label: '维护', value: 'MAINTENANCE' },
                        { label: '港口', value: 'PORT' },
                        { label: '其他', value: 'OTHER' },
                      ]}
                    />
                  </Form.Item>
                </Col>
              </Row>

              <Divider orientation="left">
                <Space>
                  <span>位置信息</span>
                  <Tag color="blue">格式: N 31°14.5' / E 121°28.8'</Tag>
                </Space>
              </Divider>

              <Row gutter={16}>
                <Col span={6}>
                  <Form.Item
                    name="latitudeStr"
                    label="纬度"
                  >
                    <Input placeholder="例如: N 31°14.5'" />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item
                    name="longitudeStr"
                    label="经度"
                  >
                    <Input placeholder="例如: E 121°28.8'" />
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
                    <InputNumber style={{ width: '100%' }} min={0} max={360} placeholder="0-360" />
                  </Form.Item>
                </Col>
                <Col span={3}>
                  <Form.Item name="speed" label="航速(节)">
                    <InputNumber style={{ width: '100%' }} min={0} placeholder="0.0" />
                  </Form.Item>
                </Col>
              </Row>

              <Divider orientation="left">气象数据</Divider>

              <Row gutter={16}>
                <Col span={4}>
                  <Form.Item name="windDirection" label="风向">
                    <Input placeholder="例如: NE" />
                  </Form.Item>
                </Col>
                <Col span={4}>
                  <Form.Item name="windForce" label="风力等级">
                    <Select placeholder="蒲福氏等级" options={[
                      ...Array.from({ length: 13 }, (_, i) => ({ label: `${i} 级`, value: i })),
                    ]} />
                  </Form.Item>
                </Col>
                <Col span={4}>
                  <Form.Item name="seaState" label="海况等级">
                    <Select placeholder="0-9级" options={[
                      ...Array.from({ length: 10 }, (_, i) => ({ label: `${i} 级`, value: i })),
                    ]} />
                  </Form.Item>
                </Col>
                <Col span={4}>
                  <Form.Item name="visibility" label="能见度">
                    <Select placeholder="请选择" options={[
                      { label: '极好', value: 'EXCELLENT' },
                      { label: '良好', value: 'GOOD' },
                      { label: '一般', value: 'MODERATE' },
                      { label: '较差', value: 'POOR' },
                      { label: '极差', value: 'VERY_POOR' },
                    ]} />
                  </Form.Item>
                </Col>
                <Col span={4}>
                  <Form.Item name="barometricPressure" label="气压(hPa)">
                    <InputNumber style={{ width: '100%' }} placeholder="1013" />
                  </Form.Item>
                </Col>
                <Col span={4}>
                  <Form.Item name="temperature" label="气温(°C)">
                    <InputNumber style={{ width: '100%' }} placeholder="25" />
                  </Form.Item>
                </Col>
              </Row>

              <Row gutter={16}>
                <Col span={4}>
                  <Form.Item name="seaWaterTemperature" label="海水温度(°C)">
                    <InputNumber style={{ width: '100%' }} placeholder="20" />
                  </Form.Item>
                </Col>
                <Col span={20}>
                  <Form.Item name="weatherDescription" label="天气描述">
                    <TextArea rows={1} placeholder="例如: 晴转多云" />
                  </Form.Item>
                </Col>
              </Row>

              <Divider orientation="left">主机与燃油</Divider>

              <Row gutter={16}>
                <Col span={6}>
                  <Form.Item name="engineRpm" label="主机转速(RPM)">
                    <InputNumber style={{ width: '100%' }} placeholder="例如: 90" />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item name="fuelConsumption" label="燃油消耗(吨/天)">
                    <InputNumber style={{ width: '100%' }} placeholder="例如: 25.5" />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item name="cargoStatus" label="货物状态">
                    <TextArea rows={1} placeholder="货物状态描述" />
                  </Form.Item>
                </Col>
              </Row>

              <Divider orientation="left">安全与备注</Divider>

              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item name="safetyNotes" label="安全备注">
                    <TextArea rows={2} placeholder="安全相关备注" />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item name="abnormalEvents" label="异常事件">
                    <TextArea rows={2} placeholder="记录异常事件" />
                  </Form.Item>
                </Col>
              </Row>

              <Row gutter={16}>
                <Col span={6}>
                  <Form.Item name="recordedBy" label="记录人">
                    <Input placeholder="值班人员姓名" />
                  </Form.Item>
                </Col>
              </Row>

              <Form.Item>
                <Space>
                  <Button
                    type="primary"
                    htmlType="submit"
                    icon={<SaveOutlined />}
                    loading={loading}
                    size="large"
                  >
                    提交日志
                  </Button>
                  <Button
                    icon={<PlusOutlined />}
                    onClick={() => setTemplatesVisible(true)}
                  >
                    使用模板
                  </Button>
                  <Button onClick={() => form.resetFields()}>重置</Button>
                </Space>
              </Form.Item>
            </Form>
          </TabPane>

          <TabPane tab="值班时间轴" key="timeline">
            <Card>
              <div className="mb-4">
                <Select
                  style={{ width: 200 }}
                  placeholder="选择值班班次"
                  options={watchHours.map(w => ({ label: w.label, value: w.value }))}
                />
              </div>
              <Timeline
                mode="left"
                items={watchHours.map((wh, index) => ({
                  label: wh.label,
                  children: (
                    <div className="p-3 bg-gray-50 rounded">
                      <p className="font-medium">值班日志记录</p>
                      <p className="text-gray-500 text-sm">
                        {index < watchHours.length - 1 
                          ? `下一班次: ${watchHours[index + 1].label}`
                          : '下一班次: 00:00 - 04:00'}
                      </p>
                      <Tag icon={<ClockCircleOutlined />} color="blue">
                        每4小时需记录一次
                      </Tag>
                    </div>
                  ),
                }))}
              />
            </Card>
          </TabPane>

          <TabPane tab="历史日志" key="history">
            <Card>
              <List
                dataSource={logList}
                locale={{ emptyText: '暂无日志记录' }}
                renderItem={(item) => (
                  <List.Item>
                    <List.Item.Meta
                      avatar={<Tag color={getEntryTypeColor(item.entryType)}>{getEntryTypeName(item.entryType)}</Tag>}
                      title={
                        <Space>
                          <span>{item.entryDate} {item.entryTime}</span>
                          {item.windForce !== undefined && item.windForce >= 8 && (
                            <Tag color="red" icon={<WarningOutlined />}>
                              恶劣天气 ({item.windForce}级)
                            </Tag>
                          )}
                        </Space>
                      }
                      description={
                        <div className="text-sm text-gray-500">
                          <p>
                            位置: {item.position?.latitudeStr || '-'}, {item.position?.longitudeStr || '-'}
                          </p>
                          {item.speed !== undefined && <p>航速: {item.speed} 节</p>}
                          {item.weatherDescription && <p>天气: {item.weatherDescription}</p>}
                          {item.recordedBy && <p>记录人: {item.recordedBy}</p>}
                        </div>
                      }
                    />
                  </List.Item>
                )}
              />
            </Card>
          </TabPane>
        </Tabs>
      </Card>

      <Modal
        title="快速录入模板"
        open={templatesVisible}
        onCancel={() => setTemplatesVisible(false)}
        footer={null}
      >
        <List
          dataSource={logTemplates}
          renderItem={(template) => (
            <List.Item
              className="cursor-pointer hover:bg-gray-50 rounded px-2"
              onClick={() => handleTemplateSelect(template)}
            >
              <List.Item.Meta
                avatar={<PlusOutlined className="text-blue-500" />}
                title={template.name}
                description={JSON.stringify(template.data)}
              />
            </List.Item>
          )}
        />
      </Modal>
    </div>
  );
};

export default LogEntryPage;
