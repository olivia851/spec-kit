# 系统“好不好”评价指标体系 - 数据库设计文档 (Database Design)
**版本**: 1.0
**日期**: 2026年3月17日
**基于**: specification.md, clarification.md
**数据库**: MySQL 8.0 (开发) / TiDB (生产)

---

## 1. 数据库概述

### 1.1 设计原则
- **规范化**: 采用第三范式 (3NF) 设计
- **可扩展性**: 支持多租户架构
- **性能优化**: 合理使用索引和分区
- **数据完整性**: 外键约束和业务规则约束

### 1.2 数据库配置
```sql
-- 数据库创建
CREATE DATABASE evaluation_system
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE evaluation_system;
```

### 1.3 命名规范
- **表名**: 蛇形命名法 (snake_case)
- **字段名**: 蛇形命名法
- **主键**: `id` (BIGINT AUTO_INCREMENT)
- **外键**: `{table_name}_id`
- **索引**: `idx_{table_name}_{column_name}`

---

## 2. 核心实体关系图 (ERD)

```
┌─────────────────┐       ┌─────────────────┐
│     systems     │       │   indicators    │
├─────────────────┤       ├─────────────────┤
│ id (PK)         │◄────┐ │ id (PK)         │
│ system_name     │      │ │ indicator_name │
│ system_desc     │      │ │ category       │
│ create_time     │      │ │ subcategory    │
│ update_time     │      │ │ formula        │
│ tenant_id       │      │ │ unit           │
└─────────────────┘      │ │ nature         │
                         │ │ data_source    │
                         │ │ extract_method │
                         │ │ tenant_id      │
                         └─────────────────┘
                                │
                                │ 1:N
                                ▼
┌─────────────────┐       ┌─────────────────┐
│ indicator_data  │       │calculation_result│
├─────────────────┤       ├─────────────────┤
│ id (PK)         │       │ id (PK)         │
│ system_id (FK)  │◄────┐ │ system_id (FK)  │
│ indicator_id(FK)│      │ │ indicator_id(FK)│
│ actual_value    │      │ │ normalized_score│
│ period          │      │ │ period         │
│ create_time     │      │ │ calc_time      │
│ source          │      │ │ tenant_id      │
│ tenant_id       │      └─────────────────┘
└─────────────────┘
```

---

## 3. 表结构详细设计

### 3.1 systems (系统表)

**用途**: 存储待评价的系统信息

```sql
CREATE TABLE systems (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    system_name VARCHAR(100) NOT NULL COMMENT '系统名称',
    system_desc TEXT COMMENT '系统描述',
    tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户ID (0表示默认租户)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    UNIQUE KEY uk_system_name_tenant (system_name, tenant_id),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统表';
```

**字段说明**:
- `id`: 自增主键
- `system_name`: 系统名称，同一租户内唯一
- `system_desc`: 系统详细描述
- `tenant_id`: 租户ID，支持多租户隔离
- `create_time/update_time`: 审计字段

### 3.2 dimension_config (维度配置表)

**用途**: 存储评价维度的配置信息，支持动态扩展维度

```sql
CREATE TABLE dimension_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    dimension_code VARCHAR(50) NOT NULL COMMENT '维度编码',
    dimension_name VARCHAR(100) NOT NULL COMMENT '维度名称',
    description VARCHAR(500) COMMENT '维度描述',
    weight DECIMAL(5,4) NOT NULL DEFAULT 0.2000 COMMENT '维度权重',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '版本号',

    UNIQUE KEY uk_dimension_code_tenant (dimension_code, tenant_id),
    INDEX idx_status (status),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='维度配置表';
```

**字段说明**:
- `dimension_code`: 维度编码（英文，用于程序识别），同一租户内唯一
- `dimension_name`: 维度名称（中文，用于展示）
- `weight`: 维度权重，用于综合得分计算，0-1之间的小数
- `sort_order`: 排序顺序，用于前端展示
- `status`: 状态（ACTIVE-启用，INACTIVE-停用）
- `tenant_id`: 租户ID，用于多租户隔离
- **设计说明**: 本表支持动态增删改维度，无需修改代码。新增维度后，可在indicators表中引用。

**初始化数据示例**:
```sql
INSERT INTO dimension_config (dimension_code, dimension_name, weight, sort_order, description) VALUES
('SAFETY', '安全', 0.2, 1, '系统安全性相关指标'),
('STABILITY', '稳定', 0.2, 2, '系统稳定性相关指标'),
('PRACTICALITY', '实用', 0.2, 3, '系统实用性相关指标'),
('USABILITY', '好用', 0.2, 4, '系统易用性相关指标'),
('INTELLIGENCE', '智能', 0.2, 5, '系统智能化相关指标');
```

