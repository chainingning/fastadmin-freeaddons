package com.ruleengine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruleengine.entity.RuleCondition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Rule Condition Mapper Interface
 * 
 * MyBatis mapper for RuleCondition entity
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Mapper
public interface RuleConditionMapper extends BaseMapper<RuleCondition> {

    /**
     * Find all conditions for a rule
     * 
     * @param ruleId rule ID
     * @return list of conditions ordered by sort
     */
    List<RuleCondition> findByRuleId(@Param("ruleId") Long ruleId);

    /**
     * Delete all conditions for a rule
     * 
     * @param ruleId rule ID
     * @return number of deleted rows
     */
    int deleteByRuleId(@Param("ruleId") Long ruleId);
}
