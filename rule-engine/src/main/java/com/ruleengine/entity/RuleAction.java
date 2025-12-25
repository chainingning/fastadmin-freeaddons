package com.ruleengine.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;

/**
 * Rule Action Entity
 * 
 * Represents an action to be executed when a rule matches
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Data
@TableName("rule_engine_action")
public class RuleAction implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("rule_id")
    private Long ruleId;

    @TableField("action_type")
    private String actionType;

    @TableField("config")
    private String config;

    @TableField("sort")
    private Integer sort;
}
