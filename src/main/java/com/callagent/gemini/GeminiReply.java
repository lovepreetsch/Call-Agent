package com.callagent.gemini;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GeminiReply {
    private String text;
    @Builder.Default private boolean endCall = false;
}
