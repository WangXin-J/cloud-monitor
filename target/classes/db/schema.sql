-- 云监控系统数据库脚本
-- 数据库: cloud_monitor

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS cloud_monitor CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE cloud_monitor;

-- 系统指标表
CREATE TABLE IF NOT EXISTS system_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cpu_usage DOUBLE NOT NULL COMMENT 'CPU使用率(%)',
    memory_usage DOUBLE NOT NULL COMMENT '内存使用率(%)',
    memory_total DOUBLE NOT NULL COMMENT '总内存(GB)',
    memory_used DOUBLE NOT NULL COMMENT '已用内存(GB)',
    memory_free DOUBLE NOT NULL COMMENT '空闲内存(GB)',
    process_count INT NOT NULL COMMENT '进程数',
    thread_count INT NOT NULL COMMENT '线程数',
    load_average DOUBLE NOT NULL COMMENT '负载平均值',
    timestamp DATETIME NOT NULL COMMENT '时间戳',
    INDEX idx_timestamp (timestamp),
    INDEX idx_cpu_usage (cpu_usage),
    INDEX idx_memory_usage (memory_usage)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统指标表';

-- 磁盘指标表
CREATE TABLE IF NOT EXISTS disk_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    filesystem VARCHAR(50) NOT NULL COMMENT '文件系统',
    size_gb DOUBLE NOT NULL COMMENT '总容量(GB)',
    used_gb DOUBLE NOT NULL COMMENT '已用容量(GB)',
    available_gb DOUBLE NOT NULL COMMENT '可用容量(GB)',
    usage_percent DOUBLE NOT NULL COMMENT '使用率(%)',
    mount_point VARCHAR(100) NOT NULL COMMENT '挂载点',
    timestamp DATETIME NOT NULL COMMENT '时间戳',
    INDEX idx_timestamp (timestamp),
    INDEX idx_mount_point (mount_point),
    INDEX idx_usage_percent (usage_percent)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='磁盘指标表';

