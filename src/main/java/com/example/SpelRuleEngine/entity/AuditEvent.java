package com.example.SpelRuleEngine.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@Builder
public class AuditEvent {
    private String entityType;
    private String auditId;
}
