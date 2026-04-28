package com.example.SpelRuleEngine.rule;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RuleProviderInitializer {
    private static final Logger log = LoggerFactory.getLogger(RuleProviderInitializer.class);

    private final List<RuleProvider> ruleProviders;
    private final RuleEngine ruleEngine;

    @PostConstruct
    public void initializeAllProviders() {
        log.info("message=\"Rule Engine auto-initializing providers\", providerCount=\"{}\"", ruleProviders.size());

        if (ruleProviders.isEmpty()) {
            log.warn("message=\"No RuleProvider beans found for initialization\"");
            return;
        }

        int successCount = 0;
        for (RuleProvider provider : ruleProviders) {
            String providerName = provider.getProviderName();

            // Check if provider is enabled
            if (!provider.isEnabled()) {
                log.info("message=\"Rule provider is disabled\", providerName=\"{}\", action=\"SKIPPED\"", providerName);
                continue;
            }

            try {
                log.info("message=\"Initializing rule provider\", providerName=\"{}\"", providerName);
                List<RuleDefinition> definitions = provider.getRuleDefinitions();
                CompiledRuleSet ruleSet = ruleEngine.compile(definitions);

                //Give compiled rules back to the provider
                provider.setCompiledRules(ruleSet);
                log.info("message=\"Rule provider initialized\", providerName=\"{}\", ruleCount=\"{}\"",
                        providerName, definitions.size());
                successCount++;
            } catch (IllegalStateException e) {
                log.error("message=\"Rule provider initialized failed\", providerName=\"{}\"",
                        providerName);
                log.error("message=\"Application startup aborted\", reason=\"invalid rules\"");

                //Fail-fast: abort startup if any provider has invalid rules
                throw new IllegalStateException("RuleProvider '" + providerName + "' initialization failed: " + e.getMessage(), e);
            }
            log.info("message=\"Rule Engine initialization complete\", successCount=\"{}\"", successCount);
        }
    }
}
