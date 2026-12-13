package com.rpg.api.hero;

import com.rpg.domain.hero.exceptions.CharacterNameNotValidException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class CharacterNameNotValidExceptionMapper implements ExceptionMapper<CharacterNameNotValidException> {
    private static final int UNPROCESSABLE_ENTITY_STATUS = 422;

    @Override
    public Response toResponse(CharacterNameNotValidException exception) {
        return Response.status(UNPROCESSABLE_ENTITY_STATUS)
                .type(MediaType.TEXT_PLAIN)
                .entity("{\"error\": \"INVALID_HERO_NAME\", \"description\": \"" + exception.getMessage() + "\"}")
                .build();
    }
}