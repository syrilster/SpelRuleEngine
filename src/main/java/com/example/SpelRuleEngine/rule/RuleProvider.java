package com.example.SpelRuleEngine.rule;

import java.util.List;

public interface RuleProvider {

    boolean isEnabled();

    String getProviderName();

    /**
     * Provide the rules to be compiled.
     * Called once during application startup
     */
    List<RuleDefinition> getRuleDefinitions();

    void setCompiledRules(CompiledRuleSet ruleSet);
}
