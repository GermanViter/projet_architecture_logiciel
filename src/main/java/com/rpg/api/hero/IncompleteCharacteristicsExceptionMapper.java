package com.rpg.api.hero;

import com.rpg.domain.hero.exceptions.IncompleteCharacteristicsException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class IncompleteCharacteristicsExceptionMapper implements ExceptionMapper<IncompleteCharacteristicsException> {
    @Override
    public Response toResponse(IncompleteCharacteristicsException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.TEXT_PLAIN)
                .entity("{\"error\": \"INVALID_REQUEST\", \"description\": \"" + exception.getMessage() + "\"}")
                .build();
    }
}