package com.ruleengine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruleengine.entity.EventLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Event Log Mapper Interface
 * 
 * MyBatis mapper for EventLog entity
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Mapper
public interface EventLogMapper extends BaseMapper<EventLog> {

    /**
     * Find logs by event ID
     * 
     * @param eventId event ID
     * @return list of logs
     */
    List<EventLog> findByEventId(@Param("eventId") Long eventId);

    /**
     * Find logs by rule ID
     * 
     * @param ruleId rule ID
     * @return list of logs
     */
    List<EventLog> findByRuleId(@Param("ruleId") Long ruleId);

    /**
     * Find logs by status
     * 
     * @param status status (SUCCESS, FAILURE)
     * @return list of logs
     */
    List<EventLog> findByStatus(@Param("status") String status);

    /**
     * Find logs by date range
     * 
     * @param startDate start date
     * @param endDate end date
     * @return list of logs
     */
    List<EventLog> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                                    @Param("endDate") LocalDateTime endDate);

    /**
     * Delete logs older than specified days
     * 
     * @param days number of days
     * @return number of deleted rows
     */
    int deleteOldLogs(@Param("days") int days);
}
