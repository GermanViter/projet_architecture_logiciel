package com.rpg.api.hero;

import com.rpg.api.BearerToken;
import com.rpg.application.hero.ListHeroesCommand;
import com.rpg.application.hero.ListHeroesUseCase;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/heroes")
@Produces(MediaType.APPLICATION_JSON)
public final class HeroResource {
    private final ListHeroesUseCase listHeroes;

    @Inject
    public HeroResource(ListHeroesUseCase listHeroes) {
        this.listHeroes = listHeroes;
    }

    @GET
    public Response listHeroes(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization) {
        return Response.ok(
                listHeroes.execute(new ListHeroesCommand(BearerToken.extractFrom(authorization)))
        ).build();
    }
}