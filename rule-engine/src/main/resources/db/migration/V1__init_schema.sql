-- Rule Engine Database Schema
-- Version 1.0.0

-- Create rules table
CREATE TABLE IF NOT EXISTS rule_engine_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '规则ID',
    name VARCHAR(255) NOT NULL COMMENT '规则名称',
    description TEXT COMMENT '规则描述',
    enabled BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_rule_enabled (enabled),
    INDEX idx_rule_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='规则表';

-- Create conditions table
CREATE TABLE IF NOT EXISTS rule_engine_condition (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '条件ID',
    rule_id BIGINT NOT NULL COMMENT '规则ID',
    field VARCHAR(255) NOT NULL COMMENT '字段名',
    operator VARCHAR(50) NOT NULL COMMENT '操作符(=, !=, >, <, >=, <=, contains, regex)',
    value VARCHAR(500) COMMENT '条件值',
    sort INT DEFAULT 0 COMMENT '排序',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (rule_id) REFERENCES rule_engine_rule(id) ON DELETE CASCADE,
    INDEX idx_condition_rule_id (rule_id),
    INDEX idx_condition_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='规则条件表';

-- Create actions table
CREATE TABLE IF NOT EXISTS rule_engine_action (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '动作ID',
    rule_id BIGINT NOT NULL COMMENT '规则ID',
    action_type VARCHAR(50) NOT NULL COMMENT '动作类型(HTTP, SQL, SHELL, LOG)',
    config JSON COMMENT '动作配置JSON',
    sort INT DEFAULT 0 COMMENT '排序',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (rule_id) REFERENCES rule_engine_rule(id) ON DELETE CASCADE,
    INDEX idx_action_rule_id (rule_id),
    INDEX idx_action_type (action_type),
    INDEX idx_action_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='规则动作表';

-- Create events table
CREATE TABLE IF NOT EXISTS rule_engine_event (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '事件ID',
    event_name VARCHAR(255) NOT NULL COMMENT '事件名称',
    event_data JSON COMMENT '事件数据',
    rule_id BIGINT COMMENT '关联规则ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (rule_id) REFERENCES rule_engine_rule(id) ON DELETE SET NULL,
    INDEX idx_event_rule_id (rule_id),
    INDEX idx_event_name (event_name),
    INDEX idx_event_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='规则事件表';

-- Create event execution log table
CREATE TABLE IF NOT EXISTS event_execution_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    event_id BIGINT COMMENT '事件ID',
    rule_id BIGINT COMMENT '规则ID',
    status VARCHAR(50) COMMENT '执行状态(SUCCESS, FAILURE)',
    error_message TEXT COMMENT '错误信息',
    execution_time_ms INT COMMENT '执行耗时(毫秒)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (event_id) REFERENCES rule_engine_event(id) ON DELETE SET NULL,
    FOREIGN KEY (rule_id) REFERENCES rule_engine_rule(id) ON DELETE SET NULL,
    INDEX idx_log_event_id (event_id),
    INDEX idx_log_rule_id (rule_id),
    INDEX idx_log_status (status),
    INDEX idx_log_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='事件执行日志表';