---

### 3.3 indicators (指标定义表)

**用途**: 存储评价指标的定义信息（支持动态配置，无数量限制）

```sql
CREATE TABLE indicators (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    indicator_code VARCHAR(50) NOT NULL COMMENT '指标编码',
    indicator_name VARCHAR(200) NOT NULL COMMENT '指标名称',
    dimension_code VARCHAR(50) NOT NULL COMMENT '维度编码',
    subcategory VARCHAR(100) COMMENT '子类别',
    formula VARCHAR(500) COMMENT '计算公式',
    unit VARCHAR(20) COMMENT '单位',
    nature VARCHAR(20) NOT NULL COMMENT '性质',
    data_source VARCHAR(100) COMMENT '数据来源',
    extract_method VARCHAR(20) NOT NULL DEFAULT '人工' COMMENT '提取方式',
    min_value DECIMAL(10,2) COMMENT '极小值',
    max_value DECIMAL(10,2) COMMENT '极大值',
    weight DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '指标权重',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    description VARCHAR(500) COMMENT '描述',
    calculation_formula VARCHAR(500) COMMENT '计算公式',
    responsible_dept VARCHAR(100) COMMENT '责任部门',
    tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '版本号',

    UNIQUE KEY uk_indicator_code_tenant (indicator_code, tenant_id),
    INDEX idx_dimension_code (dimension_code),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_create_time (create_time),
    CONSTRAINT fk_dimension FOREIGN KEY (dimension_code) REFERENCES dimension_config(dimension_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='指标定义表';
```

**字段说明**:
- `indicator_code`: 指标编码，同一租户内唯一
- `indicator_name`: 指标名称
- `dimension_code`: 维度编码（关联dimension_config表），支持动态扩展
- `nature`: 指标性质（POSITIVE-正向，NEGATIVE-负向）
- `weight`: 指标权重，用于维度得分计算
- `min_value/max_value`: Min-Max归一化的极值范围（动态可配置）
- **设计说明**: 本表支持动态增删改指标，无需修改代码。通过dimension_code关联维度配置表，实现维度动态扩展。

**重要改进**:
- ✅ 使用`dimension_code`替代ENUM，支持动态维度
- ✅ 添加外键约束，保证数据完整性
- ✅ 支持维度权重和指标权重双重配置

### 3.3 indicator_data (指标数据表)

**用途**: 存储指标的实际采集数据

```sql
CREATE TABLE indicator_data (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    system_id BIGINT NOT NULL COMMENT '系统ID',
    indicator_id BIGINT NOT NULL COMMENT '指标ID',
    actual_value DECIMAL(10,2) NOT NULL COMMENT '实际值',
    period VARCHAR(20) NOT NULL COMMENT '统计周期 (YYYY-MM)',
    source ENUM('人工', '自动') NOT NULL DEFAULT '人工' COMMENT '数据来源',
    collected_by BIGINT COMMENT '采集人ID',
    tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '录入时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    FOREIGN KEY (system_id) REFERENCES systems(id) ON DELETE CASCADE,
    FOREIGN KEY (indicator_id) REFERENCES indicators(id) ON DELETE CASCADE,

    UNIQUE KEY uk_system_indicator_period (system_id, indicator_id, period),
    INDEX idx_system_id (system_id),
    INDEX idx_indicator_id (indicator_id),
    INDEX idx_period (period),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='指标数据表';
```

**字段说明**:
- `actual_value`: 指标的实际测量值
- `period`: 统计周期，如"2026-03"
- `source`: 数据来源（人工录入或自动采集）
- 唯一约束: 同一系统、同一指标、同一周期只能有一条数据

### 3.4 calculation_results (计算结果表)

**用途**: 存储Min-Max归一化后的得分结果

```sql
CREATE TABLE calculation_results (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    system_id BIGINT NOT NULL COMMENT '系统ID',
    indicator_id BIGINT NOT NULL COMMENT '指标ID',
    normalized_score DECIMAL(5,2) NOT NULL COMMENT '标准化得分 (0-100)',
    period VARCHAR(20) NOT NULL COMMENT '统计周期',
    calc_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '计算时间',
    tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户ID',

    FOREIGN KEY (system_id) REFERENCES systems(id) ON DELETE CASCADE,
    FOREIGN KEY (indicator_id) REFERENCES indicators(id) ON DELETE CASCADE,

    UNIQUE KEY uk_system_indicator_period_calc (system_id, indicator_id, period),
    INDEX idx_system_id (system_id),
    INDEX idx_indicator_id (indicator_id),
    INDEX idx_period (period),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_calc_time (calc_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='计算结果表';
```

