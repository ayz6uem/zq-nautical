# 船舶航海日志与航行数据采集系统 API 文档

## 目录
1. [概述](#1-概述)
2. [位置坐标格式](#2-位置坐标格式)
3. [蒲福氏风力等级表](#3-蒲福氏风力等级表)
4. [海况等级定义](#4-海况等级定义)
5. [UN/LOCODE 港口代码说明](#5-unlocode-港口代码说明)
6. [API 接口列表](#6-api-接口列表)
7. [数据模型](#7-数据模型)
8. [业务约束](#8-业务约束)

---

## 1. 概述

本系统是一个完整的船舶航海日志与航行数据采集系统，采用前后端分离架构。

### 技术栈
- **后端**: Java 17 + Spring Boot 3.2.5 + Maven 多模块
- **前端**: React 18 + TypeScript + Vite + Ant Design 5
- **数据库**: MySQL 8.x + MyBatis-Plus 3.5.5
- **安全**: Spring Security + JWT 0.12.5
- **其他**: EasyExcel（报告导出）、Caffeine（缓存）

### 项目结构
```
zq-nautical/
├── pom.xml                          # 父项目配置
├── checkstyle.xml                   # Checkstyle 配置
├── nautical-common/                 # 公共模块
│   ├── 异常处理
│   ├── 常量定义
│   ├── 工具类
│   ├── 缓存配置
│   └── 全局异常处理
├── nautical-entity/                 # 实体模块
│   ├── 8个实体类
│   ├── 14个枚举类
│   └── 6个DTO类
├── nautical-dao/                    # 数据访问模块
│   └── 8个Mapper接口
├── nautical-service/                # 业务逻辑模块
│   ├── 9个Service实现
│   ├── Spring Security + JWT
│   └── 单元测试
├── nautical-web/                    # API模块
│   ├── 10个Controller
│   ├── 启动类
│   ├── 配置文件
│   └── 数据库脚本
└── frontend/                        # 前端项目
    ├── 7个页面组件
    ├── API服务层
    └── 类型定义
```

---

## 2. 位置坐标格式

### 纬度格式 (Latitude)
```
格式: [N/S] DD°MM.M'
示例: N 31°14.5'
```

- **N**: 北纬 (Positive)
- **S**: 南纬 (Negative)
- **DD**: 度数 (00-90)
- **MM.M**: 分 (00.0-59.9)

### 经度格式 (Longitude)
```
格式: [E/W] DDD°MM.M'
示例: E 121°28.8'
```

- **E**: 东经 (Positive)
- **W**: 西经 (Negative)
- **DDD**: 度数 (000-180)
- **MM.M**: 分 (00.0-59.9)

### 转换规则
| 格式示例 | 十进制度数 | 说明 |
|----------|-----------|------|
| N 31°14.5' | 31.2417° | 北纬 |
| S 31°14.5' | -31.2417° | 南纬 |
| E 121°28.8' | 121.48° | 东经 |
| W 121°28.8' | -121.48° | 西经 |

### 计算公式
```
十进制度数 = 度数 + 分/60

例如:
31°14.5' = 31 + 14.5/60 = 31 + 0.2417 = 31.2417°
```

### 位置 JSON 结构
```json
{
  "latitude": 31.2417,
  "longitude": 121.48,
  "latitudeStr": "N 31°14.5'",
  "longitudeStr": "E 121°28.8'"
}
```

### GeoJSON LineString 格式 (航迹数据)
```json
{
  "type": "LineString",
  "coordinates": [
    [121.48, 31.2417],
    [121.50, 31.25],
    [121.55, 31.28]
  ]
}
```

**注意**: GeoJSON 坐标顺序为 `[经度, 纬度]`

---

## 3. 蒲福氏风力等级表 (Beaufort Scale)

| 等级 | 名称 | 风速范围(节) | 海面状态 | 陆地现象 | 业务规则 |
|------|------|-------------|----------|----------|----------|
| 0 | 无风 | < 1 | 海面如镜 | 静烟直上 | - |
| 1 | 软风 | 1-3 | 微波如鳞 | 烟能表示风向 | - |
| 2 | 轻风 | 4-6 | 小波峰未破碎 | 人面感觉有风 | - |
| 3 | 微风 | 7-10 | 小波峰顶破裂 | 旌旗展开 | - |
| 4 | 和风 | 11-16 | 小浪白沫波峰 | 小树摇动 | - |
| 5 | 劲风 | 17-21 | 中浪折沫峰群 | 小树摇摆 | - |
| 6 | 强风 | 22-27 | 大浪白沫离峰 | 举伞困难 | - |
| 7 | 疾风 | 28-33 | 破峰白沫成条 | 迎风步行困难 | - |
| 8 | 大风 | 34-40 | 浪长高有浪花 | 树枝折断 | **恶劣天气事件** |
| 9 | 烈风 | 41-47 | 浪峰倒卷 | 建筑物损坏 | **恶劣天气事件** |
| 10 | 狂风 | 48-55 | 海浪翻滚咆哮 | 树连根拔起 | **恶劣天气事件** |
| 11 | 暴风 | 56-63 | 波峰全呈飞沫 | 损毁重大 | **恶劣天气事件** |
| 12 | 飓风 | > 63 | 海浪滔天 | 摧毁极大 | **恶劣天气事件** |

### 业务规则
- **蒲福氏风力等级 ≥ 8 级** 时，系统自动记录为恶劣天气事件，并自动创建安全事件记录
- 对应海况等级 ≥ 6 级

---

## 4. 海况等级定义 (Sea State Scale)

| 等级 | 波高范围(米) | 海面状态 | 对应风力等级 | 说明 |
|------|-------------|----------|-------------|------|
| 0 | 0 | 海面如镜 | 0 | 完全平静 |
| 1 | 0-0.1 | 波纹如鳞，无浪花 | 0-1 | 微浪 |
| 2 | 0.1-0.5 | 小浪，波峰透明 | 2-3 | 轻浪 |
| 3 | 0.5-1.25 | 中浪，波峰开始破碎 | 4-5 | 中浪 |
| 4 | 1.25-2.5 | 大浪，白浪成群 | 6-7 | 大浪 |
| 5 | 2.0-4.0 | 中浪较大，波峰开始破碎，浪花明显 | 8 | 巨浪 |
| 6 | 4.0-6.0 | 浪长增大，白沫显著 | 9-10 | 狂浪 |
| 7 | 6.0-9.0 | 浪峰开始倒卷，飞沫影响能见度 | 11 | 狂涛 |
| 8 | 9.0-14.0 | 浪高大而碎裂，海面成白色泡沫 | 12 | 怒涛 |
| 9 | > 14.0 | 异常巨浪，海面完全被白沫覆盖，能见度严重受影响 | 12+ | 异常怒涛 |

### 与风力等级对应关系
- 海况等级 0-4 → 风力 0-7 级 (正常)
- 海况等级 5-9 → 风力 8-12+ 级 (恶劣天气)

---

## 5. UN/LOCODE 港口代码说明

### 什么是 UN/LOCODE？
UN/LOCODE (United Nations Code for Trade and Transport Locations) 是联合国制定的贸易和运输地点代码，用于唯一标识世界各地的港口、机场、内陆货运站等地点。

### 代码格式
```
格式: CCLLL
示例: CNSHA (上海港)
```

- **CC**: 两位国家代码 (ISO 3166-1 alpha-2)
- **LLL**: 三位地点代码

### 中国主要港口代码示例
| 港口名称 | UN/LOCODE | 国家 |
|----------|-----------|------|
| 上海港 | CNSHA | CN |
| 宁波舟山港 | CNGBO | CN |
| 深圳港 | CNSZN | CN |
| 广州港 | CNGZH | CN |
| 青岛港 | CNTAO | CN |
| 天津港 | CNTXG | CN |
| 大连港 | CNDLC | CN |
| 厦门港 | CNXMN | CN |

### 世界主要港口代码示例
| 港口名称 | UN/LOCODE | 国家 |
|----------|-----------|------|
| 新加坡港 | SGSIN | SG |
| 鹿特丹港 | NLRTM | NL |
| 汉堡港 | DEHAM | DE |
| 洛杉矶港 | USLAX | US |
| 纽约港 | USNYC | US |
| 东京港 | JPTYO | JP |
| 釜山港 | KRPUS | KR |

### 系统中的使用
- `PortCall.portCode` 字段存储 UN/LOCODE
- 用于唯一标识港口，便于数据统计和分析
- 可用于港口信息缓存 (Caffeine)

---

## 6. API 接口列表

### 认证接口

#### POST /api/auth/login - 用户登录
```http
POST /api/auth/login
Content-Type: application/json

Request:
{
  "username": "admin",
  "password": "admin123"
}

Response:
{
  "success": true,
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "username": "admin",
    "roles": ["ADMIN"]
  }
}
```

**默认账号**:
| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 管理员 |
| captain | captain123 | 船长 |
| officer | officer123 | 驾驶员 |

---

### 船舶管理接口

#### GET /api/vessels - 获取船舶列表
```http
GET /api/vessels?page=1&size=10&status=ACTIVE
Authorization: Bearer {token}

Response:
{
  "success": true,
  "data": {
    "records": [
      {
        "id": 1,
        "name": "中远之星",
        "imoNumber": "IMO9700000",
        "mmsi": "413333333",
        "vesselType": "CONTAINER",
        "flag": "China",
        "grossTonnage": 150000.00,
        "netTonnage": 90000.00,
        "lengthOverall": 366.00,
        "beam": 51.00,
        "draft": 14.50,
        "yearBuilt": 2018,
        "classificationSociety": "CCS",
        "status": "ACTIVE"
      }
    ],
    "total": 10,
    "current": 1,
    "size": 10
  }
}
```

#### GET /api/vessels/{id} - 获取船舶详情
```http
GET /api/vessels/1
Authorization: Bearer {token}
```

#### GET /api/vessels/{id}/position - 获取船舶当前位置
```http
GET /api/vessels/1/position
Authorization: Bearer {token}

Response:
{
  "success": true,
  "data": {
    "latitude": 31.2417,
    "longitude": 121.48,
    "latitudeStr": "N 31°14.5'",
    "longitudeStr": "E 121°28.8'",
    "speed": 14.5,
    "course": 180.0
  }
}
```

#### GET /api/vessels/{id}/track - 获取船舶历史航迹 (GeoJSON)
```http
GET /api/vessels/1/track
Authorization: Bearer {token}

Response:
{
  "success": true,
  "data": {
    "type": "LineString",
    "coordinates": [
      [121.48, 31.2417],
      [121.50, 31.25],
      [121.55, 31.28]
    ]
  }
}
```

#### POST /api/vessels - 创建船舶
```http
POST /api/vessels
Content-Type: application/json
Authorization: Bearer {token}

Request:
{
  "name": "中远之星",
  "imoNumber": "IMO9700000",
  "mmsi": "413333333",
  "vesselType": "CONTAINER",
  "flag": "China",
  "grossTonnage": 150000.00,
  "status": "ACTIVE"
}
```

---

### 航次管理接口

#### GET /api/voyages - 获取航次列表
```http
GET /api/voyages?vesselId=1&status=IN_PROGRESS
Authorization: Bearer {token}
```

#### POST /api/voyages - 创建航次
```http
POST /api/voyages
Content-Type: application/json
Authorization: Bearer {token}

Request:
{
  "vesselId": 1,
  "voyageNo": "VOY-2024-001",
  "departurePort": "上海港",
  "arrivalPort": "宁波港",
  "departureTime": "2024-03-15T08:00:00",
  "estimatedArrival": "2024-03-16T12:00:00",
  "distance": 150.00,
  "cargoType": "集装箱",
  "cargoWeight": 50000.00,
  "status": "PLANNED",
  "captainId": 1
}
```

#### GET /api/voyages/{id}/log-entries - 获取航次日志列表
```http
GET /api/voyages/1/log-entries?page=1&size=20
Authorization: Bearer {token}
```

#### POST /api/voyages/{id}/log-entries - 记录航海日志
```http
POST /api/voyages/1/log-entries
Content-Type: application/json
Authorization: Bearer {token}

Request:
{
  "entryDate": "2024-03-15",
  "entryTime": "12:00:00",
  "entryType": "NAVIGATION",
  "position": {
    "latitude": 31.2417,
    "longitude": 121.48,
    "latitudeStr": "N 31°14.5'",
    "longitudeStr": "E 121°28.8'"
  },
  "course": 180.0,
  "speed": 14.5,
  "heading": 182.0,
  "windDirection": "NE",
  "windForce": 5,
  "seaState": 3,
  "visibility": "GOOD",
  "barometricPressure": 1013.0,
  "temperature": 25.0,
  "seaWaterTemperature": 20.0,
  "weatherDescription": "晴",
  "engineRpm": 90,
  "fuelConsumption": 25.5,
  "cargoStatus": "正常",
  "safetyNotes": "无",
  "recordedBy": "张三"
}

**业务规则**:
- 日志提交频率至少每4小时一次
- 风力等级 ≥ 8 级时自动创建安全事件
```

#### GET /api/voyages/{id}/port-calls - 获取港口停靠记录
```http
GET /api/voyages/1/port-calls
Authorization: Bearer {token}
```

#### POST /api/voyages/{id}/port-calls - 记录港口停靠
```http
POST /api/voyages/1/port-calls
Content-Type: application/json
Authorization: Bearer {token}

Request:
{
  "portName": "上海港",
  "portCode": "CNSHA",
  "callType": "LOADING",
  "arrivalTime": "2024-03-15T08:00:00",
  "departureTime": "2024-03-16T08:00:00",
  "cargoLoaded": 5000.00,
  "cargoDischarged": 3000.00,
  "bunkerQuantity": 500.00,
  "portExpenses": 50000.00,
  "agentName": "上海外轮代理",
  "status": "DEPARTED"
}
```

#### POST /api/voyages/{id}/noon-report - 提交中午报
```http
POST /api/voyages/1/noon-report
Content-Type: application/json
Authorization: Bearer {token}

Request:
{
  "reportDate": "2024-03-15",
  "position": {
    "latitude": 31.2417,
    "longitude": 121.48,
    "latitudeStr": "N 31°14.5'",
    "longitudeStr": "E 121°28.8'"
  },
  "course": 180.0,
  "speed": 14.5,
  "distanceMadeGood": 150.00,
  "distanceToGo": 300.00,
  "fuelConsumed": 25.0,
  "fuelRemaining": 150.0,
  "cargoStatus": "正常",
  "weatherSummary": "晴转多云",
  "eta": "2024-03-16T12:00:00",
  "remarks": "无异常"
}

**业务规则**:
- 每日12:00 UTC 必须提交中午报
- 同一航次同一日期只能提交一次
```

---

### 安全事件接口

#### GET /api/safety-events - 获取安全事件列表
```http
GET /api/safety-events?vesselId=1&severity=MAJOR
Authorization: Bearer {token}
```

#### POST /api/safety-events - 上报安全事件
```http
POST /api/safety-events
Content-Type: application/json
Authorization: Bearer {token}

Request:
{
  "vesselId": 1,
  "voyageId": 1,
  "eventType": "COLLISION_RISK",
  "description": "发现前方有船舶，存在碰撞风险",
  "severity": "MAJOR",
  "location": {
    "latitude": 31.2417,
    "longitude": 121.48
  },
  "actions": "已调整航向，联系对方船舶",
  "reportedBy": "船长",
  "status": "REPORTED"
}

**业务规则**:
- MAJOR 及以上严重程度需在 2 小时内上报
- 系统自动记录恶劣天气事件 (风力 ≥ 8 级)
```

---

### 船员管理接口

#### GET /api/vessels/{id}/crew - 获取船舶船员列表
```http
GET /api/vessels/1/crew?status=ON_BOARD
Authorization: Bearer {token}
```

#### GET /api/crew/expiring - 获取即将到期证书
```http
GET /api/crew/expiring?days=90
Authorization: Bearer {token}

**业务规则**:
- 证书到期前 90 天自动提醒
```

#### POST /api/vessels/{id}/crew - 添加船员
```http
POST /api/vessels/1/crew
Content-Type: application/json
Authorization: Bearer {token}

Request:
{
  "name": "张三",
  "rank": "CAPTAIN",
  "certificateNo": "CERT-001",
  "certificateExpiry": "2025-12-31",
  "nationality": "China",
  "passportNo": "PASSPORT-001",
  "joinedDate": "2024-01-01",
  "status": "ON_BOARD"
}
```

---

### 维护保养接口

#### GET /api/maintenance - 获取维护记录列表
```http
GET /api/maintenance?vesselId=1&status=OPEN
Authorization: Bearer {token}
```

#### POST /api/maintenance - 记录维护保养
```http
POST /api/maintenance
Content-Type: application/json
Authorization: Bearer {token}

Request:
{
  "vesselId": 1,
  "equipment": {
    "name": "主机",
    "model": "MAN B&W 6S60ME-C"
  },
  "maintenanceType": "PLANNED",
  "description": "常规保养",
  "partsUsed": [
    {"partNo": "P001", "name": "机油滤清器", "quantity": 1}
  ],
  "performedBy": "轮机长",
  "startedAt": "2024-03-15T08:00:00",
  "completedAt": "2024-03-15T16:00:00",
  "status": "COMPLETED"
}
```

---

### 统计接口

#### GET /api/stats - 获取统计数据
```http
GET /api/stats
Authorization: Bearer {token}

Response:
{
  "success": true,
  "data": {
    "totalVessels": 10,
    "activeVessels": 8,
    "totalVoyages": 100,
    "activeVoyages": 5,
    "totalDistance": 50000.0,
    "totalFuelConsumption": 8500.0,
    "avgSpeed": 14.5,
    "safetyEventCount": 15,
    "maintenanceRecordCount": 50,
    "crewCount": 150,
    "portCallCount": 200
  }
}
```

#### GET /api/stats/voyage/{id}/export - 导出航次报告 (Excel)
```http
GET /api/stats/voyage/1/export
Authorization: Bearer {token}

Response: Excel 文件下载
```

---

## 7. 数据模型

### 枚举定义

#### 船舶类型 (VesselType)
| 枚举值 | 说明 |
|--------|------|
| CARGO | 货船 |
| TANKER | 油轮 |
| CONTAINER | 集装箱船 |
| PASSENGER | 客船 |
| FISHING | 渔船 |
| TUG | 拖船 |
| OTHER | 其他 |

#### 船舶状态 (VesselStatus)
| 枚举值 | 说明 |
|--------|------|
| ACTIVE | 运营中 |
| IN_SERVICE | 服务中 |
| DRY_DOCK | 干坞 |
| DECOMMISSIONED | 退役 |

#### 船员职位 (CrewRank)
| 枚举值 | 说明 |
|--------|------|
| CAPTAIN | 船长 |
| CHIEF_OFFICER | 大副 |
| SECOND_OFFICER | 二副 |
| THIRD_OFFICER | 三副 |
| CHIEF_ENGINEER | 轮机长 |
| SECOND_ENGINEER | 大管轮 |
| BOSUN | 水手长 |
| ABLE_SEAMAN | 一级水手 |
| ORDINARY_SEAMAN | 二级水手 |
| COOK | 厨师 |
| CADET | 实习生 |

#### 船员状态 (CrewStatus)
| 枚举值 | 说明 |
|--------|------|
| ON_BOARD | 在船 |
| ON_LEAVE | 休假 |
| TRANSFERRED | 已调遣 |

#### 航次状态 (VoyageStatus)
| 枚举值 | 说明 |
|--------|------|
| PLANNED | 计划中 |
| IN_PROGRESS | 进行中 |
| COMPLETED | 已完成 |
| CANCELLED | 已取消 |

#### 日志类型 (LogEntryType)
| 枚举值 | 说明 |
|--------|------|
| NAVIGATION | 航行 |
| WEATHER | 气象 |
| CARGO | 货物 |
| SAFETY | 安全 |
| MAINTENANCE | 维护 |
| PORT | 港口 |
| OTHER | 其他 |

#### 能见度 (Visibility)
| 枚举值 | 说明 |
|--------|------|
| EXCELLENT | 极好 |
| GOOD | 良好 |
| MODERATE | 一般 |
| POOR | 较差 |
| VERY_POOR | 极差 |

#### 停靠类型 (CallType)
| 枚举值 | 说明 |
|--------|------|
| LOADING | 装货 |
| DISCHARGING | 卸货 |
| BUNKERING | 加油 |
| REPAIR | 修理 |
| CREW_CHANGE | 船员调换 |

#### 安全事件类型 (SafetyEventType)
| 枚举值 | 说明 |
|--------|------|
| NEAR_MISS | 未遂事件 |
| COLLISION_RISK | 碰撞风险 |
| GROUNDING_RISK | 搁浅风险 |
| FIRE_DRILL | 消防演习 |
| MAN_OVERBOARD_DRILL | 人员落水演习 |
| POLLUTION | 污染事件 |
| MEDICAL_EMERGENCY | 医疗紧急 |
| PIRACY_ENCOUNTER | 海盗遭遇 |
| HEAVY_WEATHER | 恶劣天气 |

#### 安全事件严重程度 (SafetyEventSeverity)
| 枚举值 | 说明 | 上报时限 |
|--------|------|----------|
| MINOR | 轻微 | 无限制 |
| MODERATE | 中等 | 无限制 |
| **MAJOR** | 重大 | **2小时内** |
| **CATASTROPHIC** | 灾难性 | **2小时内** |

#### 安全事件状态 (SafetyEventStatus)
| 枚举值 | 说明 |
|--------|------|
| REPORTED | 已报告 |
| INVESTIGATED | 已调查 |
| CLOSED | 已关闭 |

#### 维护类型 (MaintenanceType)
| 枚举值 | 说明 |
|--------|------|
| PLANNED | 计划内 |
| UNPLANNED | 计划外 |
| EMERGENCY | 紧急 |

#### 维护状态 (MaintenanceStatus)
| 枚举值 | 说明 |
|--------|------|
| OPEN | 待开始 |
| IN_PROGRESS | 进行中 |
| COMPLETED | 已完成 |

---

## 8. 业务约束

### 1. 航海日志提交频率
- **约束**: 每 4 小时至少记录一次
- **实现**: `LogEntryServiceImpl.validateLogFrequency()`
- **异常**: 4小时内重复提交抛出 `BusinessException`

### 2. 中午报每日提交
- **约束**: 每日 12:00 UTC 必须提交
- **实现**: `NoonReportServiceImpl.validateDailyReport()`
- **异常**: 同一航次同一日期重复提交抛出异常

### 3. 位置坐标格式
- **约束**: 纬度 N/S DD°MM.M'，经度 E/W DDD°MM.M'
- **实现**: `PositionUtils.parseLatitude()`, `PositionUtils.parseLongitude()`
- **示例**: N 31°14.5', E 121°28.8'

### 4. 安全事件及时性
- **约束**: MAJOR / CATASTROPHIC 级事件需在 2 小时内上报
- **实现**: `SafetyEventServiceImpl.validateReportTiming()`
- **异常**: 超时提交抛出 `BusinessException`

### 5. 船员证书到期提醒
- **约束**: 证书到期前 90 天自动提醒
- **实现**: `CrewMemberServiceImpl.isCertificateExpiring()`
- **提醒**: 证书到期前 90 天内标记为即将到期

### 6. 恶劣天气自动记录
- **约束**: 蒲福氏风力等级 ≥ 8 级自动记录为恶劣天气事件
- **实现**: `LogEntryServiceImpl.checkHeavyWeather()`
- **触发**: 风力 ≥ 8 级时自动创建 `SafetyEvent` 记录

### 7. 航次状态流转规则
```
PLANNED → IN_PROGRESS / COMPLETED / CANCELLED
IN_PROGRESS → COMPLETED / CANCELLED
COMPLETED → 无法流转到其他状态
CANCELLED → 无法流转到其他状态
```

- **实现**: `VoyageServiceImpl.isValidTransition()`
- **异常**: 非法状态转换抛出 `BusinessException`

### 8. 航迹数据格式
- **约束**: 使用 GeoJSON LineString 格式
- **坐标顺序**: [经度, 纬度]
- **示例**:
```json
{
  "type": "LineString",
  "coordinates": [
    [121.48, 31.2417],
    [121.50, 31.25]
  ]
}
```

---

## 附录

### A. 错误码定义
| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未授权 |
| 403 | 权限不足 |
| 500 | 服务器内部错误 |

### B. 默认用户
| 用户名 | 密码 | 角色 | 权限 |
|--------|------|------|------|
| admin | admin123 | ADMIN | 全部权限 |
| captain | captain123 | CAPTAIN | 船舶管理权限 |
| officer | officer123 | OFFICER | 日志录入权限 |

### C. 时区说明
- 系统所有时间统一使用 **UTC 时区**
- 前端显示时根据用户本地时区转换

### D. 数据导出格式
- 航次报告导出为 **Excel (.xlsx)** 格式
- 使用 EasyExcel 库实现
