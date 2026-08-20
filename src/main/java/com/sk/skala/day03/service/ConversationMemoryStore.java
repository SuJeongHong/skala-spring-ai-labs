package com.sk.skala.day03.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.sk.skala.day03.config.Lab3Properties;
import com.sk.skala.day03.dto.ChatMessageView;
import com.sk.skala.day03.dto.ChatMessageView.Role;
import com.sk.skala.day03.security.ConversationIds;

/**
 * userId + sessionId로 격리되는 실습용 멀티턴 메모리.
 *
 * <p>한 세션에는 최근 N턴만 남기고 TTL이 지나면 지운다. 운영에서는 이 클래스의
 * 저장소를 Redis/JDBC로 교체해도 ConversationIds 규칙은 그대로 유지한다.
 */
@Service
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class ConversationMemoryStore {

    private final ConcurrentHashMap<String, Conversation> conversations = new ConcurrentHashMap<>();
    private final int maxMessages;
    private final Duration ttl;

    public ConversationMemoryStore(Lab3Properties properties) {
        this.maxMessages = properties.memory().maxTurns() * 2;
        this.ttl = properties.memory().ttl();
    }

    public List<Message> messages(String conversationId) {
        Conversation conversation = active(conversationId);
        if (conversation == null) return List.of();
        synchronized (conversation) {
            return conversation.entries.stream().map(Entry::toMessage).toList();
        }
    }

    public void addUser(String conversationId, String content) {
        add(conversationId, new Entry(Role.USER, content, Instant.now()));
    }

    public void addAssistant(String conversationId, String content) {
        add(conversationId, new Entry(Role.ASSISTANT, content, Instant.now()));
    }

    public List<ChatMessageView> history(String userId, String sessionId) {
        Conversation conversation = active(ConversationIds.of(userId, sessionId));
        if (conversation == null) return List.of();
        synchronized (conversation) {
            return conversation.entries.stream()
                    .map(entry -> new ChatMessageView(entry.role, entry.content, entry.createdAt))
                    .toList();
        }
    }

    private void add(String conversationId, Entry entry) {
        Conversation conversation = conversations.compute(conversationId, (key, existing) -> {
            if (existing == null || expired(existing)) return new Conversation();
            return existing;
        });
        synchronized (conversation) {
            conversation.entries.addLast(entry);
            while (conversation.entries.size() > maxMessages) conversation.entries.removeFirst();
            conversation.lastAccess = Instant.now();
        }
    }

    private Conversation active(String conversationId) {
        Conversation conversation = conversations.get(conversationId);
        if (conversation == null) return null;
        if (expired(conversation)) {
            conversations.remove(conversationId, conversation);
            return null;
        }
        conversation.lastAccess = Instant.now();
        return conversation;
    }

    private boolean expired(Conversation conversation) {
        return conversation.lastAccess.plus(ttl).isBefore(Instant.now());
    }

    private static final class Conversation {
        private final Deque<Entry> entries = new ArrayDeque<>();
        private volatile Instant lastAccess = Instant.now();
    }

    private record Entry(Role role, String content, Instant createdAt) {
        Message toMessage() {
            return role == Role.USER ? new UserMessage(content) : new AssistantMessage(content);
        }
    }
}
