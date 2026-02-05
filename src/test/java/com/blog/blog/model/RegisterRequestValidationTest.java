package com.blog.blog.model;

import com.blog.blog.model.dto.RegisterRequest;
import jakarta.validation.*;
import org.junit.jupiter.api.*;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RegisterRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setup() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldFail_whenPasswordTooShort() {
        RegisterRequest r = new RegisterRequest();
        r.username = "jan";
        r.email = "jan@test.com";
        r.password = "123";

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(r);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldPass_whenDataCorrect() {
        RegisterRequest r = new RegisterRequest();
        r.username = "jan";
        r.email = "jan@test.com";
        r.password = "Secret123!";

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(r);

        assertTrue(violations.isEmpty());
    }
}
