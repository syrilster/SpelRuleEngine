package com.example.SpelRuleEngine.service;

import com.example.SpelRuleEngine.config.AuditPublishRulesConfig;
import com.example.SpelRuleEngine.entity.AuditEvent;
import com.example.SpelRuleEngine.rule.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditRuleService implements RuleProvider {
    private static final String PROVIDER_NAME = "AuditRuleService";

    private final RuleEngine ruleEngine;
    private final AuditPublishRulesConfig rulesConfig;
    private CompiledRuleSet compiledRuleSet;

    @Override
    public boolean isEnabled() {
        return rulesConfig.isEnabled();
    }

    @Override
    public String getProviderName() {
        return PROVIDER_NAME;
    }

    @Override
    public List<RuleDefinition> getRuleDefinitions() {
        return rulesConfig.getRules().stream()
                .map(rule -> new RuleDefinition(
                        rule.getName(), rule.getExpression(), rule.isEnabled()
                )).collect(Collectors.toList());
    }

    @Override
    public void setCompiledRules(CompiledRuleSet ruleSet) {
        // RuleEngine calls this after compilation
        this.compiledRuleSet = ruleSet;
    }

    public boolean publishEventToFilteredTopic(AuditEvent auditEvent) {
        Map<String, Object> context = new HashMap<>();
        context.put("id", auditEvent.getAuditId());
        context.put("entityType", auditEvent.getEntityType());

        EvaluationResult result = ruleEngine.evaluate(compiledRuleSet, context);
        log.info("message=\"Rule engine evaluated\", id=\"{}\", ruleStatus=\"{}\", reason=\"{}\"",
                auditEvent.getAuditId(), result.passed() ? "PASSED" : "FAILED", result.reason());

        return result.passed();
    }
}
