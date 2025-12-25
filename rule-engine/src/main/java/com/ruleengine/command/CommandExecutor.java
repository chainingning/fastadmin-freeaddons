package com.ruleengine.command;

import com.ruleengine.core.Event;
import com.ruleengine.core.RuleEngineManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * Command Executor
 * 
 * Executes commands with support for batching and delay
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class CommandExecutor {

    private static final Logger logger = LoggerFactory.getLogger(CommandExecutor.class);
    
    private final RuleEngineManager ruleEngineManager;
    private final ExecutorService executorService;
    private final BlockingQueue<Command> commandQueue;

    public CommandExecutor(RuleEngineManager ruleEngineManager, int poolSize) {
        this.ruleEngineManager = ruleEngineManager;
        this.executorService = Executors.newFixedThreadPool(poolSize);
        this.commandQueue = new LinkedBlockingQueue<>();
        
        startQueueProcessor();
        logger.info("CommandExecutor initialized with pool size: {}", poolSize);
    }

    /**
     * Execute a command synchronously
     * 
     * @param command the command to execute
     * @return command result
     */
    public CommandResult execute(Command command) {
        logger.debug("Executing command: {}", command.getCommandType());
        
        try {
            return command.execute();
        } catch (Exception e) {
            logger.error("Command execution failed: {}", command.getCommandType(), e);
            return CommandResult.failure("Command execution failed: " + e.getMessage());
        }
    }

    /**
     * Execute a command asynchronously
     * 
     * @param command the command to execute
     * @return future for the result
     */
    public Future<CommandResult> executeAsync(Command command) {
        logger.debug("Executing command asynchronously: {}", command.getCommandType());
        
        return executorService.submit(() -> {
            try {
                return command.execute();
            } catch (Exception e) {
                logger.error("Async command execution failed: {}", command.getCommandType(), e);
                return CommandResult.failure("Command execution failed: " + e.getMessage());
            }
        });
    }

    /**
     * Execute a command with delay
     * 
     * @param command the command to execute
     * @param delayMs delay in milliseconds
     * @return future for the result
     */
    public ScheduledFuture<CommandResult> executeDelayed(Command command, long delayMs) {
        logger.debug("Scheduling command execution with delay: {} ms", delayMs);
        
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        return scheduler.schedule(() -> {
            try {
                return command.execute();
            } catch (Exception e) {
                logger.error("Delayed command execution failed: {}", command.getCommandType(), e);
                return CommandResult.failure("Command execution failed: " + e.getMessage());
            }
        }, delayMs, TimeUnit.MILLISECONDS);
    }

    /**
     * Queue a command for later execution
     * 
     * @param command the command to queue
     */
    public void queueCommand(Command command) {
        logger.debug("Queueing command: {}", command.getCommandType());
        commandQueue.add(command);
    }

    /**
     * Execute multiple commands in batch
     * 
     * @param commands the commands to execute
     * @return list of results
     */
    public List<CommandResult> executeBatch(List<Command> commands) {
        logger.debug("Executing batch of {} commands", commands.size());
        
        List<CommandResult> results = new ArrayList<>();
        List<Future<CommandResult>> futures = new ArrayList<>();
        
        for (Command command : commands) {
            futures.add(executeAsync(command));
        }
        
        for (Future<CommandResult> future : futures) {
            try {
                results.add(future.get(30, TimeUnit.SECONDS));
            } catch (Exception e) {
                logger.error("Error getting command result", e);
                results.add(CommandResult.failure("Error getting command result: " + e.getMessage()));
            }
        }
        
        return results;
    }

    /**
     * Create a rule execute command
     * 
     * @param event the event
     * @return rule execute command
     */
    public Command createRuleExecuteCommand(Event event) {
        return new RuleExecuteCommand(event, ruleEngineManager);
    }

    /**
     * Start the queue processor
     */
    private void startQueueProcessor() {
        executorService.submit(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Command command = commandQueue.take();
                    logger.debug("Processing queued command: {}", command.getCommandType());
                    execute(command);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.info("Queue processor interrupted");
                    break;
                } catch (Exception e) {
                    logger.error("Error processing queued command", e);
                }
            }
        });
    }

    /**
     * Shutdown the executor
     */
    public void shutdown() {
        logger.info("Shutting down CommandExecutor");
        
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
