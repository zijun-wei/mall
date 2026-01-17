-- 创建数据库
CREATE DATABASE IF NOT EXISTS billing_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE billing_db;

-- 计费记录表
CREATE TABLE IF NOT EXISTS billing_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    order_id VARCHAR(64) NOT NULL COMMENT '订单ID',
    billing_type VARCHAR(32) NOT NULL COMMENT '计费类型（ORDER-订单计费, RECHARGE-充值, REFUND-退款）',
    amount DECIMAL(10, 2) NOT NULL COMMENT '计费金额',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '计费状态（SUCCESS-成功, FAILED-失败, PENDING-待处理）',
    description VARCHAR(512) COMMENT '计费描述',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_order_id (order_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计费记录表';

-- 计费规则表
CREATE TABLE IF NOT EXISTS billing_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    rule_name VARCHAR(128) NOT NULL COMMENT '规则名称',
    rule_type VARCHAR(32) NOT NULL COMMENT '规则类型（FIXED-固定金额, PERCENTAGE-百分比, TIERED-阶梯计费）',
    rule_value DECIMAL(10, 4) NOT NULL COMMENT '计费值（固定金额或百分比）',
    min_amount DECIMAL(10, 2) COMMENT '最小金额',
    max_amount DECIMAL(10, 2) COMMENT '最大金额',
    enabled INT NOT NULL DEFAULT 1 COMMENT '是否启用（1-启用, 0-禁用）',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_rule_type (rule_type),
    INDEX idx_enabled (enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计费规则表';

-- 插入示例数据
INSERT INTO billing_rule (rule_name, rule_type, rule_value, min_amount, max_amount, enabled) VALUES
('订单计费-5%手续费', 'ORDER', 5.0000, 0.01, 1000.00, 1),
('充值计费-无手续费', 'RECHARGE', 0.0000, NULL, NULL, 1),
('退款计费-2%手续费', 'REFUND', 2.0000, 0.01, 500.00, 1);
