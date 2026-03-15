package com.diegocunha.pokedexapi.service;

import com.diegocunha.pokedexapi.client.PokeApiClient;
import com.diegocunha.pokedexapi.client.dto.PokeApiPageResponse;
import com.diegocunha.pokedexapi.dto.PokemonPageResponse;
import com.diegocunha.pokedexapi.dto.PokemonResult;
import com.diegocunha.pokedexapi.model.PokemonEntity;
import com.diegocunha.pokedexapi.repository.OffsetBasedPageRequest;
import com.diegocunha.pokedexapi.repository.PokemonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PokemonService {

    private final PokemonRepository repository;
    private final PokeApiClient pokeApiClient;

    @Cacheable(value = "pokemon-pages", key = "#offset + '-' + #limit")
    public PokemonPageResponse getPokemonPage(int offset, int limit) {
        ensureSeeded();

        long total = repository.count();

        OffsetBasedPageRequest pageable = new OffsetBasedPageRequest(
                offset, limit, Sort.by("id").ascending()
        );
        Page<PokemonEntity> page = repository.findAll(pageable);

        List<PokemonResult> results = page.getContent().stream()
                .map(e -> new PokemonResult(e.getId(), e.getName()))
                .toList();

        boolean hasNext = (offset + limit) < total;

        return new PokemonPageResponse(total, results, hasNext);
    }

    private void ensureSeeded() {
        if (repository.count() > 0) return;
        PokeApiPageResponse remote = pokeApiClient.fetchAll();
        List<PokemonEntity> entities = remote.results().stream()
                .map(entry -> PokemonEntity.builder()
                        .id(extractId(entry.url()))
                        .name(entry.name())
                        .build())
                .toList();
        repository.saveAll(entities);
    }

    private int extractId(String url) {
        String trimmed = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        return Integer.parseInt(trimmed.substring(trimmed.lastIndexOf('/') + 1));
    }
}
