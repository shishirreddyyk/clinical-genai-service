package com.shishir.clinicalgenai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Externalized configuration for the GenAI integration. Bound from
 * {@code genai.*} properties / environment variables so the model and
 * credentials are never hard-coded.
 */
@Component
@ConfigurationProperties(prefix = "genai")
public class GenAiProperties {

    private String apiKey = "";
    private String model = "claude-sonnet-4-6";
    private long timeoutSeconds = 30;

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public long getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(long timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }
}
