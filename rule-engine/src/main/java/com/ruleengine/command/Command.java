package com.ruleengine.command;

/**
 * Command Interface (Command Pattern)
 * 
 * Defines the contract for command objects
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public interface Command {

    /**
     * Execute the command
     * 
     * @return command result
     * @throws Exception if execution fails
     */
    CommandResult execute() throws Exception;

    /**
     * Undo the command (optional)
     * 
     * @return undo result
     * @throws Exception if undo fails
     */
    default CommandResult undo() throws Exception {
        throw new UnsupportedOperationException("Undo not supported for this command");
    }

    /**
     * Check if command can be undone
     * 
     * @return true if undo is supported
     */
    default boolean canUndo() {
        return false;
    }

    /**
     * Get command type
     * 
     * @return command type
     */
    String getCommandType();

    /**
     * Command Result class
     */
    class CommandResult {
        private boolean success;
        private String message;
        private Object data;
        private long executionTimeMs;

        public CommandResult() {
            this.executionTimeMs = System.currentTimeMillis();
        }

        public CommandResult(boolean success, String message) {
            this(success, message, null);
        }

        public CommandResult(boolean success, String message, Object data) {
            this.success = success;
            this.message = message;
            this.data = data;
            this.executionTimeMs = System.currentTimeMillis();
        }

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public Object getData() {
            return data;
        }

        public void setData(Object data) {
            this.data = data;
        }

        public long getExecutionTimeMs() {
            return executionTimeMs;
        }

        public void setExecutionTimeMs(long executionTimeMs) {
            this.executionTimeMs = executionTimeMs;
        }

        public static CommandResult success(String message) {
            return new CommandResult(true, message);
        }

        public static CommandResult success(String message, Object data) {
            return new CommandResult(true, message, data);
        }

        public static CommandResult failure(String message) {
            return new CommandResult(false, message);
        }
    }
}
