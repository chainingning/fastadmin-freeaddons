package com.ruleengine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruleengine.entity.RuleEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Rule Event Mapper Interface
 * 
 * MyBatis mapper for RuleEvent entity
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Mapper
public interface RuleEventMapper extends BaseMapper<RuleEvent> {

    /**
     * Find events by name
     * 
     * @param eventName event name
     * @return list of events
     */
    List<RuleEvent> findByEventName(@Param("eventName") String eventName);

    /**
     * Find events by rule ID
     * 
     * @param ruleId rule ID
     * @return list of events
     */
    List<RuleEvent> findByRuleId(@Param("ruleId") Long ruleId);

    /**
     * Delete events older than specified days
     * 
     * @param days number of days
     * @return number of deleted rows
     */
    int deleteOldEvents(@Param("days") int days);
}
