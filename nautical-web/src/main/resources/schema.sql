CREATE DATABASE IF NOT EXISTS nautical DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE nautical;

CREATE TABLE IF NOT EXISTS vessel (
    id BIGINT PRIMARY KEY COMMENT '船舶ID',
    name VARCHAR(100) NOT NULL COMMENT '船舶名称',
    imo_number VARCHAR(20) COMMENT 'IMO编号',
    mmsi VARCHAR(15) COMMENT 'MMSI号',
    vessel_type VARCHAR(50) COMMENT '船舶类型',
    flag VARCHAR(50) COMMENT '船旗国',
    gross_tonnage DECIMAL(12,2) COMMENT '总吨位',
    net_tonnage DECIMAL(12,2) COMMENT '净吨位',
    length_overall DECIMAL(10,2) COMMENT '总长(米)',
    beam DECIMAL(10,2) COMMENT '型宽(米)',
    draft DECIMAL(10,2) COMMENT '吃水(米)',
    year_built INT COMMENT '建造年份',
    classification_society VARCHAR(100) COMMENT '船级社',
    status VARCHAR(50) DEFAULT 'ACTIVE' COMMENT '状态',
    INDEX idx_vessel_name (name),
    INDEX idx_vessel_imo (imo_number),
    INDEX idx_vessel_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='船舶表';

CREATE TABLE IF NOT EXISTS crew_member (
    id BIGINT PRIMARY KEY COMMENT '船员ID',
    vessel_id BIGINT COMMENT '船舶ID',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    rank VARCHAR(50) COMMENT '职位',
    certificate_no VARCHAR(50) COMMENT '适任证书编号',
    certificate_expiry DATE COMMENT '证书到期日',
    nationality VARCHAR(50) COMMENT '国籍',
    passport_no VARCHAR(50) COMMENT '护照号',
    joined_date DATE COMMENT '上船日期',
    status VARCHAR(50) DEFAULT 'ON_BOARD' COMMENT '状态',
    INDEX idx_crew_vessel (vessel_id),
    INDEX idx_crew_status (status),
    INDEX idx_certificate_expiry (certificate_expiry)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='船员表';

CREATE TABLE IF NOT EXISTS voyage (
    id BIGINT PRIMARY KEY COMMENT '航次ID',
    vessel_id BIGINT NOT NULL COMMENT '船舶ID',
    voyage_no VARCHAR(50) NOT NULL COMMENT '航次号',
    departure_port VARCHAR(100) COMMENT '出发港',
    arrival_port VARCHAR(100) COMMENT '目的港',
    departure_time DATETIME COMMENT '出发时间',
    estimated_arrival DATETIME COMMENT '预计到达时间',
    actual_arrival DATETIME COMMENT '实际到达时间',
    distance DECIMAL(12,2) COMMENT '计划航程(海里)',
    cargo_type VARCHAR(100) COMMENT '货物类型',
    cargo_weight DECIMAL(12,2) COMMENT '载货量(吨)',
    status VARCHAR(50) DEFAULT 'PLANNED' COMMENT '状态',
    captain_id BIGINT COMMENT '船长ID',
    INDEX idx_voyage_vessel (vessel_id),
    INDEX idx_voyage_no (voyage_no),
    INDEX idx_voyage_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='航次表';

CREATE TABLE IF NOT EXISTS log_entry (
    id BIGINT PRIMARY KEY COMMENT '日志ID',
    voyage_id BIGINT COMMENT '航次ID',
    vessel_id BIGINT NOT NULL COMMENT '船舶ID',
    entry_date DATE COMMENT '记录日期',
    entry_time TIME COMMENT '记录时间',
    entry_type VARCHAR(50) COMMENT '日志类型',
    position JSON COMMENT '位置信息(经纬度)',
    course DECIMAL(10,4) COMMENT '航向(度)',
    speed DECIMAL(10,4) COMMENT '航速(节)',
    heading DECIMAL(10,4) COMMENT '船首向',
    wind_direction VARCHAR(10) COMMENT '风向',
    wind_force INT COMMENT '风力等级',
    sea_state INT COMMENT '海况等级',
    visibility VARCHAR(50) COMMENT '能见度',
    barometric_pressure DECIMAL(8,2) COMMENT '气压(hPa)',
    temperature DECIMAL(5,2) COMMENT '气温',
    sea_water_temperature DECIMAL(5,2) COMMENT '海水温度',
    weather_description VARCHAR(500) COMMENT '天气描述',
    engine_rpm INT COMMENT '主机转速',
    fuel_consumption DECIMAL(10,4) COMMENT '燃油消耗(吨/天)',
    cargo_status VARCHAR(500) COMMENT '货物状态',
    safety_notes VARCHAR(1000) COMMENT '安全备注',
    abnormal_events JSON COMMENT '异常事件记录',
    recorded_by VARCHAR(100) COMMENT '记录人',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_log_voyage (voyage_id),
    INDEX idx_log_vessel (vessel_id),
    INDEX idx_log_date (entry_date, entry_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='航海日志表';

CREATE TABLE IF NOT EXISTS port_call (
    id BIGINT PRIMARY KEY COMMENT '港口停靠ID',
    voyage_id BIGINT COMMENT '航次ID',
    port_name VARCHAR(100) NOT NULL COMMENT '港口名称',
    port_code VARCHAR(10) COMMENT 'UN/LOCODE港口代码',
    call_type VARCHAR(50) COMMENT '停靠类型',
    arrival_time DATETIME COMMENT '到达时间',
    departure_time DATETIME COMMENT '离港时间',
    cargo_loaded DECIMAL(12,2) COMMENT '装货量',
    cargo_discharged DECIMAL(12,2) COMMENT '卸货量',
    bunker_quantity DECIMAL(10,2) COMMENT '加油量',
    port_expenses DECIMAL(12,2) COMMENT '港口费用',
    agent_name VARCHAR(100) COMMENT '代理名称',
    status VARCHAR(50) DEFAULT 'ARRIVED' COMMENT '状态',
    INDEX idx_port_voyage (voyage_id),
    INDEX idx_port_name (port_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='港口停靠表';

CREATE TABLE IF NOT EXISTS safety_event (
    id BIGINT PRIMARY KEY COMMENT '安全事件ID',
    vessel_id BIGINT COMMENT '船舶ID',
    voyage_id BIGINT COMMENT '航次ID',
    event_type VARCHAR(50) COMMENT '事件类型',
    description VARCHAR(2000) COMMENT '事件描述',
    severity VARCHAR(50) COMMENT '严重程度',
    location JSON COMMENT '发生位置',
    actions VARCHAR(2000) COMMENT '采取的措施',
    reported_by VARCHAR(100) COMMENT '报告人',
    reported_at DATETIME COMMENT '报告时间',
    status VARCHAR(50) DEFAULT 'REPORTED' COMMENT '状态',
    INDEX idx_safety_vessel (vessel_id),
    INDEX idx_safety_voyage (voyage_id),
    INDEX idx_safety_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='安全事件表';

CREATE TABLE IF NOT EXISTS maintenance_record (
    id BIGINT PRIMARY KEY COMMENT '维护记录ID',
    vessel_id BIGINT COMMENT '船舶ID',
    equipment JSON COMMENT '设备信息',
    maintenance_type VARCHAR(50) COMMENT '维护类型',
    description VARCHAR(2000) COMMENT '维护描述',
    parts_used JSON COMMENT '使用配件',
    performed_by VARCHAR(100) COMMENT '执行人',
    started_at DATETIME COMMENT '开始时间',
    completed_at DATETIME COMMENT '完成时间',
    status VARCHAR(50) DEFAULT 'OPEN' COMMENT '状态',
    INDEX idx_maintenance_vessel (vessel_id),
    INDEX idx_maintenance_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维护保养记录表';

CREATE TABLE IF NOT EXISTS noon_report (
    id BIGINT PRIMARY KEY COMMENT '中午报ID',
    voyage_id BIGINT COMMENT '航次ID',
    report_date DATE NOT NULL COMMENT '报告日期',
    position JSON COMMENT '位置信息',
    course DECIMAL(10,4) COMMENT '航向',
    speed DECIMAL(10,4) COMMENT '航速',
    distance_made_good DECIMAL(12,2) COMMENT '实际航程',
    distance_to_go DECIMAL(12,2) COMMENT '剩余航程',
    fuel_consumed DECIMAL(10,4) COMMENT '燃油消耗',
    fuel_remaining DECIMAL(10,4) COMMENT '剩余燃油',
    cargo_status VARCHAR(500) COMMENT '货物状态',
    weather_summary VARCHAR(500) COMMENT '天气摘要',
    eta DATETIME COMMENT '预计到港时间',
    remarks VARCHAR(1000) COMMENT '备注',
    INDEX idx_noon_voyage (voyage_id),
    INDEX idx_noon_date (report_date),
    UNIQUE KEY uk_voyage_date (voyage_id, report_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='中午报表';
