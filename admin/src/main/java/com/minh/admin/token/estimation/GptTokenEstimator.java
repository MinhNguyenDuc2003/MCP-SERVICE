package com.minh.admin.token.estimation;

import com.knuddels.jtokkit.Encodings;
import com.knuddels.jtokkit.api.Encoding;
import com.knuddels.jtokkit.api.EncodingType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GptTokenEstimator implements TokenEstimator {

    private final Encoding encoding = Encodings.newDefaultEncodingRegistry().getEncoding(EncodingType.CL100K_BASE);

    @Override
    public int estimateInputTokens(String model, String systemPrompt, String userPrompt, List<String> history, String summary) {
        StringBuilder sb = new StringBuilder();
        if (systemPrompt != null) sb.append(systemPrompt).append('\n');
        if (summary != null && !summary.isBlank()) sb.append(summary).append('\n');
        if (history != null) history.forEach(h -> sb.append(h).append('\n'));
        if (userPrompt != null) sb.append(userPrompt);
        return encoding.encode(sb.toString()).size();
    }

    @Override
    public int estimateOutputTokens(String model, String text) {
        return text == null ? 0 : encoding.encode(text).size();
    }
}
