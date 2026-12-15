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
import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.role.CharacterRole;
import com.rpg.domain.hero.role.Cleric;
import com.rpg.domain.hero.role.Mage;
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

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

@Path("/heroes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public final class HeroResource {
    private static final Map<String, Supplier<CharacterRole>> ROLES = Map.of(
            "WARRIOR", Warrior::new,
            "RANGER", Ranger::new,
            "MAGE", Mage::new,
            "CLERIC", Cleric::new
    );

    private final CreateHeroUseCase createHeroUseCase;
    private final ListHeroesUseCase listHeroes;
    private final GetHeroDetailsUseCase getHeroDetails;
    private final ConnectedPlayerFinder connectedPlayers;

    @Inject
    public HeroResource(CreateHeroUseCase createHeroUseCase, ListHeroesUseCase listHeroes,
                        GetHeroDetailsUseCase getHeroDetails, ConnectedPlayerFinder connectedPlayers) {
        this.createHeroUseCase = createHeroUseCase;
        this.listHeroes = listHeroes;
        this.getHeroDetails = getHeroDetails;
        this.connectedPlayers = connectedPlayers;
    }

    @POST
    public Response createHero(@Valid @NotNull CreateHeroRequest request,
                               @HeaderParam(HttpHeaders.AUTHORIZATION) String authorization) {
        String playerId = connectedPlayers.findPlayerId(BearerToken.extractFrom(authorization));

        Species species = parseSpecies(request.species);
        CharacterRole role = parseRole(request.heroClass);

        CreateHeroCommand command = new CreateHeroCommand(
                request.name,
                species,
                role,
                parseAbilities(request.abilities),
                playerId
        );

        CreateHeroOutput output = createHeroUseCase.execute(command);

        return Response
                .created(UriBuilder.fromResource(HeroResource.class)
                        .path(output.id().getValue())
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
            return Species.valueOf(species.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidHeroParameterException("species", species);
        }
    }

    private Map<Characteristics, Integer> parseAbilities(Map<String, Integer> abilities) {
        Map<Characteristics, Integer> abilityScores = new EnumMap<>(Characteristics.class);
        abilities.forEach((ability, score) -> abilityScores.put(parseAbility(ability), score));
        return abilityScores;
    }

    private Characteristics parseAbility(String ability) {
        try {
            return Characteristics.valueOf(ability.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidHeroParameterException("ability", ability);
        }
    }

    private CharacterRole parseRole(String role) {
        return Optional.ofNullable(ROLES.get(role.toUpperCase(Locale.ROOT)))
                .map(Supplier::get)
                .orElseThrow(() -> new InvalidHeroParameterException("role", role));
    }
}