package com.medscale;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlantaoRepository extends JpaRepository<Plantao, Long> {

    @Override
    @EntityGraph(attributePaths = {"medico", "hospital"})
    List<Plantao> findAll();
}
