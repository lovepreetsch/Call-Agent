package com.callagent.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import lombok.Getter;

@Configuration
@Getter
public class AppProperties {
    @Value("${app.twilio.account-sid}") private String twilioAccountSid;
    @Value("${app.twilio.auth-token}") private String twilioAuthToken;
    @Value("${app.twilio.phone-number}") private String twilioPhoneNumber;
    @Value("${app.deepgram.api-key}") private String deepgramApiKey;
    @Value("${app.gemini.api-key}") private String geminiApiKey;
    @Value("${app.server.host}") private String serverHost;
    @Value("${app.jwt.secret}") private String jwtSecret;
    @Value("${app.jwt.expiration-ms}") private long jwtExpirationMs;
}
