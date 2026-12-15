package com.rpg.api.hero;

import com.rpg.api.ErrorResponse;
import com.rpg.domain.hero.exceptions.InvalidCharacteristicException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class InvalidCharacteristicExceptionMapper implements ExceptionMapper<InvalidCharacteristicException> {
    private static final int UNPROCESSABLE_ENTITY_STATUS = 422;
    private static final String ERROR_CODE = "INVALID_ABILITY_SCORE";

    @Override
    public Response toResponse(InvalidCharacteristicException exception) {
        return Response.status(UNPROCESSABLE_ENTITY_STATUS)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(ERROR_CODE, exception.getMessage()))
                .build();
    }
}
