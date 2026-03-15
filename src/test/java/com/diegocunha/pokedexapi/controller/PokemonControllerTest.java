package com.diegocunha.pokedexapi.controller;

import com.diegocunha.pokedexapi.dto.PokemonPageResponse;
import com.diegocunha.pokedexapi.dto.PokemonResult;
import com.diegocunha.pokedexapi.service.PokemonService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class PokemonControllerTest {

    @Autowired WebApplicationContext wac;
    @MockitoBean PokemonService pokemonService;

    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
    }

    @Test
    void listPokemon_defaultParams_returns200() throws Exception {
        when(pokemonService.getPokemonPage(0, 20))
                .thenReturn(new PokemonPageResponse(1302, List.of(), true));

        mockMvc.perform(get("/api/v1/pokemon"))
                .andExpect(status().isOk());

        verify(pokemonService).getPokemonPage(0, 20);
    }

    @Test
    void listPokemon_customParams_returns200() throws Exception {
        when(pokemonService.getPokemonPage(40, 10))
                .thenReturn(new PokemonPageResponse(1302, List.of(), true));

        mockMvc.perform(get("/api/v1/pokemon?offset=40&limit=10"))
                .andExpect(status().isOk());

        verify(pokemonService).getPokemonPage(40, 10);
    }

    @Test
    void listPokemon_responseBody_matchesExpectedShape() throws Exception {
        var results = List.of(new PokemonResult(1), new PokemonResult(2));
        when(pokemonService.getPokemonPage(0, 20))
                .thenReturn(new PokemonPageResponse(1302, results, true));

        mockMvc.perform(get("/api/v1/pokemon"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1302))
                .andExpect(jsonPath("$.hasNext").value(true))
                .andExpect(jsonPath("$.results[0].number").value(1))
                .andExpect(jsonPath("$.results[1].number").value(2));
    }

    @Test
    void listPokemon_negativeOffset_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/pokemon?offset=-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void listPokemon_limitZero_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/pokemon?limit=0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void listPokemon_limitOverMax_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/pokemon?limit=101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
