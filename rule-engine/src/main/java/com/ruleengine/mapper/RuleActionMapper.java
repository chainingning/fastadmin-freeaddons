package com.ruleengine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruleengine.entity.RuleAction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Rule Action Mapper Interface
 * 
 * MyBatis mapper for RuleAction entity
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Mapper
public interface RuleActionMapper extends BaseMapper<RuleAction> {

    /**
     * Find all actions for a rule
     * 
     * @param ruleId rule ID
     * @return list of actions ordered by sort
     */
    List<RuleAction> findByRuleId(@Param("ruleId") Long ruleId);

    /**
     * Delete all actions for a rule
     * 
     * @param ruleId rule ID
     * @return number of deleted rows
     */
    int deleteByRuleId(@Param("ruleId") Long ruleId);
}
