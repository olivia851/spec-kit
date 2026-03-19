-- 数据库创建
CREATE DATABASE IF NOT EXISTS evaluation_system
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE evaluation_system;

-- 系统表
CREATE TABLE IF NOT EXISTS systems (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '系统编码',
    name VARCHAR(100) NOT NULL COMMENT '系统名称',
    description VARCHAR(500) COMMENT '系统描述',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态',
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '租户ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '乐观锁版本号',

    INDEX idx_tenant_id (tenant_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统表';

-- 维度配置表
CREATE TABLE IF NOT EXISTS dimension_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    dimension_code VARCHAR(50) NOT NULL UNIQUE COMMENT '维度编码',
    dimension_name VARCHAR(100) NOT NULL COMMENT '维度名称',
    description VARCHAR(500) COMMENT '维度描述',
    weight DECIMAL(5,2) NOT NULL DEFAULT 0.20 COMMENT '权重(0-1)',
    sort_order INT COMMENT '排序顺序',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态',
    icon_class VARCHAR(100) COMMENT '图标类名',
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '租户ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '乐观锁版本号',

    INDEX idx_status (status),
    INDEX idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='维度配置表';

-- 指标定义表
CREATE TABLE IF NOT EXISTS indicators (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '指标编码',
    name VARCHAR(200) NOT NULL COMMENT '指标名称',
    dimension VARCHAR(50) NOT NULL COMMENT '维度编码',
    weight DECIMAL(5,2) NOT NULL DEFAULT 1.00 COMMENT '权重(0-1)',
    unit VARCHAR(20) COMMENT '计量单位',
    min_value DECIMAL(10,2) COMMENT '最小值',
    max_value DECIMAL(10,2) COMMENT '最大值',
    description VARCHAR(500) COMMENT '指标描述',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态',
    calculation_formula VARCHAR(500) COMMENT '计算公式',
    data_source VARCHAR(200) COMMENT '数据来源',
    responsible_dept VARCHAR(100) COMMENT '责任部门',
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '租户ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '乐观锁版本号',

    INDEX idx_dimension (dimension),
    INDEX idx_status (status),
    INDEX idx_tenant_id (tenant_id),
    CONSTRAINT fk_dimension FOREIGN KEY (dimension) REFERENCES dimension_config(dimension_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='指标定义表';

-- 指标数据表
CREATE TABLE IF NOT EXISTS indicator_data (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    system_id BIGINT NOT NULL COMMENT '系统ID',
    indicator_id BIGINT NOT NULL COMMENT '指标ID',
    period VARCHAR(20) NOT NULL COMMENT '周期(YYYY-MM)',
    actual_value DECIMAL(10,2) NOT NULL COMMENT '实际值',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态',
    data_source VARCHAR(200) COMMENT '数据来源',
    remarks VARCHAR(500) COMMENT '备注',
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '租户ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    version BIGINT DEFAULT 0 COMMENT '乐观锁版本号',

    UNIQUE KEY uk_system_indicator_period (system_id, indicator_id, period),
    INDEX idx_system_id (system_id),
    INDEX idx_indicator_id (indicator_id),
    INDEX idx_period (period),
    INDEX idx_tenant_id (tenant_id),
    CONSTRAINT fk_data_system FOREIGN KEY (system_id) REFERENCES systems(id) ON DELETE CASCADE,
    CONSTRAINT fk_data_indicator FOREIGN KEY (indicator_id) REFERENCES indicators(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='指标数据表';

-- 计算结果表
CREATE TABLE IF NOT EXISTS calculation_results (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    system_id BIGINT NOT NULL COMMENT '系统ID',
    indicator_id BIGINT NOT NULL COMMENT '指标ID',
    period VARCHAR(20) NOT NULL COMMENT '周期(YYYY-MM)',
    actual_value DECIMAL(10,2) COMMENT '实际值',
    normalized_score DECIMAL(5,2) COMMENT '归一化得分(0-100)',
    dimension_code VARCHAR(50) COMMENT '维度编码',
    weight DECIMAL(5,2) COMMENT '权重',
    calculation_time DATETIME COMMENT '计算时间',
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '租户ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

    UNIQUE KEY uk_calculation (system_id, indicator_id, period),
    INDEX idx_system_id (system_id),
    INDEX idx_period (period),
    INDEX idx_dimension_code (dimension_code),
    INDEX idx_tenant_id (tenant_id),
    CONSTRAINT fk_result_system FOREIGN KEY (system_id) REFERENCES systems(id) ON DELETE CASCADE,
    CONSTRAINT fk_result_indicator FOREIGN KEY (indicator_id) REFERENCES indicators(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='计算结果表';

-- 插入示例维度配置
INSERT INTO dimension_config (dimension_code, dimension_name, description, weight, sort_order, status, icon_class) VALUES
('SAFETY', '安全性', '系统安全稳定运行能力', 0.20, 1, 'ACTIVE', 'el-icon-lock'),
('STABILITY', '稳定性', '系统长期稳定无故障', 0.20, 2, 'ACTIVE', 'el-icon-odometer'),
('PRACTICALITY', '实用性', '功能实用满足业务需求', 0.20, 3, 'ACTIVE', 'el-icon-check'),
('USABILITY', '易用性', '用户界面友好易操作', 0.20, 4, 'ACTIVE', 'el-icon-user'),
('INTELLIGENCE', '智能性', '智能化自动化水平', 0.20, 5, 'ACTIVE', 'el-icon-cpu')
ON DUPLICATE KEY UPDATE updated_at = CURRENT_TIMESTAMP;

-- 插入示例指标（可选，实际通过管理界面动态配置）
INSERT INTO indicators (code, name, dimension, weight, unit, min_value, max_value, description, calculation_formula, data_source, responsible_dept) VALUES
('SAFETY-001', '系统可用率', 'SAFETY', 1.00, '%', 95.00, 100.00, '系统月度可用时间占比', 'actual_value', '监控数据', '运维部'),
('STABILITY-001', '故障次数', 'STABILITY', 1.00, '次', 0.00, 10.00, '月度故障发生次数', '10 - actual_value', '运维数据', '运维部'),
('PRACTICALITY-001', '功能完整度', 'PRACTICALITY', 1.00, '%', 80.00, 100.00, '功能完整性评估', 'actual_value', '用户调研', '业务部'),
('USABILITY-001', '用户满意度', 'USABILITY', 1.00, '分', 0.00, 10.00, '用户满意度评分', 'actual_value * 10', '问卷调查', '产品部'),
('INTELLIGENCE-001', '自动化率', 'INTELLIGENCE', 1.00, '%', 0.00, 100.00, '自动化处理比例', 'actual_value', '系统统计', '技术部')
ON DUPLICATE KEY UPDATE updated_at = CURRENT_TIMESTAMP;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    real_name VARCHAR(50) COMMENT '真实姓名',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态（ACTIVE-启用，LOCKED-锁定）',
    login_failed_count INT NOT NULL DEFAULT 0 COMMENT '登录失败次数',
    last_login_time DATETIME COMMENT '最后登录时间',
    lock_time DATETIME COMMENT '锁定时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    version BIGINT DEFAULT 0 COMMENT '乐观锁版本号',

    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_phone (phone),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 用户角色表
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role VARCHAR(50) NOT NULL COMMENT '角色',

    PRIMARY KEY (user_id, role),
    INDEX idx_user_id (user_id),
    INDEX idx_role (role),
    CONSTRAINT fk_user_role FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色表';

-- 插入默认管理员用户（密码：admin123）
-- 生产环境必须修改默认密码
INSERT INTO users (username, password, email, real_name, status, roles) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBaQnM4b4PPLNW', 'admin@example.com', '系统管理员', 'ACTIVE')
ON DUPLICATE KEY UPDATE updated_at = CURRENT_TIMESTAMP;

-- 插入普通用户（密码：user123）
INSERT INTO users (username, password, email, real_name, status, roles) VALUES
('user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBaQnM4b4PPLNW', 'user@example.com', '普通用户', 'ACTIVE')
ON DUPLICATE KEY UPDATE updated_at = CURRENT_TIMESTAMP;
