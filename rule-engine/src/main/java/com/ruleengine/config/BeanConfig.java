package com.ruleengine.config;

import com.ruleengine.action.ActionFactory;
import com.ruleengine.action.ActionExecutor;
import com.ruleengine.action.executor.*;
import com.ruleengine.condition.ConditionEvaluator;
import com.ruleengine.condition.ConditionFactory;
import com.ruleengine.condition.evaluator.*;
import com.ruleengine.core.RuleEngineManager;
import com.ruleengine.event.EventDispatcher;
import com.ruleengine.event.EventObserver;
import com.ruleengine.event.listener.RuleEventListener;
import com.ruleengine.service.RuleExecutionService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Bean Configuration
 * 
 * Configures and wires all Spring beans for the rule engine
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Configuration
public class BeanConfig {

    @Bean
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(200);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("rule-engine-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    @Bean
    public Map<String, ConditionEvaluator> conditionEvaluators() {
        Map<String, ConditionEvaluator> evaluators = new HashMap<>();
        evaluators.put("=", new EqualEvaluator());
        evaluators.put("!=", new NotEqualEvaluator());
        evaluators.put(">", new GreaterEvaluator());
        evaluators.put("<", new LessEvaluator());
        evaluators.put(">=", new GreaterEqualEvaluator());
        evaluators.put("<=", new LessEqualEvaluator());
        evaluators.put("contains", new ContainsEvaluator());
        evaluators.put("regex", new RegexEvaluator());
        return evaluators;
    }

    @Bean
    public ConditionFactory conditionFactory(Map<String, ConditionEvaluator> conditionEvaluators) {
        return new ConditionFactory(conditionEvaluators);
    }

    @Bean
    public Map<String, ActionExecutor> actionExecutors() {
        Map<String, ActionExecutor> executors = new HashMap<>();
        executors.put("HTTP", new HttpActionExecutor());
        executors.put("SQL", new SqlActionExecutor());
        executors.put("SHELL", new ShellActionExecutor());
        executors.put("LOG", new LogActionExecutor());
        return executors;
    }

    @Bean
    public ActionFactory actionFactory(Map<String, ActionExecutor> actionExecutors) {
        return new ActionFactory(actionExecutors);
    }

    @Bean
    public EventDispatcher eventDispatcher(Executor taskExecutor) {
        return new EventDispatcher(taskExecutor);
    }

    @Bean
    public EventObserver eventObserver(EventDispatcher eventDispatcher) {
        return new EventObserver(eventDispatcher);
    }

    @Bean
    public RuleEventListener ruleEventListener() {
        return new RuleEventListener();
    }

    @Bean
    public RuleEngineManager ruleEngineManager(
            ConditionFactory conditionFactory,
            ActionFactory actionFactory,
            EventDispatcher eventDispatcher,
            RuleExecutionService ruleExecutionService) {
        return RuleEngineManager.getInstance(conditionFactory, actionFactory, eventDispatcher, ruleExecutionService);
    }
}
