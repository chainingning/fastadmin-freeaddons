package com.ruleengine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruleengine.entity.EventLog;
import com.ruleengine.mapper.EventLogMapper;
import com.ruleengine.service.EventLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Event Log Service Implementation
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Service
public class EventLogServiceImpl implements EventLogService {

    private static final Logger logger = LoggerFactory.getLogger(EventLogServiceImpl.class);

    @Autowired
    private EventLogMapper eventLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EventLog createEventLog(EventLog log) {
        eventLogMapper.insert(log);
        logger.info("Created event log: id={}, status={}", log.getId(), log.getStatus());
        return log;
    }

    @Override
    public EventLog getEventLog(Long id) {
        return eventLogMapper.selectById(id);
    }

    @Override
    public List<EventLog> getLogsByEventId(Long eventId) {
        return eventLogMapper.findByEventId(eventId);
    }

    @Override
    public List<EventLog> getLogsByRuleId(Long ruleId) {
        return eventLogMapper.findByRuleId(ruleId);
    }

    @Override
    public List<EventLog> getLogsByStatus(String status) {
        return eventLogMapper.findByStatus(status);
    }

    @Override
    public List<EventLog> getLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return eventLogMapper.findByDateRange(startDate, endDate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteEventLog(Long id) {
        int deleted = eventLogMapper.deleteById(id);
        if (deleted > 0) {
            logger.info("Deleted event log: id={}", id);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteOldLogs(int days) {
        int deleted = eventLogMapper.deleteOldLogs(days);
        logger.info("Deleted {} old logs (older than {} days)", deleted, days);
        return deleted;
    }
}
