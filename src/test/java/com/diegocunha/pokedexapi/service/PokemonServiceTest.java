package com.diegocunha.pokedexapi.service;

import com.diegocunha.pokedexapi.client.PokeApiClient;
import com.diegocunha.pokedexapi.client.dto.PokeApiPageResponse;
import com.diegocunha.pokedexapi.client.dto.PokeApiPokemonEntry;
import com.diegocunha.pokedexapi.dto.PokemonPageResponse;
import com.diegocunha.pokedexapi.model.PokemonEntity;
import com.diegocunha.pokedexapi.repository.PokemonRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PokemonServiceTest {

    @Mock PokemonRepository repository;
    @Mock PokeApiClient pokeApiClient;

    @InjectMocks PokemonService service;

    @Test
    void getPokemonPage_whenDbIsEmpty_seedsFromPokeApiAndReturnsPage() {
        var entries = List.of(
                new PokeApiPokemonEntry("bulbasaur", "https://pokeapi.co/api/v2/pokemon/1/"),
                new PokeApiPokemonEntry("ivysaur",   "https://pokeapi.co/api/v2/pokemon/2/")
        );
        var apiResponse = new PokeApiPageResponse(2, null, null, entries);
        var entities = List.of(
                PokemonEntity.builder().id(1).name("bulbasaur").build(),
                PokemonEntity.builder().id(2).name("ivysaur").build()
        );

        when(repository.count()).thenReturn(0L, 2L);
        when(pokeApiClient.fetchAll()).thenReturn(apiResponse);
        when(repository.saveAll(any())).thenReturn(entities);
        when(repository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(entities));

        PokemonPageResponse response = service.getPokemonPage(0, 20);

        verify(pokeApiClient).fetchAll();
        verify(repository).saveAll(any());
        assertThat(response.count()).isEqualTo(2);
        assertThat(response.results()).hasSize(2);
        assertThat(response.results().get(0).number()).isEqualTo(1);
    }

    @Test
    void getPokemonPage_whenDbIsPopulated_doesNotCallPokeApi() {
        var entities = List.of(PokemonEntity.builder().id(1).name("bulbasaur").build());

        when(repository.count()).thenReturn(1L);
        when(repository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(entities));

        service.getPokemonPage(0, 20);

        verify(pokeApiClient, never()).fetchAll();
    }

    @Test
    void getPokemonPage_hasNextTrue_whenMoreItemsExist() {
        var entities = List.of(PokemonEntity.builder().id(1).name("bulbasaur").build());

        when(repository.count()).thenReturn(1302L);
        when(repository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(entities));

        PokemonPageResponse response = service.getPokemonPage(0, 20);

        assertThat(response.hasNext()).isTrue();
    }

    @Test
    void getPokemonPage_hasNextFalse_whenOnLastPage() {
        var entities = List.of(PokemonEntity.builder().id(1).name("bulbasaur").build());

        when(repository.count()).thenReturn(20L);
        when(repository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(entities));

        PokemonPageResponse response = service.getPokemonPage(0, 20);

        assertThat(response.hasNext()).isFalse();
    }
}
