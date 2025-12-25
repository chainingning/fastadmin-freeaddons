package com.ruleengine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruleengine.entity.RuleEvent;
import com.ruleengine.mapper.RuleEventMapper;
import com.ruleengine.service.EventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Event Service Implementation
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Service
public class EventServiceImpl implements EventService {

    private static final Logger logger = LoggerFactory.getLogger(EventServiceImpl.class);

    @Autowired
    private RuleEventMapper ruleEventMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RuleEvent createEvent(RuleEvent event) {
        ruleEventMapper.insert(event);
        logger.info("Created event: id={}, name={}", event.getId(), event.getEventName());
        return event;
    }

    @Override
    public RuleEvent getEvent(Long id) {
        return ruleEventMapper.selectById(id);
    }

    @Override
    public List<RuleEvent> getEventsByName(String eventName) {
        return ruleEventMapper.findByEventName(eventName);
    }

    @Override
    public List<RuleEvent> getEventsByRuleId(Long ruleId) {
        return ruleEventMapper.findByRuleId(ruleId);
    }

    @Override
    public List<RuleEvent> getEventsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return ruleEventMapper.selectList(
                new LambdaQueryWrapper<RuleEvent>()
                        .between(RuleEvent::getCreatedAt, startDate, endDate)
                        .orderByDesc(RuleEvent::getCreatedAt)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteEvent(Long id) {
        int deleted = ruleEventMapper.deleteById(id);
        if (deleted > 0) {
            logger.info("Deleted event: id={}", id);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteOldEvents(int days) {
        int deleted = ruleEventMapper.deleteOldEvents(days);
        logger.info("Deleted {} old events (older than {} days)", deleted, days);
        return deleted;
    }
}
