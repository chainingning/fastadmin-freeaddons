package com.ruleengine.action.executor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruleengine.action.ActionExecutor;
import com.ruleengine.core.EventContext;
import com.ruleengine.exception.ActionExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Map;

/**
 * Shell Action Executor
 * 
 * Executes shell commands with security considerations
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class ShellActionExecutor implements ActionExecutor {

    private static final Logger logger = LoggerFactory.getLogger(ShellActionExecutor.class);
    
    private static final int COMMAND_TIMEOUT = 30000; // 30 seconds
    private static final long MAX_OUTPUT_SIZE = 1024 * 10; // 10KB
    
    private final ObjectMapper objectMapper;

    public ShellActionExecutor() {
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void execute(String config, EventContext context) throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, Object> configMap = objectMapper.readValue(config, Map.class);
        
        String command = (String) configMap.get("command");
        @SuppressWarnings("unchecked")
        Map<String, String> env = configMap.containsKey("env") ? 
                (Map<String, String>) configMap.get("env") : Map.of();
        String workingDir = (String) configMap.get("workingDir");
        
        if (command == null || command.isEmpty()) {
            throw new ActionExecutionException("Shell action requires 'command' parameter");
        }
        
        logger.info("Executing shell action: {}", command);
        
        try {
            ProcessBuilder processBuilder = new ProcessBuilder();
            
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                processBuilder.command("cmd.exe", "/c", command);
            } else {
                processBuilder.command("sh", "-c", command);
            }
            
            if (workingDir != null) {
                processBuilder.directory(new java.io.File(workingDir));
            }
            
            Map<String, String> environment = processBuilder.environment();
            environment.putAll(env);
            
            Process process = processBuilder.start();
            
            StringBuilder output = new StringBuilder();
            StringBuilder errorOutput = new StringBuilder();
            
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                    if (output.length() > MAX_OUTPUT_SIZE) {
                        break;
                    }
                }
            }
            
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    errorOutput.append(line).append("\n");
                }
            }
            
            boolean completed = process.waitFor(COMMAND_TIMEOUT, java.util.concurrent.TimeUnit.MILLISECONDS);
            
            if (!completed) {
                process.destroyForcibly();
                throw new ActionExecutionException("Command timed out");
            }
            
            int exitCode = process.exitValue();
            
            logger.info("Shell action completed: command={}, exitCode={}", command, exitCode);
            
            context.put("shell_exit_code", exitCode);
            context.put("shell_output", output.toString());
            context.put("shell_error", errorOutput.toString());
            
            if (exitCode != 0) {
                logger.warn("Shell command exited with non-zero code: {}", exitCode);
            }
            
        } catch (Exception e) {
            logger.error("Shell action failed: {}", command, e);
            throw new ActionExecutionException("Shell action failed: " + e.getMessage(), e);
        }
    }

    @Override
    public String getActionType() {
        return "SHELL";
    }
}
