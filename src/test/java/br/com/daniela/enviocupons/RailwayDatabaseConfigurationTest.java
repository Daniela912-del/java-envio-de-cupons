package br.com.daniela.enviocupons;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.mock.env.MockEnvironment;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class RailwayDatabaseConfigurationTest {

    @Test
    void resolvesRailwayPostgresVariables() throws IOException {
        Properties applicationProperties = new Properties();
        try (InputStream input = getClass().getResourceAsStream("/application.properties")) {
            assertNotNull(input);
            applicationProperties.load(input);
        }

        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("PGHOST", "postgres.internal");
        environment.setProperty("PGPORT", "5432");
        environment.setProperty("PGDATABASE", "envio_cupons");
        environment.setProperty("PGUSER", "app_user");
        environment.setProperty("PGPASSWORD", "app_password");
        environment.getPropertySources().addFirst(
                new PropertiesPropertySource("application", applicationProperties)
        );

        assertEquals(
                "jdbc:postgresql://postgres.internal:5432/envio_cupons",
                environment.getProperty("spring.datasource.url")
        );
        assertEquals("app_user", environment.getProperty("spring.datasource.username"));
        assertEquals("app_password", environment.getProperty("spring.datasource.password"));
    }
}