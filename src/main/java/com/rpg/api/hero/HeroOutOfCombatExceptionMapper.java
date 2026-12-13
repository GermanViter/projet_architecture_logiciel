package com.rpg.api.hero;

import com.rpg.api.ErrorResponse;
import com.rpg.domain.hero.exceptions.HeroOutOfCombatException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class HeroOutOfCombatExceptionMapper
        implements ExceptionMapper<HeroOutOfCombatException> {
    private static final String ERROR_CODE = "HERO_OUT_OF_COMBAT";

    @Override
    public Response toResponse(HeroOutOfCombatException exception) {
        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(ERROR_CODE, exception.getMessage()))
                .build();
    }
}