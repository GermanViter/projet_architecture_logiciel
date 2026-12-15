package com.rpg.api.hero;

import com.rpg.api.ErrorResponse;
import com.rpg.domain.item.exceptions.ItemNotOwnedException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class ItemNotInInventoryExceptionMapper
        implements ExceptionMapper<ItemNotOwnedException> {
    private static final String ERROR_CODE = "ITEM_NOT_IN_INVENTORY";

    @Override
    public Response toResponse(ItemNotOwnedException exception) {
        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(ERROR_CODE, exception.getMessage()))
                .build();
    }
}