package com.diegocunha.pokedexapi.controller;

import com.diegocunha.pokedexapi.dto.PokemonPageResponse;
import com.diegocunha.pokedexapi.service.PokemonService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/pokemon")
@RequiredArgsConstructor
@Validated
public class PokemonController {

    private final PokemonService pokemonService;

    @GetMapping
    public ResponseEntity<PokemonPageResponse> listPokemon(
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "offset must be >= 0")
            int offset,

            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "limit must be >= 1")
            @Max(value = 100, message = "limit must be <= 100")
            int limit) {

        return ResponseEntity.ok(pokemonService.getPokemonPage(offset, limit));
    }
}
