-- Additional Indexes for Rule Engine Database
-- Version 2.0.0

-- Add composite index for event execution log queries
CREATE INDEX idx_log_rule_status ON event_execution_log(rule_id, status);

-- Add composite index for event date range queries
CREATE INDEX idx_event_date_range ON rule_engine_event(created_at, event_name);

-- Add composite index for rule condition queries
CREATE INDEX idx_condition_field_operator ON rule_engine_condition(field, operator);

-- Add composite index for rule action type queries
CREATE INDEX idx_action_rule_type ON rule_engine_action(rule_id, action_type);

-- Add index for rule name searches
CREATE INDEX idx_rule_name ON rule_engine_rule(name);

-- Add composite index for rule enabled and created time
CREATE INDEX idx_rule_enabled_created ON rule_engine_rule(enabled, created_at);
