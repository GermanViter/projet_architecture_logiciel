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
    static final int UNPROCESSABLE_ENTITY = 422;
    private static final String ERROR_CODE = "ITEM_NOT_USABLE";

    @Override
    public Response toResponse(ItemNotUsableException exception) {
        return Response.status(UNPROCESSABLE_ENTITY)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(ERROR_CODE, exception.getMessage()))
                .build();
    }
}