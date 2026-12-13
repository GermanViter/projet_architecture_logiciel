package com.rpg.api.hero;

import com.rpg.api.BearerToken;
import com.rpg.application.hero.CreateHeroCommand;
import com.rpg.application.hero.CreateHeroOutput;
import com.rpg.application.hero.CreateHeroUseCase;
import com.rpg.application.hero.GetHeroDetailsCommand;
import com.rpg.application.hero.GetHeroDetailsUseCase;
import com.rpg.application.hero.HeroDetailsOutput;
import com.rpg.application.hero.ListHeroesCommand;
import com.rpg.application.hero.ListHeroesUseCase;
import com.rpg.domain.hero.role.CharacterRole;
import com.rpg.domain.hero.role.Ranger;
import com.rpg.domain.hero.role.Warrior;
import com.rpg.domain.hero.species.Species;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

@Path("/heroes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public final class HeroResource {

    private final CreateHeroUseCase createHeroUseCase;
    private final ListHeroesUseCase listHeroes;
    private final GetHeroDetailsUseCase getHeroDetails;

    @Inject
    public HeroResource(CreateHeroUseCase createHeroUseCase, ListHeroesUseCase listHeroes, GetHeroDetailsUseCase getHeroDetails) {
        this.createHeroUseCase = createHeroUseCase;
        this.listHeroes = listHeroes;
        this.getHeroDetails = getHeroDetails;
    }

    @POST
    public Response createHero(@Valid @NotNull CreateHeroRequest request,
                               @HeaderParam(HttpHeaders.AUTHORIZATION) String authorization) {
        String playerId = BearerToken.extractFrom(authorization);

        Species species = parseSpecies(request.species);
        CharacterRole role = parseRole(request.role);

        CreateHeroCommand command = new CreateHeroCommand(
                request.name,
                species,
                role,
                request.abilityScores,
                playerId
        );

        CreateHeroOutput output = createHeroUseCase.execute(command);

        return Response
                .created(UriBuilder.fromResource(HeroResource.class)
                        .path(output.name().getName())
                        .build())
                .build();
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

    private Species parseSpecies(String species) {
        try {
            return Species.valueOf(species.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid species: " + species);
        }
    }

    private CharacterRole parseRole(String role) {
        return switch (role.toUpperCase()) {
            case "WARRIOR" -> new Warrior();
            case "RANGER" -> new Ranger();
            default -> throw new IllegalArgumentException("Invalid role: " + role);
        };
    }
}