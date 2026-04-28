package com.example.SpelRuleEngine.rule;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class RuleEngine {
    private static final Logger log = LoggerFactory.getLogger(RuleEngine.class);
    private final ExpressionParser parser = new SpelExpressionParser();

    public CompiledRuleSet compile(List<RuleDefinition> rules) {
        List<CompiledRule> compiledRules = new ArrayList<>();
        int enabledCount = 0;
        int disabledCount = 0;

        for (RuleDefinition rule : rules) {
            if (!rule.enabled()) {
                disabledCount++;
                log.info("message=\"Rule skipped (disabled)\", ruleName=\"{}\", status=\"DISABLED\"", rule.name());
                continue;
            }

            try {
                Expression compiled = parser.parseExpression(rule.expression());
                compiledRules.add(new CompiledRule(rule.name(), rule.expression(), compiled, true));

                enabledCount++;
                log.info("message=\"Rule compiled\", ruleName=\"{}\", status=\"ENABLED\"", rule.name());
            } catch (Exception e) {
                log.error("message=\"Rule has invalid SPEL expression\", ruleName=\"{}\", error=\"{}\"", rule.name(), e.getMessage());
                throw new IllegalStateException(String.format("Invalid rule '%s': %s", rule.name(), e.getMessage()));
            }
        }

        log.info("message=\"Compiled rule set\", enabledCount=\"{}\", disabledCount=\"{}\"", enabledCount, disabledCount);
        return new CompiledRuleSet(compiledRules, enabledCount > 0);
    }

    /**
     * Evaluates rules using default ANY strategy (at least one rule must pass),
     * Validates that ruleset is properly initialized.
     *
     * @param ruleSet compiled rule set (must not be null)
     * @param context Variables to make available to SPEL expressions
     * @return Evaluation result
     */
    public EvaluationResult evaluate(CompiledRuleSet ruleSet, Map<String, Object> context) {
        return evaluate(ruleSet, context, EvaluationStrategy.ANY);
    }

    public EvaluationResult evaluate(CompiledRuleSet ruleSet, Map<String, Object> context, EvaluationStrategy strategy) {
        if (ruleSet == null) {
            log.info("message=\"Rule set not initialized. Rules are likely disabled. Returning failed result.\", " +
                    "strategy=\"{}\"", strategy);
            return EvaluationResult.fail("Rules not initialized (disabled or not compiled)",
                    null, strategy, 0, 0);
        }

        return switch (strategy) {
            case ANY -> evaluateAny(ruleSet, context);
            case ALL -> evaluateAll(ruleSet, context);
        };
    }

    private EvaluationResult evaluateAny(CompiledRuleSet ruleSet, Map<String, Object> context) {
        if (ruleSet.compiledRules().isEmpty()) {
            return EvaluationResult.fail("No rules configured", null, EvaluationStrategy.ANY, 0, 0);
        }

        StandardEvaluationContext evaluationContext = createEvaluationContext(context);
        int rulesEvaluated = 0;
        int enabledCount = countEnabledRules(ruleSet);

        for (CompiledRule rule : ruleSet.compiledRules()) {
            rulesEvaluated++;

            try {
                Boolean result = rule.expression().getValue(evaluationContext, Boolean.class);

                if (Boolean.TRUE.equals(result)) {
                    int remaining = enabledCount - rulesEvaluated;
                    log.info("message=\"Rule evaluation passed\", ruleName=\"{}\", strategy=\"ANY\", " +
                            "shortCircuit=\"true\", remainingRules=\"{}\"", rule.name(), remaining);

                    return EvaluationResult.pass("Rule '" + rule.name() + "' passed", rule.name(),
                            EvaluationStrategy.ANY, rulesEvaluated, enabledCount);
                }
            } catch (Exception e) {
                log.error("message=\"Rule evaluation error\", ruleName=\"{}\", error=\"{}\", status=\"FAILED\"",
                        rule.name(), e.getMessage());
            }
        }

        log.info("message=\"All rules failed\", rulesEvaluated=\"{}\", strategy=\"ANY\"", rulesEvaluated);
        return EvaluationResult.fail("All " + rulesEvaluated + " rules failed", "",
                EvaluationStrategy.ANY, rulesEvaluated, enabledCount);
    }

    private EvaluationResult evaluateAll(CompiledRuleSet ruleSet, Map<String, Object> context) {
        if (ruleSet.compiledRules().isEmpty()) {
            return EvaluationResult.fail("No rules configured", null, EvaluationStrategy.ALL, 0, 0);
        }

        StandardEvaluationContext evaluationContext = createEvaluationContext(context);
        int rulesEvaluated = 0;
        int enabledCount = countEnabledRules(ruleSet);

        for (CompiledRule rule : ruleSet.compiledRules()) {
            rulesEvaluated++;

            try {
                Boolean result = rule.expression().getValue(evaluationContext, Boolean.class);

                if (!Boolean.TRUE.equals(result)) {
                    log.info("message=\"Rule evaluation failed\", ruleName=\"{}\", strategy=\"ALL\", " +
                            "shortCircuit=\"true\"", rule.name());

                    return EvaluationResult.fail("Rule '" + rule.name() + "' failed", rule.name(),
                            EvaluationStrategy.ALL, rulesEvaluated, enabledCount);
                }
            } catch (Exception e) {
                log.error("message=\"Rule evaluation error\", ruleName=\"{}\", error=\"{}\", status=\"FAILED\"",
                        rule.name(), e.getMessage());
                return EvaluationResult.fail("Rule '" + rule.name() + "' evaluation error", rule.name(),
                        EvaluationStrategy.ALL, rulesEvaluated, enabledCount);
            }
        }

        log.info("message=\"All rules passed\", rulesEvaluated=\"{}\", strategy=\"ALL\"", rulesEvaluated);
        return EvaluationResult.pass("All '" + rulesEvaluated + "' rules passed", "",
                EvaluationStrategy.ALL, rulesEvaluated, enabledCount);
    }

    private StandardEvaluationContext createEvaluationContext(Map<String, Object> variables) {
        StandardEvaluationContext context = new StandardEvaluationContext();
        if (variables != null) {
            variables.forEach(context::setVariable);
        }
        return context;
    }

    private int countEnabledRules(CompiledRuleSet ruleSet) {
        return (int) ruleSet.compiledRules().stream()
                .filter(CompiledRule::enabled)
                .count();
    }
}
