package br.com.daniela.enviocupons.infrastructure.web.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiDtoValidationTest {

    private static Validator validator;
    private static ValidatorFactory validatorFactory;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void clienteRequestRejeitaEmailInvalidoECamposEmBranco() {
        ClienteRequest request = new ClienteRequest("", "email-invalido", "");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void cupomRequestRejeitaDescontoAcimaDoLimite() {
        CupomRequest request = new CupomRequest(
                "PROMO10",
                new BigDecimal("100.01"),
                null
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void requestsValidosPassamNaValidacao() {
        assertTrue(validator.validate(
                new ClienteRequest("Ana Silva", "ana@example.com", "11999999999")
        ).isEmpty());
        assertTrue(validator.validate(
                new CupomRequest("PROMO10", new BigDecimal("10.00"), null)
        ).isEmpty());
        assertTrue(validator.validate(
                new EnvioCupomRequest(UUID.randomUUID(), UUID.randomUUID())
        ).isEmpty());
    }
}
