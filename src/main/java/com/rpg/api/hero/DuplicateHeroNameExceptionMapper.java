package com.rpg.api.hero;

import com.rpg.api.ErrorResponse;
import com.rpg.domain.hero.exceptions.DuplicateHeroNameException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class DuplicateHeroNameExceptionMapper implements ExceptionMapper<DuplicateHeroNameException> {
    private static final String ERROR_CODE = "HERO_NAME_TAKEN";

    @Override
    public Response toResponse(DuplicateHeroNameException exception) {
        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(ERROR_CODE, exception.getMessage()))
                .build();
    }
}
