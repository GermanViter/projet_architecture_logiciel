package com.rpg.api.hero;

import com.rpg.api.BearerToken;
import com.rpg.application.hero.GetHeroDetailsCommand;
import com.rpg.application.hero.GetHeroDetailsUseCase;
import com.rpg.application.hero.HeroDetailsOutput;
import com.rpg.application.hero.ListHeroesCommand;
import com.rpg.application.hero.ListHeroesUseCase;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/heroes")
@Produces(MediaType.APPLICATION_JSON)
public final class HeroResource {
    private final ListHeroesUseCase listHeroes;
    private final GetHeroDetailsUseCase getHeroDetails;

    @Inject
    public HeroResource(ListHeroesUseCase listHeroes, GetHeroDetailsUseCase getHeroDetails) {
        this.listHeroes = listHeroes;
        this.getHeroDetails = getHeroDetails;
    }

    @GET
    public Response listHeroes(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization) {
        return Response.ok(
                listHeroes.execute(new ListHeroesCommand(BearerToken.extractFrom(authorization)))
        ).build();
    }

    @GET
    @Path("{heroId}")
    public Response getHeroDetails(@PathParam("heroId") String heroId,
                                   @HeaderParam(HttpHeaders.AUTHORIZATION) String authorization) {
        HeroDetailsOutput output = getHeroDetails.execute(
                new GetHeroDetailsCommand(BearerToken.extractFrom(authorization), heroId));
        return Response.ok(output).build();
    }
}