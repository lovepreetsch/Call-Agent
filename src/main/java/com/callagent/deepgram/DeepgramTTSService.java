package com.callagent.deepgram;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Base64;
import java.util.Map;
import java.util.function.Consumer;

@Slf4j
public class DeepgramTTSService {

    private final Consumer<String> onAudioOutput;
    private final String encoding;
    private final int sampleRate;
    private final String apiKey;
    private final WebClient webClient;

    public DeepgramTTSService(Consumer<String> onAudioOutput, String encoding, int sampleRate, String apiKey) {
        this.onAudioOutput = onAudioOutput;
        this.encoding = encoding;
        this.sampleRate = sampleRate;
        this.apiKey = apiKey;
        this.webClient = WebClient.builder()
                .baseUrl("https://api.deepgram.com")
                .defaultHeader("Authorization", "Token " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    public void speak(String text) {
        try {
            String url = String.format("/v1/speak?model=aura-asteria-en&encoding=%s&container=none&sample_rate=%d",
                    encoding, sampleRate);

            webClient.post()
                    .uri(url)
                    .bodyValue(Map.of("text", text))
                    .retrieve()
                    .bodyToFlux(org.springframework.core.io.buffer.DataBuffer.class)
                    .doOnNext(dataBuffer -> {
                        byte[] bytes = new byte[dataBuffer.readableByteCount()];
                        dataBuffer.read(bytes);
                        org.springframework.core.io.buffer.DataBufferUtils.release(dataBuffer);
                        String base64Audio = Base64.getEncoder().encodeToString(bytes);
                        onAudioOutput.accept(base64Audio);
                    })
                    .doOnError(e -> log.error("Deepgram TTS Error: {}", e.getMessage()))
                    .blockLast();
        } catch (Exception e) {
            log.error("Deepgram TTS Error: {}", e.getMessage());
        }
    }
}
