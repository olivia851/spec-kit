-- 数据库初始化脚本
-- 系统"好不好"评价指标体系

-- 创建数据库
CREATE DATABASE IF NOT EXISTS evaluation_system
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE evaluation_system;

-- 显示创建结果
SHOW CREATE DATABASE evaluation_system;
