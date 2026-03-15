package com.diegocunha.pokedexapi.repository;

import com.diegocunha.pokedexapi.model.PokemonEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PokemonRepository extends JpaRepository<PokemonEntity, Integer> {
}
