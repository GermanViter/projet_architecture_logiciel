package com.rpg.api.hero;

import com.rpg.api.ErrorResponse;
import com.rpg.domain.item.exceptions.ItemNotUsableException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class ItemNotUsableExceptionMapper
        implements ExceptionMapper<ItemNotUsableException> {
    private static final String ERROR_CODE = "ITEM_NOT_USABLE";

    @Override
    public Response toResponse(ItemNotUsableException exception) {
        return Response.status(Response.Status.UNPROCESSABLE_ENTITY)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(ERROR_CODE, exception.getMessage()))
                .build();
    }
}