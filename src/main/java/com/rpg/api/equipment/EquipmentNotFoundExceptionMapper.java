package com.rpg.api.equipment;

import com.rpg.api.ErrorResponse;
import com.rpg.domain.item.exceptions.EquipmentNotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class EquipmentNotFoundExceptionMapper
        implements ExceptionMapper<EquipmentNotFoundException> {
    private static final String ERROR_CODE = "EQUIPMENT_NOT_FOUND";

    @Override
    public Response toResponse(EquipmentNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(ERROR_CODE, exception.getMessage()))
                .build();
    }
}