package com.rpg.api.equipment;

import com.rpg.api.BearerToken;
import com.rpg.application.equipment.EquipmentOutput;
import com.rpg.application.equipment.GetEquipmentDetailsCommand;
import com.rpg.application.equipment.GetEquipmentDetailsUseCase;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/equipment")
public final class EquipmentResource {
    private final GetEquipmentDetailsUseCase getEquipmentDetails;

    @Inject
    public EquipmentResource(GetEquipmentDetailsUseCase getEquipmentDetails) {
        this.getEquipmentDetails = getEquipmentDetails;
    }

    @GET
    @Path("{equipmentId}")
    public Response getEquipmentDetails(@PathParam("equipmentId") String equipmentId,
                                        @HeaderParam(HttpHeaders.AUTHORIZATION) String authorization) {
        EquipmentOutput output = getEquipmentDetails.execute(new GetEquipmentDetailsCommand(
                BearerToken.extractFrom(authorization), equipmentId));
        return Response.ok(output, MediaType.APPLICATION_JSON).build();
    }
}