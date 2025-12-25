package com.ruleengine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruleengine.entity.Rule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Rule Mapper Interface
 * 
 * MyBatis mapper for Rule entity
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Mapper
public interface RuleMapper extends BaseMapper<Rule> {

    /**
     * Find all enabled rules
     * 
     * @return list of enabled rules
     */
    List<Rule> findAllEnabled();

    /**
     * Find rules by name pattern
     * 
     * @param namePattern name pattern to search
     * @return list of matching rules
     */
    List<Rule> findByNamePattern(@Param("namePattern") String namePattern);
}
