package com.rpg.api.hero;

import com.rpg.api.ErrorResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.stream.Collectors;

@Provider
public final class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {
    private static final String ERROR_CODE = "INVALID_REQUEST";
    private static final String VIOLATION_SEPARATOR = "; ";

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(ERROR_CODE, describeEveryViolation(exception)))
                .build();
    }

    private static String describeEveryViolation(ConstraintViolationException exception) {
        return exception.getConstraintViolations().stream()
                .map(ValidationExceptionMapper::describe)
                .sorted()
                .collect(Collectors.joining(VIOLATION_SEPARATOR));
    }

    private static String describe(ConstraintViolation<?> violation) {
        return violation.getPropertyPath() + ": " + violation.getMessage();
    }
}
