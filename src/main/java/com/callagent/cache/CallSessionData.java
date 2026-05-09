package com.callagent.cache;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.HashMap;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallSessionData {
    private String callSid;
    private String streamSid;
    private String callerNumber;
    @Builder.Default private String currentScenario = "routing";
    @Builder.Default private Map<String, Object> slots = new HashMap<>();
    @Builder.Default private String transcriptBuffer = "";
    @Builder.Default private String lastUserUtterance = "";
    @Builder.Default private String lastAIReply = "";
    private long startTime;
    private String dbId;
}
