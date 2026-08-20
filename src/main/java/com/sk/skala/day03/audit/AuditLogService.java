package com.sk.skala.day03.audit;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.sk.skala.day03.config.Lab3Properties;

/**
 * AI 답변과 도구 행동을 함께 남기는 실습용 감사 로그.
 *
 * <p>서버 로그와 메모리 목록에 동시에 기록한다. 운영에서는 이 저장 부분만 append-only
 * DB나 중앙 로그 시스템으로 교체한다. API 키는 입력받지 않으며 주민등록번호와 카드번호
 * 형태는 저장 전에 마스킹한다.
 */
@Service
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);
    private static final int MAX_EVENTS = 1_000;
    private static final Pattern RESIDENT_NUMBER = Pattern.compile("\\b\\d{6}-?[1-4]\\d{6}\\b");
    private static final Pattern CARD_NUMBER = Pattern.compile("\\b(?:\\d[ -]*?){13,19}\\b");

    private final Deque<AuditEvent> events = new ArrayDeque<>();
    private final Lab3Properties properties;

    public AuditLogService(Lab3Properties properties) {
        this.properties = properties;
    }

    public synchronized void record(
            String requestId,
            String userId,
            String action,
            String target,
            String result,
            String details
    ) {
        if (!properties.audit().enabled()) {
            return;
        }

        AuditEvent event = new AuditEvent(
                Instant.now(), safe(requestId), safe(userId), safe(action), safe(target), safe(result), mask(details));
        events.addLast(event);
        while (events.size() > MAX_EVENTS) {
            events.removeFirst();
        }

        log.info("[{}] user={} action={} target={} result={} details={}",
                event.requestId(), event.userId(), event.action(), event.target(), event.result(), event.details());
    }

    public synchronized List<AuditEvent> findByRequestId(String requestId) {
        return events.stream().filter(event -> event.requestId().equals(requestId)).toList();
    }

    public synchronized List<AuditEvent> recent() {
        return new ArrayList<>(events).reversed();
    }

    private String mask(String value) {
        String safe = safe(value);
        if (!properties.audit().maskSensitiveData()) {
            return safe;
        }
        safe = RESIDENT_NUMBER.matcher(safe).replaceAll("******-*******");
        return CARD_NUMBER.matcher(safe).replaceAll("****-****-****-****");
    }

    private String safe(String value) {
        return value == null ? "" : value.replaceAll("[\\r\\n]", " ").trim();
    }
}
