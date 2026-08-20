package com.sk.skala.day03.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sk.skala.day01.domain.Order;
import com.sk.skala.day01.domain.Order.OrderStatus;
import com.sk.skala.day01.repository.OrderRepository;
import com.sk.skala.day01.service.OrderNotFoundException;
import com.sk.skala.day03.domain.RefundTicket;
import com.sk.skala.day03.dto.RefundTicketView.Status;
import com.sk.skala.day03.repository.RefundTicketRepository;

/** 접수와 승인이 분리되고 타인 주문이 티켓으로 저장되지 않는지 검증한다. */
@ExtendWith(MockitoExtension.class)
class RefundServiceTest {

    @Mock OrderRepository orders;
    @Mock RefundTicketRepository tickets;

    private RefundService refunds;

    @BeforeEach
    void setUp() {
        refunds = new RefundService(orders, tickets);
    }

    @Test
    void requestCreatesPendingTicketOnlyForOwnedOrder() {
        Order order = order("12345", "user1");
        when(orders.findByIdAndOwnerId("12345", "user1")).thenReturn(Optional.of(order));
        when(tickets.save(any(RefundTicket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = refunds.request("12345", "단순 변심", "user1");

        assertThat(result.status()).isEqualTo(Status.PENDING);
        assertThat(result.ticketNo()).startsWith("RF-");
        verify(orders).findByIdAndOwnerId("12345", "user1");
        verify(tickets).save(any(RefundTicket.class));
    }

    @Test
    void requestDoesNotRevealOrSaveAnotherUsersOrder() {
        when(orders.findByIdAndOwnerId("99999", "user1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> refunds.request("99999", "환불", "user1"))
                .isInstanceOf(OrderNotFoundException.class);

        verify(tickets, never()).save(any());
    }

    @Test
    void adminCanDecidePendingTicketOnlyOnce() {
        RefundTicket ticket = new RefundTicket("RF-0001", "12345", "user1", "단순 변심", Instant.now());
        when(tickets.findById("RF-0001")).thenReturn(Optional.of(ticket));

        var approved = refunds.approve("RF-0001", "admin");

        assertThat(approved.status()).isEqualTo(Status.APPROVED);
        assertThatThrownBy(() -> refunds.approve("RF-0001", "admin"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("이미 처리된");
    }

    @Test
    void doesNotCreateDuplicatePendingTicketForSameOrder() {
        when(orders.findByIdAndOwnerId("12345", "user1")).thenReturn(Optional.of(order("12345", "user1")));
        when(tickets.existsByOrderIdAndUserIdAndStatus("12345", "user1", RefundTicket.Status.PENDING))
                .thenReturn(true);

        assertThatThrownBy(() -> refunds.request("12345", "단순 변심", "user1"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("승인 대기");

        verify(tickets, never()).save(any());
    }

    private Order order(String id, String ownerId) {
        return new Order(id, ownerId, "무선 이어폰", OrderStatus.SHIPPING,
                LocalDate.now(), LocalDate.now().plusDays(2), BigDecimal.valueOf(52_000));
    }
}
