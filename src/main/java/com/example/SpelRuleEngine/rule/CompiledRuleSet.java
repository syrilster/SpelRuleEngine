package com.example.SpelRuleEngine.rule;

import java.util.List;

public record CompiledRuleSet(List<CompiledRule> compiledRules, boolean hasEnabledRules) {
    public CompiledRuleSet {
        compiledRules = List.copyOf(compiledRules);
    }
}