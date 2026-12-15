package com.rpg.api.hero;

import com.rpg.api.ErrorResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotBlank;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static com.google.common.truth.Truth.assertThat;

class ValidationExceptionMapperTest {
    private static final String BLANK = "";
    private static final int BAD_REQUEST = 400;

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private final ValidationExceptionMapper mapper = new ValidationExceptionMapper();

    record TwoFieldRequest(@NotBlank String pseudonym, @NotBlank String email) {}

    @Test
    void toResponse_twoInvalidFields_reportsEveryViolationWithItsField() {
        Set<ConstraintViolation<TwoFieldRequest>> violations = validator.validate(new TwoFieldRequest(BLANK, BLANK));

        Response response = mapper.toResponse(new ConstraintViolationException(violations));

        ErrorResponse body = (ErrorResponse) response.getEntity();
        assertThat(response.getStatus()).isEqualTo(BAD_REQUEST);
        assertThat(body.description()).startsWith("email: ");
        assertThat(body.description()).contains("; pseudonym: ");
    }
}
