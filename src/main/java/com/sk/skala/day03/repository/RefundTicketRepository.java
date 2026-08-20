package com.sk.skala.day03.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sk.skala.day03.domain.RefundTicket;
import com.sk.skala.day03.domain.RefundTicket.Status;

/** 환불 승인 티켓 저장소. */
public interface RefundTicketRepository extends JpaRepository<RefundTicket, String> {
    List<RefundTicket> findByStatusOrderByRequestedAtAsc(Status status);

    boolean existsByOrderIdAndUserIdAndStatus(String orderId, String userId, Status status);
}
