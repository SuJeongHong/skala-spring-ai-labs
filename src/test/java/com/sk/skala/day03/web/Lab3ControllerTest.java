package com.sk.skala.day03.web;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.Principal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.sk.skala.day03.dto.ChatRequest;
import com.sk.skala.day03.dto.ChatResponse;
import com.sk.skala.day03.dto.ChatResponse.Outcome;
import com.sk.skala.day03.service.Lab3ChatService;

/** HTTP 인증 Principal이 서비스와 ToolContext의 사용자 원천이 되는지 확인한다. */
class Lab3ControllerTest {

    @Test
    void passesAuthenticatedPrincipalInsteadOfRequestControlledUserId() {
        Lab3ChatService service = mock(Lab3ChatService.class);
        Lab3Controller controller = new Lab3Controller(service);
        ChatRequest request = new ChatRequest("s1", "제 주문 12345는 어디예요?");
        Principal principal = () -> "user1";
        when(service.chat("user1", request))
                .thenReturn(new ChatResponse("r1", "s1", Outcome.ANSWERED, "배송중", List.of(), List.of()));

        controller.chat(request, principal);

        verify(service).chat("user1", request);
    }
}
