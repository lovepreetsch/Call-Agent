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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles browser-based WebSocket audio connections.
 * Ported from browserMediaSocket.ts.
 * Uses binary PCM audio (linear16, 16kHz) instead of Twilio's mulaw/8kHz.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class BrowserMediaWebSocketHandler implements WebSocketHandler {

    private final CallSessionCacheService sessionCache;
    private final TranscriptService transcriptService;
    private final ScenarioEngine scenarioEngine;
    private final AppProperties appProperties;
    private final GeminiAgentServiceFactory agentFactory;

    private final ConcurrentHashMap<String, BrowserConnection> connections = new ConcurrentHashMap<>();

    @Override
    public Mono<Void> handle(WebSocketSession session) {
        String connId = session.getId();
        String callSid = "browser-" + UUID.randomUUID();
        Sinks.Many<byte[]> outSink = Sinks.many().unicast().onBackpressureBuffer();
        BrowserConnection conn = new BrowserConnection(outSink, callSid);
        connections.put(connId, conn);

        log.info("Browser WebSocket connected: {} ({})", connId, callSid);

        // Initialize session
        CallSessionData sessionData = sessionCache.initializeSession(callSid, null, "browser-user");
        conn.dbId = sessionData.getDbId();

        // Create agent
        conn.agent = agentFactory.create("browser-user", "");

        // Create TTS (linear16 for browser)
        conn.tts = new DeepgramTTSService(
                base64Audio -> {
                    byte[] audio = Base64.getDecoder().decode(base64Audio);
                    conn.outSink.tryEmitNext(audio);
                },
                "linear16", 16000, appProperties.getDeepgramApiKey()
        );

        // Create STT (linear16 for browser)
        conn.stt = new DeepgramSTTService(
                interim -> { /* optional */ },
                finalText -> handleFinalTranscript(conn, finalText),
                () -> { /* utterance end */ },
                "linear16", 16000, appProperties.getDeepgramApiKey()
        );
        conn.stt.start();

        // Send welcome message
        sendWelcome(conn);

        // Outbound binary audio
        Mono<Void> output = session.send(outSink.asFlux().map(bytes ->
                session.binaryMessage(factory -> factory.wrap(bytes))));

        // Inbound binary audio
        Mono<Void> input = session.receive()
                .doOnNext(msg -> {
                    if (msg.getType() == WebSocketMessage.Type.BINARY) {
                        byte[] payload = new byte[msg.getPayload().readableByteCount()];
                        msg.getPayload().read(payload);
                        DataBufferUtils.release(msg.getPayload());
                        if (conn.stt != null) conn.stt.sendAudio(payload);
                    }
                })
                .doOnError(e -> log.error("Browser WS error: {}", e.getMessage()))
                .doFinally(sig -> cleanup(connId, conn))
                .then();

        return Mono.zip(input, output).then();
    }

    private void handleFinalTranscript(BrowserConnection conn, String text) {
        if (text == null || text.isBlank()) return;
        log.info("📝 [browser:{}] User: {}", conn.callSid, text);
        conn.transcriptBuffer.append("User: ").append(text).append("\n");
        transcriptService.appendTranscript(conn.callSid, "user", text);

        try {
            GeminiReply reply = conn.agent.generateReply(text);
            if (reply != null && reply.getText() != null && !reply.getText().isBlank()) {
                log.info("🤖 [browser:{}] Agent: {}", conn.callSid, reply.getText());
                conn.transcriptBuffer.append("Agent: ").append(reply.getText()).append("\n");
                transcriptService.appendTranscript(conn.callSid, "agent", reply.getText());
                conn.tts.speak(reply.getText());
            }
        } catch (Exception e) {
            log.error("Error generating reply: {}", e.getMessage());
        }
    }

    private void sendWelcome(BrowserConnection conn) {
        String greeting = "Hello! Thank you for calling. How can I help you today?";
        conn.transcriptBuffer.append("Agent: ").append(greeting).append("\n");
        transcriptService.appendTranscript(conn.callSid, "agent", greeting);
        conn.tts.speak(greeting);
    }

    private void cleanup(String connId, BrowserConnection conn) {
        log.info("Cleaning up browser connection: {} ({})", connId, conn.callSid);
        if (conn.stt != null) conn.stt.stop();
        transcriptService.finalizeCall(conn.callSid, conn.transcriptBuffer.toString());
        sessionCache.deleteSession(conn.callSid);
        conn.outSink.tryEmitComplete();
        connections.remove(connId);
    }

    private static class BrowserConnection {
        final Sinks.Many<byte[]> outSink;
        final String callSid;
        final StringBuilder transcriptBuffer = new StringBuilder();
        String dbId;
        GeminiAgentService agent;
        DeepgramSTTService stt;
        DeepgramTTSService tts;
        BrowserConnection(Sinks.Many<byte[]> outSink, String callSid) {
            this.outSink = outSink;
            this.callSid = callSid;
        }
    }
}
