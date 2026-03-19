# 系统“好不好”评价指标体系 - API 接口设计文档 (API Design)
**版本**: 1.0
**日期**: 2026年3月17日
**基于**: specification.md, clarification.md
**工具**: OpenAPI 3.0 规范

---

## 1. 概述

### 1.1 API 设计原则
- **RESTful 设计**: 遵循 REST 架构风格
- **资源导向**: 以资源为中心的设计理念
- **无状态**: 每个请求都是独立的
- **统一接口**: 标准化的请求/响应格式

### 1.2 基础信息
- **基础URL**: `https://api.evaluation-system.com/v1`
- **认证方式**: JWT Bearer Token
- **数据格式**: JSON
- **字符编码**: UTF-8

### 1.3 通用响应格式
```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": "2026-03-17T10:00:00Z",
  "requestId": "req-123456"
}
```

### 1.4 错误响应格式
```json
{
  "code": 400,
  "message": "参数错误",
  "errors": [
    {
      "field": "systemName",
      "message": "系统名称不能为空"
    }
  ],
  "timestamp": "2026-03-17T10:00:00Z",
  "requestId": "req-123456"
}
```

---

## 2. 认证接口

### 2.1 登录
**接口**: `POST /auth/login`

**请求体**:
```json
{
  "username": "admin",
  "password": "password123"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expiresIn": 3600,
    "user": {
      "id": 1,
      "username": "admin",
      "role": "ADMIN"
    }
  }
}
```

### 2.2 登出
**接口**: `POST /auth/logout`

**响应**:
```json
{
  "code": 200,
  "message": "登出成功"
}
```

---

## 3. 系统管理接口

### 3.1 获取系统列表
**接口**: `GET /systems`

**查询参数**:
- `page`: 页码 (默认: 1)
- `size`: 每页数量 (默认: 20)
- `name`: 系统名称筛选

**响应**:
```json
{
  "code": 200,
  "data": {
    "content": [
      {
        "systemId": 1,
        "systemName": "用户管理系统",
        "systemDesc": "管理用户账户和权限",
        "createTime": "2026-01-01T00:00:00Z",
        "updateTime": "2026-03-17T10:00:00Z"
      }
    ],
    "pageable": {
      "page": 1,
      "size": 20,
      "totalElements": 50,
      "totalPages": 3
    }
  }
}
```

### 3.2 创建系统
**接口**: `POST /systems`

**请求体**:
```json
{
  "systemName": "新系统名称",
  "systemDesc": "系统描述"
}
```

### 3.3 更新系统
**接口**: `PUT /systems/{systemId}`

### 3.4 删除系统
**接口**: `DELETE /systems/{systemId}`

---

## 4. 指标管理接口

### 4.1 获取指标定义列表
**接口**: `GET /indicators`

**查询参数**:
- `category`: 维度筛选 (安全/稳定/实用/好用/智能)
- `page`: 页码
- `size`: 每页数量

**响应**:
```json
{
  "code": 200,
  "data": {
    "content": [
      {
        "indicatorId": 1,
        "indicatorName": "系统可用性",
        "category": "稳定",
        "subcategory": "运行稳定性",
        "formula": "可用时间/总时间",
        "unit": "%",
        "nature": "正向",
        "dataSource": "系统监控",
        "extractMethod": "自动"
      }
    ]
  }
}
```

### 4.2 创建指标定义
**接口**: `POST /indicators`

**请求体**:
```json
{
  "indicatorName": "指标名称",
  "category": "安全",
  "subcategory": "安全指标",
  "formula": "计算公式",
  "unit": "%",
  "nature": "正向",
  "dataSource": "数据来源",
  "extractMethod": "自动"
}
```

### 4.3 更新指标定义
**接口**: `PUT /indicators/{indicatorId}`

### 4.4 删除指标定义
**接口**: `DELETE /indicators/{indicatorId}`

---

## 5. 数据录入接口

### 5.1 录入指标数据
**接口**: `POST /data`

**请求体**:
```json
{
  "systemId": 1,
  "indicatorId": 1,
  "actualValue": 99.5,
  "period": "2026-03",
  "source": "人工录入"
}
```

**批量录入**:
```json
{
  "data": [
    {
      "systemId": 1,
      "indicatorId": 1,
      "actualValue": 99.5,
      "period": "2026-03"
    },
    {
      "systemId": 1,
      "indicatorId": 2,
      "actualValue": 95.2,
      "period": "2026-03"
    }
  ]
}
```

