package com.ruleengine.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Rule Entity
 * 
 * Represents a rule definition in database
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Data
@TableName("rule_engine_rule")
public class Rule implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("name")
    private String name;

    @TableField("description")
    private String description;

    @TableField("enabled")
    private Boolean enabled;

    @TableField(exist = false)
    private List<RuleCondition> conditions;

    @TableField(exist = false)
    private List<RuleAction> actions;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    public List<RuleCondition> getConditions() {
        if (conditions == null) {
            conditions = new ArrayList<>();
        }
        return conditions;
    }

    public List<RuleAction> getActions() {
        if (actions == null) {
            actions = new ArrayList<>();
        }
        return actions;
    }
}
