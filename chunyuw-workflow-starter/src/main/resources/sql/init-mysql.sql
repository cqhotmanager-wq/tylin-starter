-- Flowable MySQL 数据库初始化脚本
-- 创建数据库和用户

-- 创建数据库
CREATE
DATABASE IF NOT EXISTS flowable DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建用户（可选，如果使用 root 用户则跳过）
-- CREATE USER 'flowable'@'localhost' IDENTIFIED BY 'flowable123';
-- GRANT ALL PRIVILEGES ON flowable.* TO 'flowable'@'localhost';
-- FLUSH PRIVILEGES;

-- 使用数据库
USE
flowable;

-- 注意：Flowable 会自动创建所需的表，无需手动创建
-- 当设置 database-schema-update: true 时，Flowable 会在启动时自动创建所有必要的表
