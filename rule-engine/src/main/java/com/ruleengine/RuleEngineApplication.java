package com.ruleengine;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Rule Engine Application Entry Point
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableAsync
@MapperScan("com.ruleengine.mapper")
public class RuleEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(RuleEngineApplication.class, args);
    }
}
