package com.rpg.api.equipment;

import com.rpg.api.BearerToken;
import com.rpg.application.equipment.EquipmentOutput;
import com.rpg.application.equipment.GetEquipmentCatalogueCommand;
import com.rpg.application.equipment.GetEquipmentCatalogueUseCase;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/equipment")
@Produces(MediaType.APPLICATION_JSON)
public final class EquipmentResource {
    private final GetEquipmentCatalogueUseCase getEquipmentCatalogue;

    @Inject
    public EquipmentResource(GetEquipmentCatalogueUseCase getEquipmentCatalogue) {
        this.getEquipmentCatalogue = getEquipmentCatalogue;
    }

    @GET
    public Response getEquipmentCatalogue(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization) {
        List<EquipmentOutput> output = getEquipmentCatalogue.execute(
                new GetEquipmentCatalogueCommand(BearerToken.extractFrom(authorization)));
        return Response.ok(output).build();
    }
}