package com.callagent.ai;

import com.callagent.persistence.entity.CallSessionEntity;
import com.callagent.persistence.entity.CallSummaryEntity;
import com.callagent.persistence.entity.CallTranscriptSegmentEntity;
import com.callagent.persistence.repository.CallSessionRepository;
import com.callagent.persistence.repository.CallSummaryRepository;
import com.callagent.persistence.repository.CallTranscriptSegmentRepository;
import com.callagent.config.AppProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TranscriptService {

    private final CallSessionRepository callSessionRepo;
    private final CallTranscriptSegmentRepository transcriptRepo;
    private final CallSummaryRepository summaryRepo;
    private final AppProperties appProperties;
    private final ObjectMapper objectMapper;

    public void appendTranscript(String callSid, String speaker, String text) {
        try {
            Optional<CallSessionEntity> callOpt = callSessionRepo.findByCallSid(callSid);
            if (callOpt.isEmpty()) return;
            CallTranscriptSegmentEntity segment = CallTranscriptSegmentEntity.builder()
                    .call(callOpt.get()).speaker(speaker).text(text).isFinal(true).build();
            transcriptRepo.save(segment);
        } catch (Exception e) {
            log.error("Failed to append transcript segment for {}: {}", callSid, e.getMessage());
        }
    }

    public void finalizeCall(String callSid, String transcript) {
        try {
            Optional<CallSessionEntity> callOpt = callSessionRepo.findByCallSid(callSid);
            if (callOpt.isEmpty()) return;
            CallSessionEntity call = callOpt.get();
            call.setFinalStatus("completed");
            call.setEndedAt(LocalDateTime.now());
            callSessionRepo.save(call);

            if (transcript != null && !transcript.isBlank()) {
                generateSummaryAsync(call.getId(), transcript);
            }
        } catch (Exception e) {
            log.error("Failed to finalize call {}: {}", callSid, e.getMessage());
        }
    }

    @Async("taskExecutor")
    public void generateSummaryAsync(String callId, String transcript) {
        try {
            String prompt = """
                Analyze the following transcript from a medical clinic call.
                Provide a concise JSON summary with the following fields:
                - shortSummary: A 1-sentence summary of the conversation.
                - sentiment: The overall mood of the customer (e.g., "satisfied", "frustrated", "neutral").
                - followupRequired: true if the clinic needs to take further action, false otherwise.
                - followupReason: The specific reason for followup, if required.
                - priority: "high", "medium", or "low".
                - resolved: true if the customer's request was successfully handled.
                - escalated: true if the customer requested a human or if there was a complaint.
                
                Transcript:
                %s
                
                JSON Response:
                """.formatted(transcript);

            WebClient geminiClient = WebClient.builder()
                    .baseUrl("https://generativelanguage.googleapis.com")
                    .build();

            String response = geminiClient.post()
                    .uri("/v1beta/models/gemini-2.5-flash:generateContent?key=" + appProperties.getGeminiApiKey())
                    .bodyValue(Map.of("contents", new Object[]{Map.of("parts", new Object[]{Map.of("text", prompt)})}))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (response != null) {
                JsonNode root = objectMapper.readTree(response);
                String text = root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");
                int jsonStart = text.indexOf('{');
                int jsonEnd = text.lastIndexOf('}') + 1;
                if (jsonStart >= 0 && jsonEnd > jsonStart) {
                    JsonNode summaryData = objectMapper.readTree(text.substring(jsonStart, jsonEnd));

                    Optional<CallSessionEntity> callOpt = callSessionRepo.findById(callId);
                    if (callOpt.isPresent()) {
                        CallSummaryEntity summary = CallSummaryEntity.builder()
                                .call(callOpt.get())
                                .shortSummary(summaryData.path("shortSummary").asText(""))
                                .sentiment(summaryData.path("sentiment").asText(null))
                                .followupRequired(summaryData.path("followupRequired").asBoolean(false))
                                .followupReason(summaryData.path("followupReason").asText(null))
                                .priority(summaryData.path("priority").asText(null))
                                .build();
                        summaryRepo.save(summary);

                        CallSessionEntity call = callOpt.get();
                        call.setResolved(summaryData.path("resolved").asBoolean(false));
                        call.setEscalated(summaryData.path("escalated").asBoolean(false));
                        call.setFinalScenario(summaryData.path("shortSummary").asText(""));
                        callSessionRepo.save(call);
                        log.info("Summary generated for call {}", callId);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to generate summary for call {}: {}", callId, e.getMessage());
        }
    }
}
