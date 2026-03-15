package com.diegocunha.pokedexapi.client;

import com.diegocunha.pokedexapi.client.dto.PokeApiPageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class PokeApiClient {

    private static final String BASE_URL = "https://pokeapi.co/api/v2";
    private static final int FETCH_LIMIT = 10_000;

    private final RestClient restClient;

    public PokeApiPageResponse fetchAll() {
        return restClient.get()
                .uri(BASE_URL + "/pokemon?offset=0&limit=" + FETCH_LIMIT)
                .retrieve()
                .body(PokeApiPageResponse.class);
    }
}
