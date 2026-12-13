package com.rpg.api.hero;

import com.rpg.domain.hero.exceptions.DuplicateHeroNameException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class DuplicateHeroNameExceptionMapper implements ExceptionMapper<DuplicateHeroNameException> {
    @Override
    public Response toResponse(DuplicateHeroNameException exception) {
        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.TEXT_PLAIN)
                .entity("{\"error\": \"HERO_NAME_TAKEN\", \"description\": \"" + exception.getMessage() + "\"}")
                .build();
    }
}