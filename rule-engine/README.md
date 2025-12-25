# Rule Engine

A flexible and extensible rule engine based on Spring Boot, MyBatis and MySQL, inspired by ThingsBoard's rule engine design.

## Features

- **Design Patterns**: Singleton, Factory, Strategy, Observer, Command, Chain of Responsibility
- **Flexible Rule Definition**: Support for multiple condition types and action executors
- **Event-Driven**: Asynchronous event processing with observer pattern
- **MyBatis Integration**: Full MyBatis support for data persistence
- **Extensible**: Easy to add new condition evaluators and action executors
- **Rule Chains**: Support for chaining multiple rules with context passing

## Technology Stack

- Java 11+
- Spring Boot 2.7.18
- MyBatis 2.3.1
- MyBatis-Plus 3.5.5
- MySQL 8.0+
- Maven

## Quick Start

### 1. Database Setup

Create a MySQL database:

```sql
CREATE DATABASE rule_engine CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Run the migration scripts in `src/main/resources/db/migration/`:
- V1__init_schema.sql
- V2__add_indexes.sql

### 2. Configure Application

Update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/rule_engine
spring.datasource.username=root
spring.datasource.password=your_password
```

### 3. Build and Run

```bash
mvn clean install
mvn spring-boot:run
```

## Project Structure

```
rule-engine/
├── src/main/java/com/ruleengine/
│   ├── config/              # Configuration classes
│   ├── entity/              # Database entities
│   ├── mapper/              # MyBatis mappers
│   ├── dao/                 # Data access objects
│   ├── core/                # Core engine classes
│   ├── condition/           # Condition evaluation system
│   ├── action/              # Action execution system
│   ├── event/               # Event system
│   ├── command/             # Command pattern implementation
│   ├── service/             # Business services
│   ├── exception/           # Custom exceptions
│   └── util/                # Utility classes
```

## Design Patterns

### 1. Singleton Pattern - RuleEngineManager
Global unique rule engine manager with Spring Bean singleton.

### 2. Factory Pattern - ConditionFactory & ActionFactory
Dynamic creation of condition evaluators and action executors.

### 3. Strategy Pattern - ConditionEvaluator & ActionExecutor
Different strategies for condition evaluation and action execution.

### 4. Observer Pattern - EventDispatcher & EventListener
Event-driven architecture with multiple observers.

### 5. Command Pattern - Command & CommandExecutor
Encapsulate rule execution as command objects.

### 6. Chain of Responsibility - RuleChain
Support for chaining multiple rules with context passing.

## Usage Example

### Create a Rule

```java
Rule rule = new Rule();
rule.setName("Temperature Alert");
rule.setDescription("Alert when temperature exceeds 30°C");
rule.setEnabled(true);

// Add condition
RuleCondition condition = new RuleCondition();
condition.setField("temperature");
condition.setOperator(">");
condition.setValue("30");

// Add action
RuleAction action = new RuleAction();
action.setActionType("LOG");
action.setConfig("{\"message\": \"Temperature exceeds threshold!\"}");

ruleService.createRule(rule);
```

### Execute Rule Engine

```java
// Create event
Event event = new Event();
event.setName("temperature_update");
event.setData(Map.of("temperature", 35, "device_id", "sensor_001"));

// Execute rule engine
ExecutionResult result = ruleEngineManager.processEvent(event);
```

## Condition Operators

- `=` - Equal
- `!=` - Not Equal
- `>` - Greater Than
- `<` - Less Than
- `>=` - Greater Than or Equal
- `<=` - Less Than or Equal
- `contains` - Contains
- `regex` - Regular Expression Match

## Action Types

- `HTTP` - Execute HTTP request
- `SQL` - Execute SQL query
- `SHELL` - Execute shell command
- `LOG` - Write log message

## API Endpoints

- `POST /api/rules` - Create rule
- `GET /api/rules/{id}` - Get rule by id
- `PUT /api/rules/{id}` - Update rule
- `DELETE /api/rules/{id}` - Delete rule
- `POST /api/rules/{id}/execute` - Execute rule
- `POST /api/events/trigger` - Trigger event

## Testing

Run unit tests:

```bash
mvn test
```

Run integration tests:

```bash
mvn verify
```

## License

MIT License
