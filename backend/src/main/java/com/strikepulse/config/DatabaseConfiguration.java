package com.strikepulse.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
@Profile("db")
public class DatabaseConfiguration {

    @Bean(destroyMethod = "close")
    HikariDataSource dataSource() {
        String url = requiredEnvironment("STRIKEPULSE_DB_URL");
        String user = requiredEnvironment("STRIKEPULSE_DB_USER");
        String password = requiredEnvironment("STRIKEPULSE_DB_PASSWORD");

        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(user);
        dataSource.setPassword(password);
        return dataSource;
    }

    private static String requiredEnvironment(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable " + name + " for db profile");
        }
        return value;
    }
}
