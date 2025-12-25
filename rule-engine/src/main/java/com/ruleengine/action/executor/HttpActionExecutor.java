package com.ruleengine.action.executor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruleengine.action.ActionExecutor;
import com.ruleengine.core.EventContext;
import com.ruleengine.exception.ActionExecutionException;
import com.ruleengine.util.HttpUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * HTTP Action Executor
 * 
 * Executes HTTP requests (GET/POST) with support for headers and parameters
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class HttpActionExecutor implements ActionExecutor {

    private static final Logger logger = LoggerFactory.getLogger(HttpActionExecutor.class);
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public HttpActionExecutor() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void execute(String config, EventContext context) throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, Object> configMap = objectMapper.readValue(config, Map.class);
        
        String url = resolvePlaceholders((String) configMap.get("url"), context);
        String method = configMap.containsKey("method") ? 
                ((String) configMap.get("method")).toUpperCase() : "POST";
        
        @SuppressWarnings("unchecked")
        Map<String, String> headers = configMap.containsKey("headers") ? 
                (Map<String, String>) configMap.get("headers") : new HashMap<>();
        
        Map<String, Object> body = null;
        if (configMap.containsKey("body")) {
            body = resolveBodyPlaceholders(configMap.get("body"), context);
        }
        
        @SuppressWarnings("unchecked")
        Map<String, String> params = configMap.containsKey("params") ? 
                (Map<String, String>) configMap.get("params") : new HashMap<>();
        params = resolveMapPlaceholders(params, context);
        
        logger.info("Executing HTTP action: {} {}", method, url);
        
        try {
            HttpEntity<?> requestEntity = buildRequestEntity(headers, body);
            
            String fullUrl = HttpUtils.buildUrlWithParams(url, params);
            
            ResponseEntity<String> response = restTemplate.exchange(
                    fullUrl,
                    HttpMethod.valueOf(method),
                    requestEntity,
                    String.class
            );
            
            logger.info("HTTP action completed: status={}, url={}", 
                    response.getStatusCodeValue(), url);
            
            context.put("http_response_status", response.getStatusCodeValue());
            context.put("http_response_body", response.getBody());
            
        } catch (Exception e) {
            logger.error("HTTP action failed: {} {}", method, url, e);
            throw new ActionExecutionException("HTTP action failed: " + e.getMessage(), e);
        }
    }

    /**
     * Resolve placeholders in URL
     * 
     * @param url the URL template
     * @param context the event context
     * @return resolved URL
     */
    private String resolvePlaceholders(String url, EventContext context) {
        if (url == null) {
            return null;
        }
        
        String resolved = url;
        for (String key : context.getContextData().keySet()) {
            String placeholder = "{" + key + "}";
            if (resolved.contains(placeholder)) {
                resolved = resolved.replace(placeholder, 
                        String.valueOf(context.getContextData().get(key)));
            }
        }
        
        return resolved;
    }

    /**
     * Resolve placeholders in body
     * 
     * @param body the body object
     * @param context the event context
     * @return resolved body
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> resolveBodyPlaceholders(Object body, EventContext context) {
        if (body instanceof Map) {
            Map<String, Object> bodyMap = (Map<String, Object>) body;
            return resolveMapPlaceholders(bodyMap, context);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("data", body);
        return result;
    }

    /**
     * Resolve placeholders in map
     * 
     * @param map the map to resolve
     * @param context the event context
     * @return resolved map
     */
    private Map<String, Object> resolveMapPlaceholders(Map<String, Object> map, EventContext context) {
        Map<String, Object> resolved = new HashMap<>();
        
        map.forEach((key, value) -> {
            if (value instanceof String) {
                resolved.put(key, resolvePlaceholders((String) value, context));
            } else {
                resolved.put(key, value);
            }
        });
        
        return resolved;
    }

    /**
     * Build HTTP request entity
     * 
     * @param headers the headers
     * @param body the body
     * @return HTTP entity
     */
    private HttpEntity<?> buildRequestEntity(Map<String, String> headers, Map<String, Object> body) {
        HttpHeaders httpHeaders = new HttpHeaders();
        
        if (headers != null) {
            headers.forEach(httpHeaders::set);
        }
        
        if (body != null) {
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            return new HttpEntity<>(body, httpHeaders);
        }
        
        return new HttpEntity<>(httpHeaders);
    }

    @Override
    public String getActionType() {
        return "HTTP";
    }
}
