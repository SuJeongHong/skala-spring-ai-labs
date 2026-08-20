package com.sk.skala.day03.dto;

import com.sk.skala.day03.domain.RefundTicket;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 환불 요청 접수 및 관리자 승인 결과.
 *
 * <p>모델이 호출하는 환불 도구는 항상 PENDING 티켓까지만 만들며 APPROVED로 직접
 * 변경할 수 없다. APPROVED/REJECTED 전이는 ADMIN 전용 승인 API에서만 발생한다.
 */
@Schema(name = "Lab3RefundTicketView", description = "환불 승인 게이트의 티켓 상태")
public record RefundTicketView(
        @Schema(description = "환불 티켓 번호", example = "RF-0001")
        String ticketNo,

        @Schema(description = "대상 주문번호", example = "12345")
        String orderId,

        @Schema(description = "승인 상태", example = "PENDING")
        Status status,

        @Schema(description = "사용자 안내 문구", example = "접수되었습니다. 담당자 승인 후 처리됩니다.")
        String message
) {
    public enum Status {
        PENDING,
        APPROVED,
        REJECTED
    }

    public static RefundTicketView from(RefundTicket ticket) {
        Status publicStatus = Status.valueOf(ticket.getStatus().name());
        String message = switch (publicStatus) {
            case PENDING -> "접수되었습니다. 담당자 승인 후 처리됩니다.";
            case APPROVED -> "관리자가 환불을 승인했습니다.";
            case REJECTED -> "관리자가 환불 요청을 거절했습니다.";
        };
        return new RefundTicketView(ticket.getTicketNo(), ticket.getOrderId(), publicStatus, message);
    }
}
