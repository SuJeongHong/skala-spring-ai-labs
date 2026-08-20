package com.sk.skala.day03.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.skala.day01.repository.OrderRepository;
import com.sk.skala.day01.service.OrderNotFoundException;
import com.sk.skala.day03.domain.RefundTicket;
import com.sk.skala.day03.domain.RefundTicket.Status;
import com.sk.skala.day03.dto.RefundTicketView;
import com.sk.skala.day03.repository.RefundTicketRepository;

/** 환불 접수와 관리자 결정을 분리하는 애플리케이션 서비스. */
@Service
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class RefundService {

    private final OrderRepository orders;
    private final RefundTicketRepository tickets;

    public RefundService(OrderRepository orders, RefundTicketRepository tickets) {
        this.orders = orders;
        this.tickets = tickets;
    }

    /**
     * 모델이 호출하는 경로. 주문 소유권을 쿼리에서 확인한 뒤 PENDING만 저장한다.
     * 이 메서드에는 승인 로직이 없어 모델이 아무리 요구해도 실제 환불은 완료되지 않는다.
     */
    @Transactional
    public RefundTicketView request(String orderId, String reason, String userId) {
        orders.findByIdAndOwnerId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        if (tickets.existsByOrderIdAndUserIdAndStatus(orderId, userId, Status.PENDING)) {
            throw new IllegalStateException("이미 승인 대기 중인 환불 요청이 있습니다.");
        }

        String ticketNo = "RF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        RefundTicket ticket = new RefundTicket(ticketNo, orderId, userId, reason, Instant.now());
        return RefundTicketView.from(tickets.save(ticket));
    }

    @Transactional(readOnly = true)
    public List<RefundTicketView> pending() {
        return tickets.findByStatusOrderByRequestedAtAsc(Status.PENDING).stream()
                .map(RefundTicketView::from)
                .toList();
    }

    @Transactional
    public RefundTicketView approve(String ticketNo, String adminId) {
        RefundTicket ticket = find(ticketNo);
        ticket.approve(adminId, Instant.now());
        return RefundTicketView.from(ticket);
    }

    @Transactional
    public RefundTicketView reject(String ticketNo, String adminId) {
        RefundTicket ticket = find(ticketNo);
        ticket.reject(adminId, Instant.now());
        return RefundTicketView.from(ticket);
    }

    private RefundTicket find(String ticketNo) {
        return tickets.findById(ticketNo)
                .orElseThrow(() -> new IllegalArgumentException("환불 티켓을 찾을 수 없습니다."));
    }
}
