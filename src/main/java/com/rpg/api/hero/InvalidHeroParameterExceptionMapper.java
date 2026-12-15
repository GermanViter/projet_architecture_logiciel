package com.rpg.api.hero;

import com.rpg.api.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class InvalidHeroParameterExceptionMapper implements ExceptionMapper<InvalidHeroParameterException> {
    private static final String ERROR_CODE = "INVALID_REQUEST";

    @Override
    public Response toResponse(InvalidHeroParameterException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(ERROR_CODE, exception.getMessage()))
                .build();
    }
}
