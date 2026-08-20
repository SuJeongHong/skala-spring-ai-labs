package com.sk.skala.day03.advisor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import com.sk.skala.day03.config.Lab3Properties;
import com.sk.skala.day03.security.ConversationIds;
import com.sk.skala.day03.service.ConversationMemoryStore;

/** 같은 사용자·세션의 턴만 이어지고 새 세션에는 섞이지 않는지 확인한다. */
class MemoryAdvisorScenarioTest {

    private MemoryAdvisor advisor;

    @BeforeEach
    void setUp() {
        Lab3Properties properties = mock(Lab3Properties.class);
        Lab3Properties.Memory memory = mock(Lab3Properties.Memory.class);
        when(properties.memory()).thenReturn(memory);
        when(memory.maxTurns()).thenReturn(5);
        when(memory.ttl()).thenReturn(Duration.ofMinutes(30));
        advisor = new MemoryAdvisor(new ConversationMemoryStore(properties));
    }

    @Test
    void secondTurnContainsFirstTurnButAnotherSessionDoesNot() {
        List<ChatClientRequest> modelRequests = new ArrayList<>();
        CallAdvisorChain chain = mock(CallAdvisorChain.class);
        when(chain.nextCall(any())).thenAnswer(invocation -> {
            ChatClientRequest request = invocation.getArgument(0);
            modelRequests.add(request);
            String answer = modelRequests.size() == 1 ? "7일 이내입니다." : "문맥을 확인했습니다.";
            ChatResponse response = new ChatResponse(List.of(new Generation(new AssistantMessage(answer))));
            return new ChatClientResponse(response, new HashMap<>(request.context()));
        });

        String conversation = ConversationIds.of("user1", "s1");
        advisor.adviseCall(request("단순 변심 반품은 며칠 이내인가요?", conversation), chain);
        advisor.adviseCall(request("그럼 제 주문도 반품돼요?", conversation), chain);

        List<String> secondTexts = modelRequests.get(1).prompt().getInstructions().stream()
                .map(Message::getText).toList();
        assertThat(secondTexts).contains("단순 변심 반품은 며칠 이내인가요?", "7일 이내입니다.", "그럼 제 주문도 반품돼요?");

        advisor.adviseCall(request("그거 어떻게 됐어요?", ConversationIds.of("user1", "s2")), chain);
        List<String> newSessionTexts = modelRequests.get(2).prompt().getInstructions().stream()
                .map(Message::getText).toList();
        assertThat(newSessionTexts).containsExactly("그거 어떻게 됐어요?");
    }

    private ChatClientRequest request(String question, String conversationId) {
        return new ChatClientRequest(new Prompt(new UserMessage(question)),
                new HashMap<>(java.util.Map.of(AdvisorContext.CONVERSATION_ID, conversationId)));
    }
}
