package br.com.daniela.enviocupons.config;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostgresCredentialsEnvironmentPostProcessorTest {

    private final PostgresCredentialsEnvironmentPostProcessor processor = new PostgresCredentialsEnvironmentPostProcessor();

    @Test
    void replacesLiteralPostgresPlaceholdersWithAvailableNativeValues() {
        ConfigurableEnvironment environment = environment(Map.of(
                "POSTGRES_USER", "${PGUSER}",
                "PGUSER", "valid_user",
                "POSTGRES_PASSWORD", "${PGPASSWORD}",
                "PGPASSWORD", "valid_password"));

        processor.postProcessEnvironment(environment, null);

        MapPropertySource resolved = (MapPropertySource) environment.getPropertySources()
                .get("postgresCredentialsPlaceholderFallback");
        assertNotNull(resolved);
        assertEquals("valid_user", resolved.getProperty("spring.datasource.username"));
        assertEquals("valid_password", resolved.getProperty("spring.datasource.password"));
    }

    @Test
    void replacesLiteralDatasourcePlaceholdersWithAvailableNativeValues() {
        ConfigurableEnvironment environment = environment(Map.of(
                "spring.datasource.username", "${PGUSER}",
                "PGUSER", "valid_user",
                "spring.datasource.password", "${PGPASSWORD}",
                "PGPASSWORD", "valid_password"));

        processor.postProcessEnvironment(environment, null);

        MapPropertySource resolved = (MapPropertySource) environment.getPropertySources()
                .get("postgresCredentialsPlaceholderFallback");
        assertNotNull(resolved);
        assertEquals("valid_user", resolved.getProperty("spring.datasource.username"));
        assertEquals("valid_password", resolved.getProperty("spring.datasource.password"));
    }

    @Test
    void rejectsLiteralPostgresPlaceholderWhenFallbackIsUnavailable() {
        ConfigurableEnvironment environment = environment(Map.of("POSTGRES_USER", "${PGUSER}"));

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> processor.postProcessEnvironment(environment, null));

        assertTrue(exception.getMessage().contains("PGUSER"));
        assertTrue(exception.getMessage().contains("POSTGRES_USER"));
    }

    @Test
    void leavesDirectPostgresCredentialsUnchanged() {
        ConfigurableEnvironment environment = environment(Map.of(
                "POSTGRES_USER", "valid_user",
                "POSTGRES_PASSWORD", "valid_password"));
        int propertySourceCount = environment.getPropertySources().size();

        processor.postProcessEnvironment(environment, null);

        assertEquals(propertySourceCount, environment.getPropertySources().size());
    }

    private ConfigurableEnvironment environment(Map<String, Object> properties) {
        MockEnvironment environment = new MockEnvironment();
        environment.getPropertySources().addFirst(new MapPropertySource("test", properties));
        return environment;
    }
}