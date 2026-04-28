package com.example.SpelRuleEngine.rule;

public record EvaluationResult(boolean passed, String reason, String matchedRuleName,
                               EvaluationStrategy strategy, int rulesEvaluated, int totalEnabledRules) {
    public static EvaluationResult pass(String reason, String ruleName, EvaluationStrategy strategy,
                                        int evaluated, int total){
        return new EvaluationResult(true, reason, ruleName, strategy, evaluated, total);
    }

    public static EvaluationResult fail(String reason, String ruleName, EvaluationStrategy strategy,
                                        int evaluated, int total){
        return new EvaluationResult(false, reason, ruleName, strategy, evaluated, total);
    }
}
