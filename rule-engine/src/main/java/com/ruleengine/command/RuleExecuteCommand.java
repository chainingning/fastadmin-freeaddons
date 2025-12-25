package com.ruleengine.command;

import com.ruleengine.core.Event;
import com.ruleengine.core.EventContext;
import com.ruleengine.core.RuleEngineManager;

/**
 * Rule Execute Command
 * 
 * Encapsulates rule execution as a command object
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class RuleExecuteCommand implements Command {

    private final Event event;
    private final RuleEngineManager ruleEngineManager;
    private CommandResult result;

    public RuleExecuteCommand(Event event, RuleEngineManager ruleEngineManager) {
        this.event = event;
        this.ruleEngineManager = ruleEngineManager;
    }

    @Override
    public CommandResult execute() throws Exception {
        long startTime = System.currentTimeMillis();
        
        try {
            RuleEngineManager.ExecutionResult engineResult = ruleEngineManager.processEvent(event);
            
            CommandResult result = new CommandResult();
            result.setSuccess(engineResult.isSuccess());
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            
            if (engineResult.isSuccess()) {
                result.setMessage("Rule executed successfully");
                result.setData(engineResult);
            } else {
                result.setMessage("Rule execution failed: " + engineResult.getErrorMessage());
            }
            
            this.result = result;
            return result;
            
        } catch (Exception e) {
            CommandResult result = new CommandResult();
            result.setSuccess(false);
            result.setMessage("Rule execution error: " + e.getMessage());
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            this.result = result;
            return result;
        }
    }

    @Override
    public String getCommandType() {
        return "RULE_EXECUTE";
    }

    public Event getEvent() {
        return event;
    }

    public CommandResult getResult() {
        return result;
    }
}
