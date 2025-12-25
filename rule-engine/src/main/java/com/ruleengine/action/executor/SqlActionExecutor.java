package com.ruleengine.action.executor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruleengine.action.ActionExecutor;
import com.ruleengine.core.EventContext;
import com.ruleengine.exception.ActionExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

/**
 * SQL Action Executor
 * 
 * Executes SQL queries with parameterized values to prevent SQL injection
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class SqlActionExecutor implements ActionExecutor {

    private static final Logger logger = LoggerFactory.getLogger(SqlActionExecutor.class);
    
    private JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private DataSource dataSource;

    public SqlActionExecutor() {
        this.objectMapper = new ObjectMapper();
    }

    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public void execute(String config, EventContext context) throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, Object> configMap = objectMapper.readValue(config, Map.class);
        
        String sql = (String) configMap.get("sql");
        @SuppressWarnings("unchecked")
        Map<String, Object> params = configMap.containsKey("params") ? 
                (Map<String, Object>) configMap.get("params") : Map.of();
        
        if (sql == null || sql.isEmpty()) {
            throw new ActionExecutionException("SQL action requires 'sql' parameter");
        }
        
        logger.info("Executing SQL action: {}", sql);
        
        if (jdbcTemplate == null) {
            throw new ActionExecutionException("DataSource not configured for SQL executor");
        }
        
        try {
            String sqlType = sql.trim().split("\\s+")[0].toUpperCase();
            
            if (sqlType.equals("SELECT")) {
                List<Map<String, Object>> results = jdbcTemplate.queryForList(
                        buildParameterizedSql(sql, params), 
                        params.values().toArray()
                );
                
                logger.info("SQL SELECT completed: {} rows", results.size());
                context.put("sql_results", results);
                
            } else {
                int affectedRows = jdbcTemplate.update(
                        buildParameterizedSql(sql, params), 
                        params.values().toArray()
                );
                
                logger.info("SQL {} completed: {} affected rows", sqlType, affectedRows);
                context.put("sql_affected_rows", affectedRows);
            }
            
        } catch (Exception e) {
            logger.error("SQL action failed: {}", sql, e);
            throw new ActionExecutionException("SQL action failed: " + e.getMessage(), e);
        }
    }

    /**
     * Build parameterized SQL
     * 
     * @param sql the SQL template
     * @param params the parameters
     * @return parameterized SQL
     */
    private String buildParameterizedSql(String sql, Map<String, Object> params) {
        String result = sql;
        
        for (String param : params.keySet()) {
            result = result.replace(":" + param, "?");
        }
        
        return result;
    }

    @Override
    public String getActionType() {
        return "SQL";
    }
}
