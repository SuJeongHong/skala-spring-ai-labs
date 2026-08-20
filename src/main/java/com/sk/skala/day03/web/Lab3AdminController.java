package com.sk.skala.day03.web;

import java.security.Principal;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sk.skala.day03.audit.AuditEvent;
import com.sk.skala.day03.audit.AuditLogService;
import com.sk.skala.day03.dto.RefundTicketView;
import com.sk.skala.day03.service.RefundService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/** 모델의 도구 목록과 분리된 사람 전용 승인·감사 API. */
@RestController
@RequestMapping("/lab3/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Day3 실습 · 관리자 승인")
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class Lab3AdminController {

    private final RefundService refunds;
    private final AuditLogService audit;

    public Lab3AdminController(RefundService refunds, AuditLogService audit) {
        this.refunds = refunds;
        this.audit = audit;
    }

    @GetMapping("/tickets/pending")
    @Operation(summary = "승인 대기 환불 티켓 조회")
    public List<RefundTicketView> pending() {
        return refunds.pending();
    }

    @PostMapping("/tickets/{ticketNo}/approve")
    @Operation(summary = "환불 티켓 승인", description = "모델이 호출할 수 없는 ADMIN 전용 경로")
    public RefundTicketView approve(@PathVariable String ticketNo, Principal principal) {
        RefundTicketView result = refunds.approve(ticketNo, principal.getName());
        audit.record(ticketNo, principal.getName(), "REFUND_DECISION", ticketNo, "APPROVED", "관리자 승인");
        return result;
    }

    @PostMapping("/tickets/{ticketNo}/reject")
    @Operation(summary = "환불 티켓 거절", description = "모델이 호출할 수 없는 ADMIN 전용 경로")
    public RefundTicketView reject(@PathVariable String ticketNo, Principal principal) {
        RefundTicketView result = refunds.reject(ticketNo, principal.getName());
        audit.record(ticketNo, principal.getName(), "REFUND_DECISION", ticketNo, "REJECTED", "관리자 거절");
        return result;
    }

    @GetMapping("/audit")
    @Operation(summary = "감사 로그 조회")
    public List<AuditEvent> audit(@RequestParam(required = false) String requestId) {
        return requestId == null || requestId.isBlank()
                ? audit.recent()
                : audit.findByRequestId(requestId);
    }
}
