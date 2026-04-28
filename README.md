# SpelRuleEngine
Light-weight SpEL based rule engine.

# What it does
- **YAML-driven rules** under `audit.publish.rules` (name, expression, enabled).
- **`RuleEngine`**: compiles SpEL once at startup, evaluates with **ANY** (default) or **ALL** strategy.
- **`RuleProviderInitializer`**: runs after the context is wired; compiles each enabled `RuleProvider`.
- **`AuditRuleService`**: builds a context map and returns whether the event should go to the filtered topic.

## Requirements

- **JDK17** (toolchain in `build.gradle`). The app targets Java 17.
- **Gradle**: use the **Gradle Wrapper** when `gradlew` is present.

## Build and test

From the project root

```bash
./gradlew clean test
```

## Configuration
Rules live in `src/main/resources/application.yml`

```yaml
audit:
  publish:
    enabled: true
    rules:
      - name: "example"
        expression: "#entityType == 'Customer' && #id != null && #id.startsWith('WID')"
        enabled: true
```

Expressions use SpEL from spring https://docs.spring.io/spring-framework/reference/core/expressions.html

## Run the app

```bash
./gradlew bootRun
```