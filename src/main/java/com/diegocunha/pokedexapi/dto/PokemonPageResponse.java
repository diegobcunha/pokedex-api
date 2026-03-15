package com.diegocunha.pokedexapi.dto;

import java.util.List;

public record PokemonPageResponse(
        long count,
        List<PokemonResult> results,
        boolean hasNext
) {
}
