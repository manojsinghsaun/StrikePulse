package com.strikepulse.config;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class PaperConfigurationTest {

    private ApplicationContextRunner context(String profile, Map<String, Object> environment) {
        return new ApplicationContextRunner()
                .withUserConfiguration(PaperConfiguration.class)
                .withInitializer(context -> {
                    context.getEnvironment().setActiveProfiles(profile);
                    context.getEnvironment().getPropertySources().replace(
                            StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                            new MapPropertySource(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME, environment));
                });
    }

    @Test
    void developmentAndTestDoNotRequireCredentials() {
        for (String profile : new String[]{"dev", "test"}) {
            context(profile, Map.of()).run(application -> {
                assertThat(application).hasNotFailed();
                assertThat(application).doesNotHaveBean(PaperCredentials.class);
            });
        }
    }

    @Test
    void paperLoadsOnlyEnvironmentCredentialsAndMasksThem(CapturedOutput output) {
        context("paper", Map.of("KITE_API_KEY", "fake-key-123", "KITE_API_SECRET", "fake-secret-456",
                        "OPENAI_API_KEY", "fake-openai-789"))
                .withPropertyValues("KITE_API_KEY=ignored-property-value")
                .run(application -> {
                    assertThat(application).hasNotFailed();
                    PaperCredentials credentials = application.getBean(PaperCredentials.class);
                    assertThat(credentials.kiteApiKey()).isEqualTo("fake-key-123");
                    assertThat(credentials.kiteApiSecret()).isEqualTo("fake-secret-456");
                    assertThat(credentials.openAiApiKey()).contains("fake-openai-789");
                    assertThat(credentials.toString()).isEqualTo("PaperCredentials[redacted]");
                });
        assertThat(output.getAll()).doesNotContain("fake-key-123", "fake-secret-456", "fake-openai-789");
    }

    @Test
    void missingEnvironmentCredentialFailsEvenIfPropertyExists(CapturedOutput output) {
        context("paper", Map.of("KITE_API_KEY", "fake-key-123"))
                .withPropertyValues("KITE_API_SECRET=ignored-property-secret")
                .run(application -> {
                    assertThat(application).hasFailed();
                    assertThat(application.getStartupFailure()).hasStackTraceContaining(
                            "Missing required environment variable KITE_API_SECRET for paper profile");
                });
        assertThat(output.getAll()).doesNotContain("fake-key-123", "ignored-property-secret");
    }

    @Test
    void blankCredentialFailsAndOpenAiKeyIsOptional() {
        context("paper", Map.of("KITE_API_KEY", " ", "KITE_API_SECRET", "dummy"))
                .run(application -> assertThat(application.getStartupFailure()).hasStackTraceContaining(
                        "Missing required environment variable KITE_API_KEY for paper profile"));
        context("paper", Map.of("KITE_API_KEY", "dummy-key", "KITE_API_SECRET", "dummy-secret"))
                .run(application -> assertThat(application.getBean(PaperCredentials.class).openAiApiKey()).isEmpty());
    }
}
