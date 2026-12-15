package com.rpg.api.equipment;

import com.rpg.api.BearerToken;
import com.rpg.application.equipment.EquipmentOutput;
import com.rpg.application.equipment.GetEquipmentCatalogueCommand;
import com.rpg.application.equipment.GetEquipmentCatalogueUseCase;
import com.rpg.application.equipment.GetEquipmentDetailsCommand;
import com.rpg.application.equipment.GetEquipmentDetailsUseCase;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/equipment")
@Produces(MediaType.APPLICATION_JSON)
public final class EquipmentResource {
    private final GetEquipmentCatalogueUseCase getEquipmentCatalogue;
    private final GetEquipmentDetailsUseCase getEquipmentDetails;

    @Inject
    public EquipmentResource(GetEquipmentCatalogueUseCase getEquipmentCatalogue,
                             GetEquipmentDetailsUseCase getEquipmentDetails) {
        this.getEquipmentCatalogue = getEquipmentCatalogue;
        this.getEquipmentDetails = getEquipmentDetails;
    }

    @GET
    public Response getEquipmentCatalogue(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization) {
        List<EquipmentOutput> output = getEquipmentCatalogue.execute(
                new GetEquipmentCatalogueCommand(BearerToken.extractFrom(authorization)));
        return Response.ok(output).build();
    }

    @GET
    @Path("{equipmentId}")
    public Response getEquipmentDetails(@PathParam("equipmentId") String equipmentId,
                                        @HeaderParam(HttpHeaders.AUTHORIZATION) String authorization) {
        EquipmentOutput output = getEquipmentDetails.execute(new GetEquipmentDetailsCommand(
                BearerToken.extractFrom(authorization), equipmentId));
        return Response.ok(output).build();
    }
}
