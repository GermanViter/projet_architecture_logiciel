package com.rpg.api.hero;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class InvalidHeroParameterExceptionMapper implements ExceptionMapper<IllegalArgumentException> {
    @Override
    public Response toResponse(IllegalArgumentException exception) {
        String message = exception.getMessage();
        String errorCode = "INVALID_REQUEST";
        if (message != null && message.startsWith("Invalid species")) {
            errorCode = "INVALID_REQUEST";
        } else if (message != null && message.startsWith("Invalid role")) {
            errorCode = "INVALID_REQUEST";
        }
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.TEXT_PLAIN)
                .entity("{\"error\": \"" + errorCode + "\", \"description\": \"" + message + "\"}")
                .build();
    }
}