**字段说明**:
- `normalized_score`: Min-Max归一化后的得分 (0-100分)
- `calc_time`: 计算执行时间戳
- 唯一约束: 同一系统、同一指标、同一周期只能有一个计算结果

---

## 4. 索引设计

### 4.1 性能索引
```sql
-- 复合索引优化查询性能
CREATE INDEX idx_indicator_data_system_period ON indicator_data (system_id, period);
CREATE INDEX idx_calc_results_system_period ON calculation_results (system_id, period);
CREATE INDEX idx_calc_results_indicator_period ON calculation_results (indicator_id, period);

-- 租户隔离索引
CREATE INDEX idx_systems_tenant_name ON systems (tenant_id, system_name);
CREATE INDEX idx_indicators_tenant_category ON indicators (tenant_id, category);
```

### 4.2 分区策略 (可选)
```sql
-- 按月份分区 (适用于大量历史数据)
ALTER TABLE indicator_data PARTITION BY RANGE (YEAR(period) * 100 + MONTH(period)) (
    PARTITION p202601 VALUES LESS THAN (202602),
    PARTITION p202602 VALUES LESS THAN (202603),
    PARTITION p202603 VALUES LESS THAN (202604)
);

ALTER TABLE calculation_results PARTITION BY RANGE (YEAR(period) * 100 + MONTH(period)) (
    PARTITION p202601 VALUES LESS THAN (202602),
    PARTITION p202602 VALUES LESS THAN (202603),
    PARTITION p202603 VALUES LESS THAN (202604)
);
```

---

## 5. 数据约束与业务规则

### 5.1 外键约束
- `indicator_data.system_id` → `systems.id`
- `indicator_data.indicator_id` → `indicators.id`
- `calculation_results.system_id` → `systems.id`
- `calculation_results.indicator_id` → `indicators.id`

### 5.2 业务规则约束
```sql
-- 负向指标值不能为负数
DELIMITER //
CREATE TRIGGER check_negative_indicator_value
BEFORE INSERT ON indicator_data
FOR EACH ROW
BEGIN
    IF (SELECT nature FROM indicators WHERE id = NEW.indicator_id) = '负向'
       AND NEW.actual_value < 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '负向指标值不能为负数';
    END IF;
END;
//
DELIMITER ;
```

### 5.3 数据完整性
- **必填字段**: 所有核心业务字段设为NOT NULL
- **数据类型**: 使用适当的精度 (DECIMAL(10,2)用于得分)
- **字符集**: UTF8MB4支持中文和特殊字符

---

## 6. 初始化数据

### 6.1 基础指标数据
```sql
-- 插入31个评价指标定义
INSERT INTO indicators (indicator_name, category, subcategory, formula, unit, nature, data_source, extract_method, min_value, max_value) VALUES
('系统可用性', '稳定', '运行稳定性', '可用时间/总时间', '%', '正向', '系统监控', '自动', 0, 100),
('平均响应时间', '好用', '性能体验', '平均响应时间', 'ms', '负向', '系统监控', '自动', 100, 5000),
-- ... 其他29个指标
;
```

### 6.2 权限与安全
- **数据隔离**: 通过tenant_id实现租户数据隔离
- **访问控制**: 应用层控制用户只能访问本租户数据
- **审计日志**: 记录所有数据变更操作

---

## 7. 备份与恢复策略

### 7.1 备份策略
- **全量备份**: 每周日凌晨2:00
- **增量备份**: 每天凌晨2:00
- **日志备份**: 每小时备份一次

### 7.2 恢复测试
- **RTO**: 4小时内恢复服务
- **RPO**: 1小时数据丢失容忍度

---

## 8. 性能优化建议

### 8.1 查询优化
- 使用覆盖索引减少回表
- 合理分页避免大结果集
- 统计查询使用汇总表

### 8.2 存储优化
- 历史数据定期归档
- 大文件存储分离
- 读写分离部署

---

## 9. 扩展性设计

### 9.1 多租户支持
- **逻辑隔离**: 通过tenant_id字段实现
- **物理隔离**: 可升级为独立数据库
- **配置隔离**: 各租户可自定义指标权重

### 9.2 水平扩展
- **分库分表**: 支持大数据量扩展
- **缓存策略**: Redis缓存热点数据
- **异步处理**: 复杂计算使用消息队列

---

**文档维护**: 数据库结构如有变更，请同步更新此文档和相关代码。