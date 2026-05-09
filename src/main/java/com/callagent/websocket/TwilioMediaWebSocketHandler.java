package com.callagent.websocket;

import com.callagent.ai.ScenarioEngine;
import com.callagent.ai.TranscriptService;
import com.callagent.cache.CallSessionCacheService;
import com.callagent.cache.CallSessionData;
import com.callagent.config.AppProperties;
import com.callagent.deepgram.DeepgramSTTService;
import com.callagent.deepgram.DeepgramTTSService;
import com.callagent.gemini.GeminiAgentService;
import com.callagent.gemini.GeminiReply;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles Twilio Media Stream WebSocket connections.
 * Ported from twilioMediaSocket.ts.
 *
 * Protocol: Twilio sends JSON messages with event types:
 * - connected: initial connection
 * - start: stream metadata (callSid, streamSid, callerNumber)
 * - media: base64-encoded mulaw audio payload
 * - stop: stream ended
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TwilioMediaWebSocketHandler implements WebSocketHandler {

    private final CallSessionCacheService sessionCache;
    private final TranscriptService transcriptService;
    private final ScenarioEngine scenarioEngine;
    private final AppProperties appProperties;
    private final ObjectMapper objectMapper;
    private final GeminiAgentServiceFactory agentFactory;

    // Per-connection state
    private final ConcurrentHashMap<String, ConnectionState> connections = new ConcurrentHashMap<>();

    @Override
    public Mono<Void> handle(WebSocketSession session) {
        String connId = session.getId();
        Sinks.Many<String> outSink = Sinks.many().unicast().onBackpressureBuffer();
        ConnectionState conn = new ConnectionState(outSink);
        connections.put(connId, conn);

        log.info("Twilio WebSocket connected: {}", connId);

        // Outbound messages
        Mono<Void> output = session.send(outSink.asFlux().map(session::textMessage));

        // Inbound messages
        Mono<Void> input = session.receive()
                .map(WebSocketMessage::getPayloadAsText)
                .doOnNext(msg -> handleMessage(connId, msg, conn))
                .doOnError(e -> log.error("Twilio WS error: {}", e.getMessage()))
                .doFinally(sig -> cleanup(connId, conn))
                .then();

        return Mono.zip(input, output).then();
    }

    private void handleMessage(String connId, String rawMessage, ConnectionState conn) {
        try {
            JsonNode msg = objectMapper.readTree(rawMessage);
            String event = msg.path("event").asText("");

            switch (event) {
                case "connected" -> log.info("Twilio stream connected for {}", connId);
                case "start" -> handleStart(connId, msg, conn);
                case "media" -> handleMedia(msg, conn);
                case "stop" -> log.info("Twilio stream stopped for {}", connId);
            }
        } catch (Exception e) {
            log.error("Error processing Twilio message: {}", e.getMessage());
        }
    }

    private void handleStart(String connId, JsonNode msg, ConnectionState conn) {
        JsonNode start = msg.path("start");
        String callSid = start.path("callSid").asText(UUID.randomUUID().toString());
        String streamSid = start.path("streamSid").asText("");

        // Extract custom parameters
        JsonNode params = start.path("customParameters");
        String callerNumber = params.path("callerNumber").asText("Unknown");
        String countryCode = params.path("countryCode").asText("");

        log.info("═══ Twilio Stream Start ═══ CallSid={} Caller={} Country={}", callSid, callerNumber, countryCode);

        conn.callSid = callSid;
        conn.streamSid = streamSid;
        conn.callerNumber = callerNumber;
        conn.countryCode = countryCode;

        // Initialize session
        CallSessionData session = sessionCache.initializeSession(callSid, streamSid, callerNumber);
        conn.dbId = session.getDbId();

        // Create Gemini agent
        conn.agent = agentFactory.create(callerNumber, countryCode);

        // Create TTS
        conn.tts = new DeepgramTTSService(
                base64Audio -> sendAudioToTwilio(conn, base64Audio),
                "mulaw", 8000, appProperties.getDeepgramApiKey()
        );

        // Create STT
        conn.stt = new DeepgramSTTService(
                interim -> { /* interim transcripts - optional logging */ },
                finalText -> handleFinalTranscript(conn, finalText),
                () -> handleSpeechEnd(conn),
                "mulaw", 8000, appProperties.getDeepgramApiKey()
        );
        conn.stt.start();

        // Send welcome greeting
        sendGreeting(conn);
    }

    private void handleMedia(JsonNode msg, ConnectionState conn) {
        if (conn.stt == null) return;
        String payload = msg.path("media").path("payload").asText("");
        if (!payload.isEmpty()) {
            byte[] audio = Base64.getDecoder().decode(payload);
            conn.stt.sendAudio(audio);
        }
    }

    private void handleFinalTranscript(ConnectionState conn, String text) {
        if (text == null || text.isBlank()) return;
        log.info("📝 [{}] User: {}", conn.callSid, text);

        conn.transcriptBuffer.append("User: ").append(text).append("\n");
        transcriptService.appendTranscript(conn.callSid, "user", text);
        scenarioEngine.updateScenario(conn.callSid, text);

        // Generate AI reply
        try {
            GeminiReply reply = conn.agent.generateReply(text);
            if (reply != null && reply.getText() != null && !reply.getText().isBlank()) {
                log.info("🤖 [{}] Agent: {}", conn.callSid, reply.getText());
                conn.transcriptBuffer.append("Agent: ").append(reply.getText()).append("\n");
                transcriptService.appendTranscript(conn.callSid, "agent", reply.getText());
                conn.tts.speak(reply.getText());

                if (reply.isEndCall()) {
                    log.info("📞 Call ended by agent for {}", conn.callSid);
                }
            }
        } catch (Exception e) {
            log.error("Error generating reply for {}: {}", conn.callSid, e.getMessage());
            conn.tts.speak("I'm sorry, I'm having trouble right now. Please try again.");
        }
    }

    private void handleSpeechEnd(ConnectionState conn) {
        // Utterance boundary - can be used for barge-in detection
    }

    private void sendGreeting(ConnectionState conn) {
        String greeting = "Hello! Thank you for calling. How can I help you today?";
        conn.transcriptBuffer.append("Agent: ").append(greeting).append("\n");
        transcriptService.appendTranscript(conn.callSid, "agent", greeting);
        conn.tts.speak(greeting);
    }

    private void sendAudioToTwilio(ConnectionState conn, String base64Audio) {
        if (conn.streamSid == null || conn.outSink == null) return;
        try {
            String mediaMsg = objectMapper.writeValueAsString(Map.of(
                    "event", "media",
                    "streamSid", conn.streamSid,
                    "media", Map.of("payload", base64Audio)
            ));
            conn.outSink.tryEmitNext(mediaMsg);
        } catch (Exception e) {
            log.error("Error sending audio to Twilio: {}", e.getMessage());
        }
    }

    private void cleanup(String connId, ConnectionState conn) {
        log.info("Cleaning up Twilio connection: {} ({})", connId, conn.callSid);
        if (conn.stt != null) conn.stt.stop();
        if (conn.callSid != null) {
            transcriptService.finalizeCall(conn.callSid, conn.transcriptBuffer.toString());
            sessionCache.deleteSession(conn.callSid);
        }
        conn.outSink.tryEmitComplete();
        connections.remove(connId);
    }

    /** Per-connection mutable state */
    private static class ConnectionState {
        final Sinks.Many<String> outSink;
        final StringBuilder transcriptBuffer = new StringBuilder();
        String callSid;
        String streamSid;
        String callerNumber;
        String countryCode;
        String dbId;
        GeminiAgentService agent;
        DeepgramSTTService stt;
        DeepgramTTSService tts;

        ConnectionState(Sinks.Many<String> outSink) {
            this.outSink = outSink;
        }
    }
}
