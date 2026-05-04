import React, { useState, useEffect } from 'react';
import { MapContainer, TileLayer, Marker, Popup, Polyline } from 'react-leaflet';
import L from 'leaflet';
import { Card, Table, Select, Tag, Statistic, Row, Col, message, DatePicker, Space, Button, Tabs } from 'antd';
import { ShipOutlined, EnvironmentOutlined, CompassOutlined, ClockCircleOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import dayjs from 'dayjs';
import { vesselApi, voyageApi } from '../services/api';
import { Vessel, Voyage, Position } from '../types';

const { RangePicker } = DatePicker;
const { TabPane } = Tabs;

const shipIcon = new L.Icon({
  iconUrl: 'https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-2x-blue.png',
  shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/0.7.7/images/marker-shadow.png',
  iconSize: [25, 41],
  iconAnchor: [12, 41],
  popupAnchor: [1, -34],
  shadowSize: [41, 41],
});

const Navigation: React.FC = () => {
  const [vessels, setVessels] = useState<Vessel[]>([]);
  const [voyages, setVoyages] = useState<Voyage[]>([]);
  const [selectedVessel, setSelectedVessel] = useState<number | null>(null);
  const [trackData, setTrackData] = useState<any>(null);
  const [loading, setLoading] = useState(false);
  const [activeTab, setActiveTab] = useState('map');

  const fetchVessels = async () => {
    setLoading(true);
    try {
      const result = await vesselApi.getList();
      if (result.success) {
        setVessels(result.data.records || result.data || []);
      }
    } catch (error) {
      message.error('获取船舶列表失败');
    } finally {
      setLoading(false);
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

  const fetchTrack = async (vesselId: number) => {
    try {
      const result = await vesselApi.getTrack(vesselId);
      if (result.success) {
        setTrackData(result.data);
      }
    } catch (error) {
      console.error('获取航迹失败', error);
    }
  };

  useEffect(() => {
    fetchVessels();
    fetchVoyages();
  }, []);

  useEffect(() => {
    if (selectedVessel) {
      fetchTrack(selectedVessel);
    }
  }, [selectedVessel]);

  const getStatusColor = (status: string) => {
    const statusMap: Record<string, string> = {
      ACTIVE: 'green',
      IN_SERVICE: 'blue',
      DRY_DOCK: 'orange',
      DECOMMISSIONED: 'red',
      IN_PROGRESS: 'blue',
      COMPLETED: 'green',
      PLANNED: 'orange',
      CANCELLED: 'red',
    };
    return statusMap[status] || 'default';
  };

  const vesselColumns: ColumnsType<Vessel> = [
    {
      title: '船舶名称',
      dataIndex: 'name',
      key: 'name',
      render: (text) => <span className="font-medium">{text}</span>,
    },
    {
      title: 'IMO编号',
      dataIndex: 'imoNumber',
      key: 'imoNumber',
    },
    {
      title: 'MMSI',
      dataIndex: 'mmsi',
      key: 'mmsi',
    },
    {
      title: '船舶类型',
      dataIndex: 'vesselType',
      key: 'vesselType',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => (
        <Tag color={getStatusColor(status)}>
          {status === 'ACTIVE' ? '运营中' : 
           status === 'IN_SERVICE' ? '服务中' : 
           status === 'DRY_DOCK' ? '干坞' : 
           status === 'DECOMMISSIONED' ? '退役' : status}
        </Tag>
      ),
    },
    {
      title: '总吨位',
      dataIndex: 'grossTonnage',
      key: 'grossTonnage',
      render: (val) => val ? `${val.toLocaleString()} 吨` : '-',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button
            type="link"
            size="small"
            onClick={() => {
              setSelectedVessel(record.id);
              setActiveTab('map');
            }}
          >
            查看位置
          </Button>
        </Space>
      ),
    },
  ];

  const mockVesselPositions = vessels.map((vessel, index) => ({
    ...vessel,
    position: {
      latitude: 30.0 + Math.random() * 10,
      longitude: 120.0 + Math.random() * 10,
    } as Position,
    speed: Math.round(Math.random() * 20 * 10) / 10,
    course: Math.round(Math.random() * 360),
    currentVoyage: voyages.find(v => v.vesselId === vessel.id && v.status === 'IN_PROGRESS'),
  }));

  const mapCenter: [number, number] = [31.23, 121.47];

  return (
    <div className="space-y-6">
      <Row gutter={16}>
        <Col span={6}>
          <Card>
            <Statistic
              title="船舶总数"
              value={vessels.length}
              prefix={<ShipOutlined />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="运营中船舶"
              value={vessels.filter(v => v.status === 'ACTIVE' || v.status === 'IN_SERVICE').length}
              prefix={<EnvironmentOutlined />}
              valueStyle={{ color: '#52c41a' }}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="进行中航次"
              value={voyages.filter(v => v.status === 'IN_PROGRESS').length}
              prefix={<CompassOutlined />}
              valueStyle={{ color: '#13c2c2' }}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="干坞船舶"
              value={vessels.filter(v => v.status === 'DRY_DOCK').length}
              prefix={<ClockCircleOutlined />}
              valueStyle={{ color: '#faad14' }}
            />
          </Card>
        </Col>
      </Row>

      <Row gutter={16}>
        <Col span={6}>
          <Card
            title="选择船舶"
            size="small"
            className="mb-4"
          >
            <Select
              style={{ width: '100%' }}
              placeholder="请选择船舶"
              value={selectedVessel}
              onChange={(value) => setSelectedVessel(value)}
              options={vessels.map(v => ({ label: v.name, value: v.id }))}
              allowClear
            />
          </Card>
        </Col>
        <Col span={18}>
          <Tabs activeKey={activeTab} onChange={setActiveTab}>
            <TabPane tab="海图模式" key="map">
              <Card size="small">
                <div style={{ height: '500px' }}>
                  <MapContainer
                    center={mapCenter}
                    zoom={6}
                    style={{ height: '100%', width: '100%' }}
                  >
                    <TileLayer
                      attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
                      url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                    />
                    {mockVesselPositions.map((vessel) => (
                      <Marker
                        key={vessel.id}
                        position={[vessel.position.latitude, vessel.position.longitude]}
                        icon={shipIcon}
                      >
                        <Popup>
                          <div>
                            <h4 className="font-bold">{vessel.name}</h4>
                            <p>IMO: {vessel.imoNumber || '-'}</p>
                            <p>船速: {vessel.speed} 节</p>
                            <p>航向: {vessel.course}°</p>
                            {vessel.currentVoyage && (
                              <p>目的港: {vessel.currentVoyage.arrivalPort}</p>
                            )}
                          </div>
                        </Popup>
                      </Marker>
                    ))}
                    {trackData?.coordinates && trackData.coordinates.length > 1 && (
                      <Polyline
                        positions={trackData.coordinates.map((coord: [number, number]) => [
                          coord[1],
                          coord[0],
                        ])}
                        color="blue"
                        weight={3}
                        opacity={0.7}
                      />
                    )}
                  </MapContainer>
                </div>
              </Card>
            </TabPane>
            <TabPane tab="船队概览" key="list">
              <Card size="small">
                <Table
                  columns={vesselColumns}
                  dataSource={vessels}
                  rowKey="id"
                  loading={loading}
                  pagination={{ pageSize: 10 }}
                />
              </Card>
            </TabPane>
          </Tabs>
        </Col>
      </Row>
    </div>
  );
};

export default Navigation;
