package com.example.SpelRuleEngine;

import com.example.SpelRuleEngine.entity.AuditEvent;
import com.example.SpelRuleEngine.rule.RuleEngine;
import com.example.SpelRuleEngine.service.AuditRuleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = {Application.class})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class AuditRuleServiceTest {
    @Autowired
    private AuditRuleService auditRuleService;

    @Autowired
    private RuleEngine ruleEngine;

    @Test
    void shouldRouteToDefaultTopicWhenIdNotWid() {
        AuditEvent auditEvent = AuditEvent.builder()
                .auditId(UUID.randomUUID().toString())
                .entityType("Customer")
                .build();

        boolean result = auditRuleService.publishEventToFilteredTopic(auditEvent);

        assertFalse(result);
    }

    @Test
    void shouldRouteEntityCustomerToFilteredTopicWhenIdStartsWithWid() {
        AuditEvent auditEvent = AuditEvent.builder()
                .auditId("WID" + UUID.randomUUID().toString())
                .entityType("Customer")
                .build();

        boolean result = auditRuleService.publishEventToFilteredTopic(auditEvent);

        assertTrue(result);
    }

    @Test
    void shouldRouteEntityCustomerRelToFilteredTopicWhenIdStartsWithWid() {
        AuditEvent auditEvent = AuditEvent.builder()
                .auditId("WID" + UUID.randomUUID().toString())
                .entityType("CustomerRelationship")
                .build();

        boolean result = auditRuleService.publishEventToFilteredTopic(auditEvent);

        assertTrue(result);
    }
}
