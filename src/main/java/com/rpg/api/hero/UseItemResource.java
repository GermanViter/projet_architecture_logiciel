package com.rpg.api.hero;

import com.rpg.api.BearerToken;
import com.rpg.api.ErrorResponse;
import com.rpg.application.hero.UseItemCommand;
import com.rpg.application.hero.UseItemOutput;
import com.rpg.application.hero.UseItemUseCase;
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
public final class UseItemResource {
    private final UseItemUseCase useItem;

    @Inject
    public UseItemResource(UseItemUseCase useItem) {
        this.useItem = useItem;
    }

    @POST
    @Path("{heroId}/item-uses")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response useItem(@PathParam("heroId") String heroId,
                             @HeaderParam(HttpHeaders.AUTHORIZATION) String authorization,
                             @Valid UseItemRequest request) {
        if (request == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("INVALID_REQUEST", "Request body is required"))
                    .build();
        }
        UseItemOutput output = useItem.execute(new UseItemCommand(
                BearerToken.extractFrom(authorization),
                heroId,
                request.equipmentId()));

        return Response.ok(output).build();
    }
}