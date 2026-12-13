package com.rpg.api.hero;

import com.rpg.api.ErrorResponse;
import com.rpg.domain.hero.exceptions.HeroNotOwnedByPlayerException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class HeroNotOwnedByPlayerExceptionMapper implements ExceptionMapper<HeroNotOwnedByPlayerException> {
    private static final String ERROR_CODE = "FORBIDDEN";

    @Override
    public Response toResponse(HeroNotOwnedByPlayerException exception) {
        return Response.status(Response.Status.FORBIDDEN)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(ERROR_CODE, exception.getMessage()))
                .build();
    }
}