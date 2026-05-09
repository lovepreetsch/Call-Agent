package com.callagent.cache;

import com.callagent.persistence.entity.CallSessionEntity;
import com.callagent.persistence.repository.CallSessionRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class CallSessionCacheService {

    private static final String SESSION_PREFIX = "call_session:";
    private static final Duration EXPIRE_DURATION = Duration.ofHours(1);

    private final ReactiveRedisTemplate<String, String> redisTemplate;
    private final CallSessionRepository callSessionRepository;
    private final ObjectMapper objectMapper;

    // In-memory fallback for local dev without Redis
    private final ConcurrentHashMap<String, String> memoryStore = new ConcurrentHashMap<>();

    public CallSessionData getSession(String callSid) {
        try {
            String data = redisTemplate.opsForValue()
                    .get(SESSION_PREFIX + callSid)
                    .block(Duration.ofSeconds(2));
            if (data != null) return deserialize(data);
        } catch (Exception e) {
            log.warn("Redis unavailable, falling back to memory store for {}", callSid);
            String data = memoryStore.get(SESSION_PREFIX + callSid);
            if (data != null) return deserialize(data);
        }
        return null;
    }

    public CallSessionData initializeSession(String callSid, String streamSid, String callerNumber) {
        CallSessionData session = CallSessionData.builder()
                .callSid(callSid)
                .streamSid(streamSid)
                .callerNumber(callerNumber)
                .currentScenario("routing")
                .transcriptBuffer("")
                .lastUserUtterance("")
                .lastAIReply("")
                .startTime(System.currentTimeMillis())
                .build();

        try {
            CallSessionEntity dbCall = CallSessionEntity.builder()
                    .callSid(callSid)
                    .phoneNumber(callerNumber)
                    .direction("inbound")
                    .finalStatus("active")
                    .startedAt(LocalDateTime.now())
                    .build();
            dbCall = callSessionRepository.save(dbCall);
            session.setDbId(dbCall.getId());
            log.info("Created DB record for session {} with ID {}", callSid, dbCall.getId());
        } catch (Exception e) {
            log.error("Failed to create DB record for session {}: {}", callSid, e.getMessage());
            throw e;
        }

        updateSession(session);
        return session;
    }

    public void updateSession(CallSessionData session) {
        String json = serialize(session);
        try {
            redisTemplate.opsForValue()
                    .set(SESSION_PREFIX + session.getCallSid(), json, EXPIRE_DURATION)
                    .block(Duration.ofSeconds(2));
        } catch (Exception e) {
            memoryStore.put(SESSION_PREFIX + session.getCallSid(), json);
        }
    }

    public void updateStreamSid(String callSid, String streamSid) {
        CallSessionData session = getSession(callSid);
        if (session != null) {
            session.setStreamSid(streamSid);
            updateSession(session);
        }
    }

    public void deleteSession(String callSid) {
        try {
            redisTemplate.opsForValue().delete(SESSION_PREFIX + callSid).block(Duration.ofSeconds(2));
        } catch (Exception e) {
            memoryStore.remove(SESSION_PREFIX + callSid);
        }
    }

    private String serialize(CallSessionData session) {
        try {
            return objectMapper.writeValueAsString(session);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize session", e);
        }
    }

    private CallSessionData deserialize(String json) {
        try {
            return objectMapper.readValue(json, CallSessionData.class);
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize session: {}", e.getMessage());
            return null;
        }
    }
}
