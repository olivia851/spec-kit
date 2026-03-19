# 评价指标体系 API 文档

**版本**: 1.0.0  
**更新日期**: 2026-03-18  
**Base URL**: `http://localhost:8080`

---

## 📋 目录

1. [系统管理 API](#1-系统管理-api)
2. [指标管理 API](#2-指标管理-api)
3. [数据录入 API](#3-数据录入-api)
4. [计算与仪表板 API](#4-计算与仪表板-api)
5. [对比分析 API](#5-对比分析-api)
6. [通用响应格式](#6-通用响应格式)
7. [错误码说明](#7-错误码说明)

---

## 6. 通用响应格式

### ResponseResult<T>

所有 API 接口统一返回以下格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1710739200000
}
```

**字段说明：**

| 字段 | 类型 | 说明 |
|------|------|------|
| code | Integer | 响应码，200表示成功 |
| message | String | 响应消息 |
| data | T | 业务数据 |
| timestamp | Long | 响应时间戳 |

---

## 7. 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 参数错误 |
| 401 | 未授权 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |
| 1001 | 数据已存在 |
| 1002 | 数据不存在 |
| 1003 | 权重配置错误 |
| 1004 | 计算错误 |
| 1005 | 导入错误 |
| 1006 | 导出错误 |

---

## 📌 使用说明

### 认证方式

本系统使用 JWT Token 进行认证，需要在请求头中添加：

```
Authorization: Bearer <your-jwt-token>
```

### 示例请求

```bash
# 获取系统列表
curl -X GET "http://localhost:8080/api/systems/list?page=1&size=10" \
  -H "Authorization: Bearer your-token"
```

### Swagger UI

启动应用后，访问 Swagger UI：

```
http://localhost:8080/swagger-ui.html
```

---

## 🔧 技术栈

- **后端**: Spring Boot 3.x, Spring Data JPA, MySQL
- **前端**: Vue 2.x, Element UI, ECharts
- **API 文档**: Swagger/OpenAPI 3.0
- **构建工具**: Maven

---

**文档维护**: 技术团队  
**最后更新**: 2026-03-18
