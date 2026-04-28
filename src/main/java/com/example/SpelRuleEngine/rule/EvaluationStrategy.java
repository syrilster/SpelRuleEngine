package com.example.SpelRuleEngine.rule;

public enum EvaluationStrategy {
    /**
     * ANY: At least one rule must pass (OR logic, short-circuit on first pass).
     * DEFAULT - Most common for routing/classification
     */
    ANY,
    /**
     * ALL: All rules must pass (AND logic, short-circuit on first fail).
     * Use for validation/eligibility checks
     */
    ALL,
}
