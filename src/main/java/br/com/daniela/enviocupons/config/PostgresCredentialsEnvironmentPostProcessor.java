package br.com.daniela.enviocupons.config;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertySource;

public class PostgresCredentialsEnvironmentPostProcessor implements EnvironmentPostProcessor {

    private static final String PROPERTY_SOURCE_NAME = "postgresCredentialsPlaceholderFallback";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Map<String, Object> resolvedCredentials = new LinkedHashMap<>();
        resolveLiteralPlaceholder(environment, resolvedCredentials, "POSTGRES_USER", "PGUSER",
                "spring.datasource.username");
        resolveLiteralPlaceholder(environment, resolvedCredentials, "POSTGRES_PASSWORD", "PGPASSWORD",
                "spring.datasource.password");
        if (!resolvedCredentials.isEmpty()) {
            environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME, resolvedCredentials));
        }
    }

    private void resolveLiteralPlaceholder(ConfigurableEnvironment environment, Map<String, Object> resolvedCredentials,
            String primaryName, String fallbackName, String datasourceProperty) {
        String sourceName = datasourceProperty;
        String value = findRawProperty(environment, datasourceProperty);
        if (!isLiteralReference(value, fallbackName)) {
            sourceName = primaryName;
            value = findRawProperty(environment, primaryName);
            if (!isLiteralReference(value, fallbackName)) {
                return;
            }
        }

        String fallbackValue = findRawProperty(environment, fallbackName);
        if (fallbackValue == null || fallbackValue.isBlank() || containsPlaceholder(fallbackValue)) {
            throw new IllegalStateException("Invalid PostgreSQL configuration: " + sourceName
                    + " contains a literal ${" + fallbackName + "} reference, but " + fallbackName
                    + " does not contain a usable value.");
        }
        resolvedCredentials.put(datasourceProperty, fallbackValue);
    }

    private String findRawProperty(ConfigurableEnvironment environment, String name) {
        for (PropertySource<?> propertySource : environment.getPropertySources()) {
            Object value = propertySource.getProperty(name);
            if (value != null) {
                return value.toString();
            }
        }
        return null;
    }

    private boolean isLiteralReference(String value, String referenceName) {
        return value != null && value.trim().equals("${" + referenceName + "}");
    }

    private boolean containsPlaceholder(String value) {
        return value.startsWith("${") && value.endsWith("}");
    }
}