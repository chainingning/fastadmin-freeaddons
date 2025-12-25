package com.ruleengine.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Rule Event Entity
 * 
 * Represents an event that can trigger rules
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Data
@TableName("rule_engine_event")
public class RuleEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("event_name")
    private String eventName;

    @TableField("event_data")
    private String eventData;

    @TableField("rule_id")
    private Long ruleId;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
