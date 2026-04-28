package com.example.SpelRuleEngine.rule;

import org.springframework.expression.Expression;

public record CompiledRule(String name, String expressionString, Expression expression, boolean enabled) {
}
