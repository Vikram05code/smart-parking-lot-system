package com.smartparking.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

public class DatabaseUrlPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String SOURCE_NAME = "databaseUrlProperties";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String rawUrl = System.getenv("DATABASE_URL");
        if (rawUrl == null || rawUrl.isBlank()) {
            return;
        }

        try {
            // Normalize scheme for java.net.URI parsing
            String normalizedUrl = rawUrl
                    .replaceFirst("^postgresql://", "http://")
                    .replaceFirst("^postgres://", "http://");

            URI uri = URI.create(normalizedUrl);

            String userInfo = uri.getUserInfo();
            String host = uri.getHost();
            int port = uri.getPort() == -1 ? 5432 : uri.getPort();
            String database = uri.getPath().replaceFirst("^/", "");

            String username = "";
            String password = "";
            if (userInfo != null && !userInfo.isBlank()) {
                String[] parts = userInfo.split(":", 2);
                username = parts[0];
                password = parts.length > 1 ? parts[1] : "";
            }

            String jdbcUrl = String.format("jdbc:postgresql://%s:%d/%s", host, port, database);

            Map<String, Object> props = new HashMap<>();
            props.put("JDBC_URL", jdbcUrl);
            props.put("DB_USERNAME", username);
            props.put("DB_PASSWORD", password);

            environment.getPropertySources().addFirst(new MapPropertySource(SOURCE_NAME, props));
        } catch (Exception ex) {
            System.err.println("[SmartParking] WARNING: Could not parse DATABASE_URL — " + ex.getMessage());
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }
}
