package com.callagent.gemini;

import com.callagent.config.AppProperties;
import com.callagent.persistence.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class GeminiAgentServiceFactory {

    private final AppProperties appProperties;
    private final ObjectMapper objectMapper;
    private final WebClient.Builder webClientBuilder;
    private final SpecializationRepository specializationRepo;
    private final ServiceRepository serviceRepo;
    private final StaffRepository staffRepo;
    private final StaffAvailabilityRepository availabilityRepo;
    private final AppointmentRepository appointmentRepo;
    private final ClientRepository clientRepo;

    public GeminiAgentService create(String callerPhone, String countryCode) {
        return new GeminiAgentService(
                callerPhone, countryCode, appProperties, objectMapper, webClientBuilder,
                specializationRepo, serviceRepo, staffRepo, availabilityRepo, appointmentRepo, clientRepo
        );
    }
}
