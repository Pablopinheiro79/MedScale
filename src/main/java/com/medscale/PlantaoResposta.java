package com.medscale;

import java.time.LocalDateTime;

public record PlantaoResposta(
        long id,
        Medico medico,
        Hospital hospital,
        LocalDateTime inicio,
        LocalDateTime termino,
        long duracaoEmMinutos) {

    public static PlantaoResposta de(Plantao plantao) {
        return new PlantaoResposta(
                plantao.getId(),
                plantao.getMedico(),
                plantao.getHospital(),
                plantao.getInicio(),
                plantao.getTermino(),
                plantao.calcularDuracaoEmMinutos());
    }
}