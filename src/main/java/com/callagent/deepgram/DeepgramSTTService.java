package com.callagent.deepgram;

import com.callagent.config.AppProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.function.Consumer;

@Slf4j
public class DeepgramSTTService {

    private final Consumer<String> onInterim;
    private final Consumer<String> onFinal;
    private final Runnable onSpeechEnd;
    private final String encoding;
    private final int sampleRate;
    private final String apiKey;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private WebSocketClient wsClient;

    public DeepgramSTTService(Consumer<String> onInterim, Consumer<String> onFinal, Runnable onSpeechEnd,
                              String encoding, int sampleRate, String apiKey) {
        this.onInterim = onInterim;
        this.onFinal = onFinal;
        this.onSpeechEnd = onSpeechEnd;
        this.encoding = encoding;
        this.sampleRate = sampleRate;
        this.apiKey = apiKey;
    }

    public void start() {
        try {
            String url = String.format(
                    "wss://api.deepgram.com/v1/listen?model=nova-2&interim_results=true&endpointing=300&vad_events=true&punctuate=true&smart_format=true&encoding=%s&sample_rate=%d",
                    encoding, sampleRate);

            wsClient = new WebSocketClient(new URI(url), Map.of("Authorization", "Token " + apiKey)) {
                @Override
                public void onOpen(ServerHandshake handshake) {
                    log.info("Deepgram STT Connected.");
                }

                @Override
                public void onMessage(String message) {
                    try {
                        JsonNode data = objectMapper.readTree(message);
                        String type = data.path("type").asText("");
                        if ("UtteranceEnd".equals(type)) {
                            onSpeechEnd.run();
                            return;
                        }
                        JsonNode alt = data.path("channel").path("alternatives").path(0);
                        String transcript = alt.path("transcript").asText("");
                        if (!transcript.isEmpty()) {
                            boolean isFinal = data.path("is_final").asBoolean(false);
                            if (isFinal) onFinal.accept(transcript);
                            else onInterim.accept(transcript);
                        }
                    } catch (Exception e) {
                        log.error("Error parsing Deepgram STT message: {}", e.getMessage());
                    }
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    log.info("Deepgram STT Closed: {} {}", code, reason);
                }

                @Override
                public void onError(Exception ex) {
                    log.error("Deepgram STT Error: {}", ex.getMessage());
                }
            };
            wsClient.connect();
        } catch (Exception e) {
            log.error("Failed to start Deepgram STT: {}", e.getMessage());
        }
    }

    public void sendAudio(byte[] audioPayload) {
        if (wsClient != null && wsClient.isOpen()) {
            wsClient.send(ByteBuffer.wrap(audioPayload));
        }
    }

    public void stop() {
        if (wsClient != null) {
            try { wsClient.close(); } catch (Exception e) { /* ignore */ }
            wsClient = null;
        }
    }
}
