package com.rpg.api.hero;

import com.rpg.api.ErrorResponse;
import com.rpg.domain.item.exceptions.InventoryFullException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class InventoryFullExceptionMapper
        implements ExceptionMapper<InventoryFullException> {
    private static final String ERROR_CODE = "INVENTORY_FULL";

    @Override
    public Response toResponse(InventoryFullException exception) {
        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(ERROR_CODE, exception.getMessage()))
                .build();
    }
}