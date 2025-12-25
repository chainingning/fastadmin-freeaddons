package com.ruleengine.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;

/**
 * Rule Condition Entity
 * 
 * Represents a condition for a rule
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Data
@TableName("rule_engine_condition")
public class RuleCondition implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("rule_id")
    private Long ruleId;

    @TableField("field")
    private String field;

    @TableField("operator")
    private String operator;

    @TableField("value")
    private String value;

    @TableField("sort")
    private Integer sort;
}
