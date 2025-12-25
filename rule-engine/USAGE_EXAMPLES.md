# Rule Engine Usage Examples

This document provides detailed examples of how to use the Rule Engine.

## Table of Contents

1. [Setup](#setup)
2. [Creating Rules](#creating-rules)
3. [Triggering Events](#triggering-events)
4. [Using the REST API](#using-the-rest-api)
5. [Condition Operators](#condition-operators)
6. [Action Types](#action-types)
7. [Advanced Examples](#advanced-examples)

## Setup

### 1. Database Setup

Create the MySQL database:

```sql
CREATE DATABASE rule_engine CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Run the migration scripts:

```bash
mysql -u root -p rule_engine < src/main/resources/db/migration/V1__init_schema.sql
mysql -u root -p rule_engine < src/main/resources/db/migration/V2__add_indexes.sql
```

### 2. Application Configuration

Copy `application.example.properties` to `application.properties` and update the database credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/rule_engine?...
spring.datasource.username=root
spring.datasource.password=your_password
```

## Creating Rules

### Example 1: Temperature Alert Rule

Create a rule that triggers when temperature exceeds 30°C:

```bash
curl -X POST http://localhost:8080/rule-engine/api/rules/with-details \
  -H "Content-Type: application/json" \
  -d '{
    "rule": {
      "name": "Temperature Alert",
      "description": "Alert when temperature exceeds 30°C",
      "enabled": true
    },
    "conditions": [
      {
        "field": "temperature",
        "operator": ">",
        "value": "30",
        "sort": 1
      }
    ],
    "actions": [
      {
        "actionType": "LOG",
        "config": "{\"message\": \"Temperature alert! Current: {temperature}\", \"level\": \"WARN\"}",
        "sort": 1
      }
    ]
  }'
```

### Example 2: Multi-Condition Rule

Create a rule with multiple conditions (AND logic):

```bash
curl -X POST http://localhost:8080/rule-engine/api/rules/with-details \
  -H "Content-Type: application/json" \
  -d '{
    "rule": {
      "name": "High Temperature & Low Humidity Alert",
      "description": "Alert when temp > 30 AND humidity < 30",
      "enabled": true
    },
    "conditions": [
      {
        "field": "temperature",
        "operator": ">",
        "value": "30",
        "sort": 1
      },
      {
        "field": "humidity",
        "operator": "<",
        "value": "30",
        "sort": 2
      }
    ],
    "actions": [
      {
        "actionType": "LOG",
        "config": "{\"message\": \"Critical: High temp and low humidity detected\", \"level\": \"ERROR\"}"
      }
    ]
  }'
```

### Example 3: HTTP Webhook Action

Create a rule that sends an HTTP request:

```bash
curl -X POST http://localhost:8080/rule-engine/api/rules/with-details \
  -H "Content-Type: application/json" \
  -d '{
    "rule": {
      "name": "Send Alert Webhook",
      "description": "Send webhook on alert condition",
      "enabled": true
    },
    "conditions": [
      {
        "field": "status",
        "operator": "=",
        "value": "critical",
        "sort": 1
      }
    ],
    "actions": [
      {
        "actionType": "HTTP",
        "config": "{
          \"url\": \"https://hooks.slack.com/services/YOUR/WEBHOOK/URL\",
          \"method\": \"POST\",
          \"headers\": {
            \"Content-Type\": \"application/json\"
          },
          \"body\": {
            \"text\": \"Critical alert: {message}\"
          }
        }",
        "sort": 1
      }
    ]
  }'
```

## Triggering Events

### Example 1: Simple Event Trigger

Trigger a temperature update event:

```bash
curl -X POST http://localhost:8080/rule-engine/api/events/trigger \
  -H "Content-Type: application/json" \
  -d '{
    "name": "temperature_update",
    "data": {
      "temperature": 35,
      "humidity": 60,
      "device_id": "sensor_001"
    },
    "source": "iot_device"
  }'
```

### Example 2: Event with Correlation ID

Trigger an event with correlation ID for tracking:

```bash
curl -X POST http://localhost:8080/rule-engine/api/events/trigger \
  -H "Content-Type: application/json" \
  -d '{
    "name": "temperature_update",
    "data": {
      "temperature": 40,
      "device_id": "sensor_002"
    },
    "correlationId": "req-12345678"
  }'
```

## Using the REST API

### Get All Rules

```bash
curl http://localhost:8080/rule-engine/api/rules
```

### Get Rule by ID

```bash
curl http://localhost:8080/rule-engine/api/rules/1
```

### Get Enabled Rules with Details

```bash
curl http://localhost:8080/rule-engine/api/rules/enabled/details
```

### Update Rule

```bash
curl -X PUT http://localhost:8080/rule-engine/api/rules/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Rule Name",
    "description": "Updated description",
    "enabled": true
  }'
```

### Disable Rule

```bash
curl -X POST http://localhost:8080/rule-engine/api/rules/1/disable
```

### Enable Rule

```bash
curl -X POST http://localhost:8080/rule-engine/api/rules/1/enable
```

### Delete Rule

```bash
curl -X DELETE http://localhost:8080/rule-engine/api/rules/1
```

### Execute a Specific Rule

```bash
curl -X POST http://localhost:8080/rule-engine/api/rules/1/execute \
  -H "Content-Type: application/json" \
  -d '{
    "temperature": 35,
    "device_id": "sensor_001"
  }'
```

### Health Check

```bash
curl http://localhost:8080/rule-engine/api/health
```

## Condition Operators

The rule engine supports the following condition operators:

| Operator | Description | Example |
|----------|-------------|---------|
| `=` | Equal | `{"field": "status", "operator": "=", "value": "active"}` |
| `!=` | Not Equal | `{"field": "status", "operator": "!=", "value": "inactive"}` |
| `>` | Greater Than | `{"field": "temperature", "operator": ">", "value": "30"}` |
| `<` | Less Than | `{"field": "temperature", "operator": "<", "value": "30"}` |
| `>=` | Greater Than or Equal | `{"field": "count", "operator": ">=", "value": "10"}` |
| `<=` | Less Than or Equal | `{"field": "count", "operator": "<=", "value": "100"}` |
| `contains` | Contains substring | `{"field": "message", "operator": "contains", "value": "error"}` |
| `regex` | Regular expression match | `{"field": "email", "operator": "regex", "value": "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$"}` |

## Action Types

### LOG Action

Writes a log message with specified level:

```json
{
  "actionType": "LOG",
  "config": {
    "message": "Alert: Temperature is {temperature}",
    "level": "WARN"
  }
}
```

Log levels: `DEBUG`, `INFO`, `WARN`, `ERROR`

### HTTP Action

Sends an HTTP request to a specified URL:

```json
{
  "actionType": "HTTP",
  "config": {
    "url": "https://api.example.com/alert",
    "method": "POST",
    "headers": {
      "Authorization": "Bearer token123",
      "Content-Type": "application/json"
    },
    "body": {
      "alert_type": "temperature",
      "value": "{temperature}",
      "device_id": "{device_id}"
    },
    "params": {
      "priority": "high"
    }
  }
}
```

### SQL Action

Executes a SQL query:

```json
{
  "actionType": "SQL",
  "config": {
    "sql": "INSERT INTO alerts (device_id, value, created_at) VALUES (:device_id, :temperature, NOW())",
    "params": {
      "device_id": "{device_id}",
      "temperature": "{temperature}"
    }
  }
}
```

### SHELL Action

Executes a shell command:

```json
{
  "actionType": "SHELL",
  "config": {
    "command": "echo 'Alert: {temperature}' >> /var/log/rule-engine/alerts.log",
    "workingDir": "/tmp",
    "env": {
      "ALERT_LEVEL": "high"
    }
  }
}
```

## Advanced Examples

### Example: IoT Device Monitoring System

```bash
# Create temperature monitoring rule
curl -X POST http://localhost:8080/rule-engine/api/rules/with-details \
  -H "Content-Type: application/json" \
  -d '{
    "rule": {
      "name": "IoT Temperature Monitor",
      "description": "Monitor IoT device temperatures",
      "enabled": true
    },
    "conditions": [
      {
        "field": "temperature",
        "operator": ">",
        "value": "50",
        "sort": 1
      },
      {
        "field": "device_type",
        "operator": "=",
        "value": "sensor",
        "sort": 2
      }
    ],
    "actions": [
      {
        "actionType": "LOG",
        "config": "{\"message\": \"High temperature: {temperature} from device {device_id}\", \"level\": \"WARN\"}",
        "sort": 1
      },
      {
        "actionType": "HTTP",
        "config": "{\"url\": \"https://alert-system.com/api/alerts\", \"method\": \"POST\", \"body\": {\"device_id\": \"{device_id}\", \"temperature\": \"{temperature}\"}}",
        "sort": 2
      }
    ]
  }'

# Trigger event
curl -X POST http://localhost:8080/rule-engine/api/events/trigger \
  -H "Content-Type: application/json" \
  -d '{
    "name": "sensor_reading",
    "data": {
      "temperature": 55,
      "device_id": "sensor-123",
      "device_type": "sensor"
    }
  }'
```

### Example: Email Validation Rule

```bash
curl -X POST http://localhost:8080/rule-engine/api/rules/with-details \
  -H "Content-Type: application/json" \
  -d '{
    "rule": {
      "name": "Valid Email Check",
      "description": "Check if email format is valid",
      "enabled": true
    },
    "conditions": [
      {
        "field": "email",
        "operator": "regex",
        "value": "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$",
        "sort": 1
      }
    ],
    "actions": [
      {
        "actionType": "LOG",
        "config": "{\"message\": \"Valid email: {email}\", \"level\": \"INFO\"}"
      }
    ]
  }'
```

### Example: Rule Chain Execution

```bash
# Create first rule
curl -X POST http://localhost:8080/rule-engine/api/rules/with-details \
  -H "Content-Type: application/json" \
  -d '{
    "rule": {
      "name": "Rule 1 - Initial Check",
      "enabled": true
    },
    "conditions": [{
      "field": "value",
      "operator": ">",
      "value": "10"
    }],
    "actions": [{
      "actionType": "LOG",
      "config": "{\"message\": \"Rule 1 passed\"}"
    }]
  }'

# Create second rule
curl -X POST http://localhost:8080/rule-engine/api/rules/with-details \
  -H "Content-Type: application/json" \
  -d '{
    "rule": {
      "name": "Rule 2 - Secondary Check",
      "enabled": true
    },
    "conditions": [{
      "field": "value",
      "operator": "<",
      "value": "50"
    }],
    "actions": [{
      "actionType": "LOG",
      "config": "{\"message\": \"Rule 2 passed\"}"
    }]
  }'

# Trigger event that will match both rules
curl -X POST http://localhost:8080/rule-engine/api/events/trigger \
  -H "Content-Type: application/json" \
  -d '{
    "name": "chain_test",
    "data": {
      "value": 25
    }
  }'
```

## Building and Running

### Build the project

```bash
mvn clean package
```

### Run the application

```bash
mvn spring-boot:run
```

Or run the JAR:

```bash
java -jar target/rule-engine-1.0.0.jar
```

### Run with specific profile

```bash
java -jar target/rule-engine-1.0.0.jar --spring.profiles.active=prod
```

## Testing

Run all tests:

```bash
mvn test
```

Run specific test:

```bash
mvn test -Dtest=ConditionFactoryTest
```

## Notes

1. All conditions within a rule are evaluated with AND logic
2. Actions are executed in the order defined by the `sort` field
3. Event placeholders like `{temperature}` are replaced with actual event data values
4. HTTP action supports GET, POST, PUT, DELETE methods
5. SQL action uses parameterized queries to prevent SQL injection
6. Shell action has a 30-second timeout limit
