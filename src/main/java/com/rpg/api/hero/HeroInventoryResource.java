package com.rpg.api.hero;

import com.rpg.api.BearerToken;
import com.rpg.api.ErrorResponse;
import com.rpg.application.hero.AddItemToInventoryCommand;
import com.rpg.application.hero.AddItemToInventoryUseCase;
import com.rpg.application.hero.HeroInventoryOutput;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/heroes")
@Produces(MediaType.APPLICATION_JSON)
public final class HeroInventoryResource {
    private final AddItemToInventoryUseCase addItemToInventory;

    @Inject
    public HeroInventoryResource(AddItemToInventoryUseCase addItemToInventory) {
        this.addItemToInventory = addItemToInventory;
    }

    @POST
    @Path("{heroId}/inventory")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addItemToInventory(@PathParam("heroId") String heroId,
                                        @HeaderParam(HttpHeaders.AUTHORIZATION) String authorization,
                                        @Valid AddItemRequest request) {
        if (request == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("INVALID_REQUEST", "Request body is required"))
                    .build();
        }
        HeroInventoryOutput output = addItemToInventory.execute(new AddItemToInventoryCommand(
                BearerToken.extractFrom(authorization),
                heroId,
                request.equipmentId()));

        return Response.status(Response.Status.CREATED).entity(output).build();
    }
}