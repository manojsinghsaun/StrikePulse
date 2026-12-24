package com.strikepulse.config;

import java.util.Map;
import java.util.Optional;

public record PaperCredentials(String kiteApiKey, String kiteApiSecret, Optional<String> openAiApiKey) {

    static PaperCredentials fromEnvironment(Map<String, Object> environment) {
        return new PaperCredentials(
                required(environment, "KITE_API_KEY"),
                required(environment, "KITE_API_SECRET"),
                Optional.ofNullable(value(environment, "OPENAI_API_KEY")));
    }

    private static String required(Map<String, Object> environment, String name) {
        String credential = value(environment, name);
        if (credential == null) {
            throw new IllegalStateException("Missing required environment variable " + name + " for paper profile");
        }
        return credential;
    }

    private static String value(Map<String, Object> environment, String name) {
        Object candidate = environment.get(name);
        return candidate instanceof String text && !text.isBlank() ? text : null;
    }

    @Override
    public String toString() {
        return "PaperCredentials[redacted]";
    }
}
