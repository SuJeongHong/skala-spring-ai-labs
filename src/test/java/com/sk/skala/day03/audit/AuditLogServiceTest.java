package com.sk.skala.day03.audit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.sk.skala.day03.config.Lab3Properties;

/** 개인정보가 감사 로그 원문으로 남지 않는지 확인한다. */
class AuditLogServiceTest {

    @Test
    void masksSensitiveIdentifiersAndKeepsTraceId() {
        Lab3Properties properties = mock(Lab3Properties.class);
        Lab3Properties.Audit auditProperties = mock(Lab3Properties.Audit.class);
        when(properties.audit()).thenReturn(auditProperties);
        when(auditProperties.enabled()).thenReturn(true);
        when(auditProperties.maskSensitiveData()).thenReturn(true);
        AuditLogService audit = new AuditLogService(properties);

        audit.record("request-1", "user1", "CHAT_REQUEST", "s1", "RECEIVED",
                "주민번호 900101-1234567 카드 1234-5678-9012-3456");

        assertThat(audit.findByRequestId("request-1")).singleElement().satisfies(event -> {
            assertThat(event.requestId()).isEqualTo("request-1");
            assertThat(event.details()).doesNotContain("900101", "1234-5678-9012-3456");
        });
    }
}
