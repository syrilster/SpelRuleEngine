package com.example.SpelRuleEngine.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "audit.publish")
@Data
public class AuditPublishRulesConfig {
    private boolean enabled = true;

    private List<AuditRule> rules = new ArrayList<>();

    @Data
    public static class AuditRule {
        private String name;
        private String expression;
        private boolean enabled = true;
    }
}
