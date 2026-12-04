package com.medscale;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MedscaleController {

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
        Medico medico = new Medico(1L, "Ana Souza", "012345-CE", "Cardiologia");
        return List.of(medico);
    }

    @GetMapping("/hospitais")
    public List<Hospital> listarHospitais() {
        Hospital hospital = new Hospital(1L, "Hospital Exemplo", "Rua das Flores, 100");
        return List.of(hospital);
    }

}