-- 网络指标表
CREATE TABLE IF NOT EXISTS network_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    interface_name VARCHAR(20) NOT NULL COMMENT '网络接口名称',
    rx_bytes DOUBLE NOT NULL COMMENT '接收字节数',
    tx_bytes DOUBLE NOT NULL COMMENT '发送字节数',
    rx_packets DOUBLE NOT NULL COMMENT '接收包数',
    tx_packets DOUBLE NOT NULL COMMENT '发送包数',
    rx_errors DOUBLE NOT NULL COMMENT '接收错误数',
    tx_errors DOUBLE NOT NULL COMMENT '发送错误数',
    rx_drop DOUBLE NOT NULL COMMENT '接收丢包数',
    tx_drop DOUBLE NOT NULL COMMENT '发送丢包数',
    timestamp DATETIME NOT NULL COMMENT '时间戳',
    INDEX idx_timestamp (timestamp),
    INDEX idx_interface_name (interface_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='网络指标表';

-- 告警配置表
CREATE TABLE IF NOT EXISTS alert_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    metric_type VARCHAR(20) NOT NULL COMMENT '指标类型(CPU, MEMORY, DISK, NETWORK)',
    threshold DOUBLE NOT NULL COMMENT '阈值',
    operator VARCHAR(10) NOT NULL COMMENT '操作符(>, <, >=, <=, ==)',
    alert_level VARCHAR(20) NOT NULL COMMENT '告警级别(LOW, MEDIUM, HIGH, CRITICAL)',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    description VARCHAR(200) COMMENT '描述',
    email_recipients VARCHAR(500) COMMENT '邮件接收人',
    wechat_recipients VARCHAR(500) COMMENT '微信接收人',
    created_time DATETIME NOT NULL COMMENT '创建时间',
    updated_time DATETIME NOT NULL COMMENT '更新时间',
    INDEX idx_metric_type (metric_type),
    INDEX idx_alert_level (alert_level),
    INDEX idx_enabled (enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='告警配置表';

-- 告警历史表
CREATE TABLE IF NOT EXISTS alert_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    alert_config_id BIGINT NOT NULL COMMENT '告警配置ID',
    metric_type VARCHAR(20) NOT NULL COMMENT '指标类型',
    threshold DOUBLE NOT NULL COMMENT '阈值',
    actual_value DOUBLE NOT NULL COMMENT '实际值',
    alert_level VARCHAR(20) NOT NULL COMMENT '告警级别',
    message TEXT COMMENT '告警消息',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态(ACTIVE, RESOLVED)',
    created_time DATETIME NOT NULL COMMENT '创建时间',
    resolved_time DATETIME COMMENT '解决时间',
    INDEX idx_alert_config_id (alert_config_id),
    INDEX idx_metric_type (metric_type),
    INDEX idx_alert_level (alert_level),
    INDEX idx_status (status),
    INDEX idx_created_time (created_time),
    FOREIGN KEY (alert_config_id) REFERENCES alert_config(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='告警历史表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(50) NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(500) COMMENT '配置值',
    description VARCHAR(200) COMMENT '描述',
    created_time DATETIME NOT NULL COMMENT '创建时间',
    updated_time DATETIME NOT NULL COMMENT '更新时间',
    INDEX idx_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 插入默认配置
INSERT INTO system_config (config_key, config_value, description, created_time, updated_time) VALUES
('collect_interval', '5', '数据采集间隔(秒)', NOW(), NOW()),
('store_interval', '60', '数据存储间隔(秒)', NOW(), NOW()),
('alert_interval', '30', '告警检查间隔(秒)', NOW(), NOW()),
('data_retention_days', '30', '数据保留天数', NOW(), NOW()),
('alert_retention_days', '90', '告警记录保留天数', NOW(), NOW());

-- 插入默认告警配置
INSERT INTO alert_config (metric_type, threshold, operator, alert_level, enabled, description, email_recipients, wechat_recipients, created_time, updated_time) VALUES
('CPU', 80.0, '>', 'HIGH', TRUE, 'CPU使用率超过80%', 'admin@example.com', '', NOW(), NOW()),
('CPU', 90.0, '>', 'CRITICAL', TRUE, 'CPU使用率超过90%', 'admin@example.com', '', NOW(), NOW()),
('MEMORY', 85.0, '>', 'HIGH', TRUE, '内存使用率超过85%', 'admin@example.com', '', NOW(), NOW()),
('MEMORY', 95.0, '>', 'CRITICAL', TRUE, '内存使用率超过95%', 'admin@example.com', '', NOW(), NOW()),
('DISK', 85.0, '>', 'HIGH', TRUE, '磁盘使用率超过85%', 'admin@example.com', '', NOW(), NOW()),
('DISK', 95.0, '>', 'CRITICAL', TRUE, '磁盘使用率超过95%', 'admin@example.com', '', NOW(), NOW());

-- 创建视图：最新系统指标
CREATE OR REPLACE VIEW latest_system_metrics AS
SELECT * FROM system_metrics
WHERE id = (SELECT MAX(id) FROM system_metrics);

-- 创建视图：最新磁盘指标
CREATE OR REPLACE VIEW latest_disk_metrics AS
SELECT d1.* FROM disk_metrics d1
INNER JOIN (
    SELECT mount_point, MAX(timestamp) as max_timestamp
    FROM disk_metrics
    GROUP BY mount_point
) d2 ON d1.mount_point = d2.mount_point AND d1.timestamp = d2.max_timestamp;

-- 创建视图：最新网络指标
CREATE OR REPLACE VIEW latest_network_metrics AS
SELECT n1.* FROM network_metrics n1
INNER JOIN (
    SELECT interface_name, MAX(timestamp) as max_timestamp
    FROM network_metrics
    GROUP BY interface_name
) n2 ON n1.interface_name = n2.interface_name AND n1.timestamp = n2.max_timestamp;

-- 创建视图：活跃告警
CREATE OR REPLACE VIEW active_alerts AS
SELECT ah.*, ac.metric_type, ac.threshold, ac.alert_level, ac.description
FROM alert_history ah
JOIN alert_config ac ON ah.alert_config_id = ac.id
WHERE ah.status = 'ACTIVE'
ORDER BY ah.created_time DESC;

-- 创建索引优化查询性能
CREATE INDEX idx_system_metrics_time_range ON system_metrics(timestamp, cpu_usage, memory_usage);
CREATE INDEX idx_disk_metrics_time_range ON disk_metrics(timestamp, mount_point, usage_percent);
CREATE INDEX idx_network_metrics_time_range ON network_metrics(timestamp, interface_name);
CREATE INDEX idx_alert_history_time_range ON alert_history(created_time, status, alert_level);