package com.sk.skala.day03.domain;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * 사람이 승인하기 전까지 실제 환불을 실행하지 않는 승인 게이트 도메인.
 *
 * <p>모델이 사용하는 도구는 생성자만 호출해 항상 PENDING 티켓을 만든다.
 * APPROVED와 REJECTED 전이는 관리자 서비스에서 이 객체의 메서드로만 수행한다.
 * {@link Version}은 두 관리자가 동시에 같은 티켓을 처리하는 중복 승인을 막는다.
 */
@Entity
@Table(name = "refund_tickets")
public class RefundTicket {

    @Id
    private String ticketNo;

    @Column(nullable = false)
    private String orderId;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false, length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(nullable = false)
    private Instant requestedAt;

    private Instant decidedAt;

    private String decidedBy;

    @Version
    private long version;

    protected RefundTicket() {
        // JPA 전용
    }

    public RefundTicket(String ticketNo, String orderId, String userId, String reason, Instant requestedAt) {
        this.ticketNo = requireText(ticketNo, "티켓 번호");
        this.orderId = requireText(orderId, "주문번호");
        this.userId = requireText(userId, "사용자 ID");
        this.reason = requireText(reason, "환불 사유");
        this.requestedAt = requestedAt;
        this.status = Status.PENDING;
    }

    public void approve(String adminId, Instant decidedAt) {
        decide(Status.APPROVED, adminId, decidedAt);
    }

    public void reject(String adminId, Instant decidedAt) {
        decide(Status.REJECTED, adminId, decidedAt);
    }

    private void decide(Status next, String adminId, Instant at) {
        if (status != Status.PENDING) {
            throw new IllegalStateException("이미 처리된 환불 티켓입니다: " + ticketNo);
        }
        this.status = next;
        this.decidedBy = requireText(adminId, "관리자 ID");
        this.decidedAt = at;
    }

    private String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + "가 필요합니다.");
        }
        return value.trim();
    }

    public enum Status {
        PENDING,
        APPROVED,
        REJECTED
    }

    public String getTicketNo() { return ticketNo; }
    public String getOrderId() { return orderId; }
    public String getUserId() { return userId; }
    public String getReason() { return reason; }
    public Status getStatus() { return status; }
    public Instant getRequestedAt() { return requestedAt; }
    public Instant getDecidedAt() { return decidedAt; }
    public String getDecidedBy() { return decidedBy; }
}
