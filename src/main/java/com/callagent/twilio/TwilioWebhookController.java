package com.callagent.twilio;

import com.callagent.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/twilio")
@RequiredArgsConstructor
@Slf4j
public class TwilioWebhookController {

    private final AppProperties appProperties;

    @PostMapping(value = "/voice/incoming", produces = MediaType.APPLICATION_XML_VALUE)
    public Mono<String> handleIncomingCall(@RequestParam Map<String, String> body) {
        String rawCaller = body.getOrDefault("From", body.getOrDefault("Caller", "Unknown"));
        String callSid = body.getOrDefault("CallSid", "Unknown");

        String localNumber = rawCaller;
        String countryCode = "";
        if (!"Unknown".equals(rawCaller)) {
            String digits = rawCaller.replaceAll("[^\\d]", "");
            if (digits.length() > 10) {
                localNumber = digits.substring(digits.length() - 10);
                countryCode = "+" + digits.substring(0, digits.length() - 10);
            } else {
                localNumber = digits;
            }
        }

        String host = appProperties.getServerHost();
        log.info("═══════════════════════════════════════════════════════");
        log.info("📞 INCOMING TWILIO CALL");
        log.info("   Raw Caller: {} | Local: {} | Country: {} | CallSid: {}", rawCaller, localNumber, countryCode, callSid);
        log.info("═══════════════════════════════════════════════════════");

        String twiml = String.format("""
                <Response>
                  <Connect>
                    <Stream url="wss://%s/ws/twilio-media">
                      <Parameter name="callerNumber" value="%s" />
                      <Parameter name="countryCode" value="%s" />
                    </Stream>
                  </Connect>
                </Response>""", host, localNumber, countryCode);

        return Mono.just(twiml);
    }
}
