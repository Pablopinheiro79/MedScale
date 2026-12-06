package com.medscale;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class PlantaoTest {

    @Test
    void deveCalcularDuracaoDePlantaoQueTerminaNoDiaSeguinte() {
        Medico medico = new Medico(1L, "Ana Souza", "012345-CE", "Cardiologia");
        Hospital hospital = new Hospital(1L, "Hospital Exemplo", "Rua das Flores, 100");
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 6, 19, 0);
        LocalDateTime termino = LocalDateTime.of(2026, 12, 7, 7, 30);
        Plantao plantao = new Plantao(1L, medico, hospital, inicio, termino);

        assertEquals(750L, plantao.calcularDuracaoEmMinutos());
    }

    @Test
    void deveRejeitarHorariosInvalidos() {
        Medico medico = new Medico(1L, "Ana Souza", "012345-CE", "Cardiologia");
        Hospital hospital = new Hospital(1L, "Hospital Exemplo", "Rua das Flores, 100");
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 6, 19, 0);

        assertThrows(IllegalArgumentException.class,
                () -> new Plantao(1L, medico, hospital, inicio, inicio.minusHours(1)));

        assertThrows(IllegalArgumentException.class,
                () -> new Plantao(1L, medico, hospital, inicio, inicio));

        assertThrows(IllegalArgumentException.class,
                () -> new Plantao(1L, medico, hospital, null, inicio));

        assertThrows(IllegalArgumentException.class,
                () -> new Plantao(1L, medico, hospital, inicio, null));
    }

}
