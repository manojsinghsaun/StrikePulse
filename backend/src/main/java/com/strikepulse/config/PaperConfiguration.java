package com.strikepulse.config;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

@Configuration(proxyBeanMethods = false)
@Profile("paper")
public class PaperConfiguration {

    @Bean
    PaperCredentials paperCredentials(ConfigurableEnvironment environment) {
        var source = environment.getPropertySources().get(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
        return PaperCredentials.fromEnvironment(source instanceof MapPropertySource variables
                ? variables.getSource() : Map.of());
    }
}
