package com.diegocunha.pokedexapi.client.dto;

import java.util.List;

public record PokeApiPageResponse(
        int count,
        String next,
        String previous,
        List<PokeApiPokemonEntry> results
) {
}
