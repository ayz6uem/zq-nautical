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
  Modal,
  Badge,
  Alert,
} from 'antd';
import { SaveOutlined, PlusOutlined, EditOutlined, DeleteOutlined, WarningOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import dayjs from 'dayjs';
import { vesselApi, crewMemberApi } from '../services/api';
import { Vessel, CrewMember } from '../types';

const { TabPane } = Tabs;
const { TextArea } = Input;
const { confirm } = Modal;

const CrewManagementPage: React.FC = () => {
  const [vessels, setVessels] = useState<Vessel[]>([]);
  const [crewMembers, setCrewMembers] = useState<CrewMember[]>([]);
  const [expiringCertificates, setExpiringCertificates] = useState<CrewMember[]>([]);
  const [selectedVessel, setSelectedVessel] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [activeTab, setActiveTab] = useState('onboard');
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingCrew, setEditingCrew] = useState<CrewMember | null>(null);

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

  const fetchCrewMembers = async (vesselId?: number) => {
    if (!vesselId) return;
    try {
      const result = await crewMemberApi.getByVessel(vesselId);
      if (result.success) {
        setCrewMembers(result.data.records || result.data || []);
      }
    } catch (error) {
      console.error('获取船员列表失败', error);
    }
  };

  const fetchExpiringCertificates = async () => {
    try {
      const result = await crewMemberApi.getExpiringCertificates(90);
      if (result.success) {
        setExpiringCertificates(result.data || []);
      }
    } catch (error) {
      console.error('获取即将到期证书失败', error);
    }
  };

  useEffect(() => {
    fetchVessels();
    fetchExpiringCertificates();
  }, []);

  useEffect(() => {
    if (selectedVessel) {
      fetchCrewMembers(selectedVessel);
    }
  }, [selectedVessel]);

  const handleAdd = () => {
    if (!selectedVessel) {
      message.warning('请先选择船舶');
      return;
    }
    setEditingCrew(null);
    setIsModalOpen(true);
  };

  const handleEdit = (record: CrewMember) => {
    setEditingCrew(record);
    setIsModalOpen(true);
  };

  const handleDelete = (record: CrewMember) => {
    if (!selectedVessel) return;
    confirm({
      title: '确认删除',
      content: `确定要删除船员 ${record.name} 吗？`,
      okText: '删除',
      okType: 'danger',
      cancelText: '取消',
      onOk: async () => {
        try {
          await crewMemberApi.delete(selectedVessel, record.id);
          message.success('删除成功');
          fetchCrewMembers(selectedVessel);
          fetchExpiringCertificates();
        } catch (error) {
          message.error('删除失败');
        }
      },
    });
  };

  const onFinish = async (values: any) => {
    if (!selectedVessel) return;
    setLoading(true);
    try {
      const payload = {
        ...values,
        vesselId: selectedVessel,
        certificateExpiry: values.certificateExpiry?.format('YYYY-MM-DD'),
        joinedDate: values.joinedDate?.format('YYYY-MM-DD'),
      };

      let result;
      if (editingCrew) {
        result = await crewMemberApi.update(selectedVessel, editingCrew.id, payload);
      } else {
        result = await crewMemberApi.create(selectedVessel, payload);
      }

      if (result.success) {
        message.success(editingCrew ? '更新成功' : '添加成功');
        setIsModalOpen(false);
        fetchCrewMembers(selectedVessel);
        fetchExpiringCertificates();
      } else {
        message.error(result.message || '操作失败');
      }
    } catch (error: any) {
      message.error(error.response?.data?.message || '操作失败');
    } finally {
      setLoading(false);
    }
  };

  const getRankName = (rank: string) => {
    const rankMap: Record<string, string> = {
      CAPTAIN: '船长',
      CHIEF_OFFICER: '大副',
      SECOND_OFFICER: '二副',
      THIRD_OFFICER: '三副',
      CHIEF_ENGINEER: '轮机长',
      SECOND_ENGINEER: '大管轮',
      BOSUN: '水手长',
      ABLE_SEAMAN: '一级水手',
      ORDINARY_SEAMAN: '二级水手',
      COOK: '厨师',
      CADET: '实习生',
    };
    return rankMap[rank] || rank;
  };

  const getStatusColor = (status: string) => {
    const statusMap: Record<string, string> = {
      ON_BOARD: 'green',
      ON_LEAVE: 'orange',
      TRANSFERRED: 'blue',
    };
    return statusMap[status] || 'default';
  };

  const getStatusName = (status: string) => {
    const statusMap: Record<string, string> = {
      ON_BOARD: '在船',
      ON_LEAVE: '休假',
      TRANSFERRED: '已调遣',
    };
    return statusMap[status] || status;
  };

  const columns: ColumnsType<CrewMember> = [
    {
      title: '姓名',
      dataIndex: 'name',
      key: 'name',
      render: (text, record) => (
        <Space>
          <span>{text}</span>
          {record.isCertificateExpiring && (
            <Badge count="!" style={{ backgroundColor: '#faad14' }} />
          )}
        </Space>
      ),
    },
    {
      title: '职位',
      dataIndex: 'rank',
      key: 'rank',
      render: (rank) => <Tag color="blue">{getRankName(rank)}</Tag>,
    },
    {
      title: '适任证书编号',
      dataIndex: 'certificateNo',
      key: 'certificateNo',
      render: (val) => val || '-',
    },
    {
      title: '证书到期日',
      dataIndex: 'certificateExpiry',
      key: 'certificateExpiry',
      render: (val, record) => (
        <Space>
          <span>{val || '-'}</span>
          {record.isCertificateExpiring && (
            <Tag color="orange" icon={<WarningOutlined />}>
              即将到期
            </Tag>
          )}
        </Space>
      ),
    },
    {
      title: '国籍',
      dataIndex: 'nationality',
      key: 'nationality',
      render: (val) => val || '-',
    },
    {
      title: '护照号',
      dataIndex: 'passportNo',
      key: 'passportNo',
      render: (val) => val || '-',
    },
    {
      title: '上船日期',
      dataIndex: 'joinedDate',
      key: 'joinedDate',
      render: (val) => val || '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => (
        <Tag color={getStatusColor(status)}>{getStatusName(status)}</Tag>
      ),
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button
            type="link"
            size="small"
            icon={<DeleteOutlined />}
            danger
            onClick={() => handleDelete(record)}
          >
            删除
          </Button>
        </Space>
      ),
    },
  ];

  const onboardCrew = crewMembers.filter((c) => c.status === 'ON_BOARD');
  const leaveCrew = crewMembers.filter((c) => c.status === 'ON_LEAVE');

  return (
    <div className="space-y-6">
      {expiringCertificates.length > 0 && (
        <Alert
          message={
            <Space>
              <WarningOutlined />
              <span>有 {expiringCertificates.length} 名船员的证书将在90天内到期</span>
            </Space>
          }
          type="warning"
          showIcon
          action={
            <Button size="small" type="link" onClick={() => setActiveTab('expiring')}>
              查看详情
            </Button>
          }
        />
      )}

      <Card>
        <Row gutter={16}>
          <Col span={8}>
            <Select
              style={{ width: '100%' }}
              placeholder="请选择船舶"
              value={selectedVessel}
              onChange={(value) => setSelectedVessel(value)}
              options={vessels.map((v) => ({ label: v.name, value: v.id }))}
              allowClear
            />
          </Col>
          <Col span={8}>
            <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
              添加船员
            </Button>
          </Col>
        </Row>
      </Card>

      <Card>
        <Tabs activeKey={activeTab} onChange={setActiveTab}>
          <TabPane tab={`在船船员 (${onboardCrew.length})`} key="onboard">
            <Table
              columns={columns}
              dataSource={onboardCrew}
              rowKey="id"
              pagination={{ pageSize: 10 }}
              scroll={{ x: 1200 }}
            />
          </TabPane>

          <TabPane tab={`休假船员 (${leaveCrew.length})`} key="leave">
            <Table
              columns={columns}
              dataSource={leaveCrew}
              rowKey="id"
              pagination={{ pageSize: 10 }}
              scroll={{ x: 1200 }}
            />
          </TabPane>

          <TabPane tab={`证书即将到期 (${expiringCertificates.length})`} key="expiring">
            <Table
              columns={columns}
              dataSource={expiringCertificates}
              rowKey="id"
              pagination={{ pageSize: 10 }}
              scroll={{ x: 1200 }}
            />
          </TabPane>
        </Tabs>
      </Card>

      <Modal
        title={editingCrew ? '编辑船员信息' : '添加船员'}
        open={isModalOpen}
        onCancel={() => setIsModalOpen(false)}
        footer={null}
        width={700}
      >
        <Form
          layout="vertical"
          onFinish={onFinish}
          initialValues={
            editingCrew
              ? {
                  ...editingCrew,
                  certificateExpiry: editingCrew.certificateExpiry
                    ? dayjs(editingCrew.certificateExpiry)
                    : undefined,
                  joinedDate: editingCrew.joinedDate
                    ? dayjs(editingCrew.joinedDate)
                    : undefined,
                }
              : {
                  status: 'ON_BOARD',
                }
          }
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="name"
                label="姓名"
                rules={[{ required: true, message: '请输入姓名' }]}
              >
                <Input placeholder="请输入姓名" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="rank"
                label="职位"
                rules={[{ required: true, message: '请选择职位' }]}
              >
                <Select
                  placeholder="请选择职位"
                  options={[
                    { label: '船长', value: 'CAPTAIN' },
                    { label: '大副', value: 'CHIEF_OFFICER' },
                    { label: '二副', value: 'SECOND_OFFICER' },
                    { label: '三副', value: 'THIRD_OFFICER' },
                    { label: '轮机长', value: 'CHIEF_ENGINEER' },
                    { label: '大管轮', value: 'SECOND_ENGINEER' },
                    { label: '水手长', value: 'BOSUN' },
                    { label: '一级水手', value: 'ABLE_SEAMAN' },
                    { label: '二级水手', value: 'ORDINARY_SEAMAN' },
                    { label: '厨师', value: 'COOK' },
                    { label: '实习生', value: 'CADET' },
                  ]}
                />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="certificateNo" label="适任证书编号">
                <Input placeholder="请输入证书编号" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="certificateExpiry" label="证书到期日">
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={8}>
              <Form.Item name="nationality" label="国籍">
                <Input placeholder="请输入国籍" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="passportNo" label="护照号">
                <Input placeholder="请输入护照号" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="joinedDate" label="上船日期">
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="status" label="状态">
                <Select
                  options={[
                    { label: '在船', value: 'ON_BOARD' },
                    { label: '休假', value: 'ON_LEAVE' },
                    { label: '已调遣', value: 'TRANSFERRED' },
                  ]}
                />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit" icon={<SaveOutlined />} loading={loading}>
                {editingCrew ? '保存' : '添加'}
              </Button>
              <Button onClick={() => setIsModalOpen(false)}>取消</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default CrewManagementPage;
