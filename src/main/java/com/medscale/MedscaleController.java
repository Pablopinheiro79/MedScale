package com.medscale;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MedscaleController {

    private final MedicoRepository medicoRepository;
    private final HospitalRepository hospitalRepository;

    public MedscaleController(MedicoRepository medicoRepository,
            HospitalRepository hospitalRepository) {
        this.medicoRepository = medicoRepository;
        this.hospitalRepository = hospitalRepository;
    }

    @GetMapping("/")
    public String inicio() {
        return "MedScale em funcionamento!";
    }

    @GetMapping("/sobre")
    public String sobre() {
        return "MedScale - Gestão de plantões médicos";
    }

    @GetMapping("/status")
    public StatusAplicacao status() {
        return new StatusAplicacao("MedScale", true);
    }

    @GetMapping("/medicos")
    public List<Medico> listarMedicos() {
        return medicoRepository.findAll();
    }

    @GetMapping("/hospitais")
    public List<Hospital> listarHospitais() {
        return hospitalRepository.findAll();
    }

    @GetMapping("/plantoes")
    public List<PlantaoResposta> listarPlantoes() {
        Medico medico = new Medico(1L, "Ana Souza", "012345-CE", "Cardiologia");
        Hospital hospital = new Hospital(1L, "Hospital Exemplo", "Rua das Flores, 100");

        LocalDateTime inicio = LocalDateTime.of(2026, 12, 6, 19, 0);
        LocalDateTime termino = LocalDateTime.of(2026, 12, 7, 7, 0);

        Plantao plantao = new Plantao(1L, medico, hospital, inicio, termino);
        return List.of(PlantaoResposta.de(plantao));
    }

}