### 5.2 获取系统指标数据
**接口**: `GET /data/{systemId}`

**查询参数**:
- `period`: 统计周期 (2026-03)
- `indicatorId`: 指标ID筛选

### 5.3 更新数据
**接口**: `PUT /data/{dataId}`

### 5.4 删除数据
**接口**: `DELETE /data/{dataId}`

---

## 6. 计算接口

### 6.1 触发得分计算
**接口**: `POST /calculate/{systemId}`

**查询参数**:
- `period`: 计算周期 (默认: 当前月)

**响应**:
```json
{
  "code": 200,
  "message": "计算完成",
  "data": {
    "taskId": "calc-123456",
    "status": "COMPLETED",
    "results": [
      {
        "indicatorId": 1,
        "normalizedScore": 95.5
      }
    ]
  }
}
```

### 6.2 获取计算结果
**接口**: `GET /results/{systemId}`

**查询参数**:
- `period`: 统计周期

**响应**:
```json
{
  "code": 200,
  "data": {
    "systemId": 1,
    "period": "2026-03",
    "dimensions": {
      "安全": 92.5,
      "稳定": 88.3,
      "实用": 95.1,
      "好用": 87.9,
      "智能": 91.2
    },
    "indicators": [
      {
        "indicatorId": 1,
        "indicatorName": "系统可用性",
        "actualValue": 99.5,
        "normalizedScore": 95.5,
        "category": "稳定"
      }
    ]
  }
}
```

---

## 7. 可视化接口

### 7.1 获取仪表板数据
**接口**: `GET /dashboard/{systemId}`

**响应**:
```json
{
  "code": 200,
  "data": {
    "radarData": {
      "dimensions": ["安全", "稳定", "实用", "好用", "智能"],
      "scores": [92.5, 88.3, 95.1, 87.9, 91.2]
    },
    "comparisonData": {
      "currentSystem": [92.5, 88.3, 95.1, 87.9, 91.2],
      "departmentAvg": [89.3, 91.7, 93.2, 88.5, 90.1]
    },
    "trends": [
      {
        "period": "2026-01",
        "dimensions": [90.1, 85.2, 92.3, 84.1, 88.9]
      },
      {
        "period": "2026-02",
        "dimensions": [91.3, 87.8, 94.2, 86.5, 89.7]
      },
      {
        "period": "2026-03",
        "dimensions": [92.5, 88.3, 95.1, 87.9, 91.2]
      }
    ]
  }
}
```

### 7.2 获取对比分析数据
**接口**: `GET /compare/{systemId}`

**查询参数**:
- `compareWith`: 对比类型 (department/systems)

---

## 8. 错误码定义

| 错误码 | 说明 | HTTP状态码 |
|--------|------|------------|
| 1001 | 参数错误 | 400 |
| 1002 | 资源不存在 | 404 |
| 1003 | 权限不足 | 403 |
| 1004 | 数据验证失败 | 400 |
| 1005 | 系统内部错误 | 500 |
| 2001 | 用户未登录 | 401 |
| 2002 | Token已过期 | 401 |
| 2003 | Token无效 | 401 |

---

## 9. 版本控制

### 9.1 API版本策略
- **版本号**: 在URL路径中体现 (v1)
- **向后兼容**: 新版本API不影响旧版本
- **废弃策略**: 提前3个月通知API废弃

### 9.2 变更日志
- **v1.0** (2026-03-17): 初始版本发布

---

## 10. 性能要求

### 10.1 响应时间
- **GET请求**: < 500ms (95%分位)
- **POST/PUT/DELETE请求**: < 1s (95%分位)
- **复杂计算**: < 5s (异步处理)

### 10.2 并发处理
- **同时在线用户**: > 100
- **并发请求**: > 50 QPS

---

## 11. 安全要求

### 11.1 认证授权
- **JWT Token**: 有效期1小时
- **角色权限**: ADMIN, USER, GUEST
- **接口权限**: 基于角色的访问控制

### 11.2 数据保护
- **HTTPS**: 强制使用HTTPS
- **敏感数据**: 加密存储和传输
- **日志记录**: 关键操作审计日志

---

**文档维护**: API接口如有变更，请及时更新此文档。