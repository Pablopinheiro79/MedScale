package com.medscale;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MedscaleController.class)
class MedscaleControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private MedicoRepository medicoRepository;

    @MockitoBean
    private HospitalRepository hospitalRepository;

    @MockitoBean
    private PlantaoRepository plantaoRepository;

    @Test
    void deveRetornarStatusDaAplicacao() throws Exception {
        mockMvc.perform(get("/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aplicacao").value("MedScale"))
                .andExpect(jsonPath("$.online").value(true));
    }

    @Test
    void deveCadastrarMedico() throws Exception {
        Medico salvo = new Medico(42L, "Ana Souza", "123456-CE", "Cardiologia");
        when(medicoRepository.save(argThat((Medico m) -> m.getId() == 0
                && salvo.getNome().equals(m.getNome()) && salvo.getCrm().equals(m.getCrm())
                && salvo.getEspecialidade().equals(m.getEspecialidade())))).thenReturn(salvo);
        mockMvc.perform(post("/medicos").contentType("application/json").content("""
                {"nome":" Ana Souza ", "crm":"123456-CE", "especialidade":"Cardiologia"}
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.nome").value("Ana Souza"));
    }

    @Test
    void deveRecusarCrmJaCadastrado() throws Exception {
        when(medicoRepository.existsByCrm("123456-CE")).thenReturn(true);
        mockMvc.perform(post("/medicos").contentType("application/json").content("""
                {"nome":"Maria", "crm":" 123456-ce ", "especialidade":"Pediatria"}
                """))
                .andExpect(status().isConflict());
        verify(medicoRepository, never()).save(any(Medico.class));
    }

    @Test
    void deveRecusarCadastroIncompleto() throws Exception {
        for (String corpo : List.of("{}", """
                {"nome":"Ana Souza", "crm":"  ", "especialidade":"Cardiologia"}
                """)) {
            mockMvc.perform(post("/medicos").contentType("application/json").content(corpo))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(medicoRepository);
    }

    @Test
    void deveBuscarMedicoPorId() throws Exception {
        Medico medico = new Medico(2L, "Ana Souza", "123456-CE", "Cardiologia");
        when(medicoRepository.findById(2L)).thenReturn(Optional.of(medico));

        mockMvc.perform(get("/medicos/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nome").value("Ana Souza"))
                .andExpect(jsonPath("$.crm").value("123456-CE"))
                .andExpect(jsonPath("$.especialidade").value("Cardiologia"));
    }

    @Test
    void deveAtualizarMedico() throws Exception {

        Medico medico = new Medico(
                2L, "Ana Souza", "123456-CE", "Cardiologia");

        when(medicoRepository.findById(2L))
                .thenReturn(Optional.of(medico));

        when(medicoRepository.existsByCrmAndIdNot("123456-CE", 2L))
                .thenReturn(false);

        when(medicoRepository.save(medico))
                .thenReturn(medico);
        mockMvc.perform(put("/medicos/2")
                .contentType("application/json")
                .content("""
                {
                    "nome": "Ana Souza",
                    "crm": "123456-CE",
                    "especialidade": "Neurologia"
                }
                """)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nome").value("Ana Souza"))
                .andExpect(jsonPath("$.crm").value("123456-CE"))
                .andExpect(jsonPath("$.especialidade").value("Neurologia"));
        verify(medicoRepository).save(medico);
    }

    @Test
    void deveRetornar404AoAtualizarMedicoInexistente() throws Exception {
        when(medicoRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/medicos/999").contentType("application/json").content("""
                {"nome":"Ana Souza", "crm":"123456-CE", "especialidade":"Neurologia"}
                """))
                .andExpect(status().isNotFound());

        verify(medicoRepository).findById(999L);
        verify(medicoRepository, never()).save(any(Medico.class));
    }

    @Test
    void deveRecusarAtualizacaoIncompleta() throws Exception {
        Medico medico = new Medico(2L, "Ana Souza", "123456-CE", "Cardiologia");
        when(medicoRepository.findById(2L)).thenReturn(Optional.of(medico));

        for (String corpo : List.of("{}", """
                {"nome":"Ana Souza", "crm":"123456-CE", "especialidade":"  "}
                """)) {
            mockMvc.perform(put("/medicos/2").contentType("application/json").content(corpo))
                    .andExpect(status().isBadRequest());
        }
        verify(medicoRepository, never()).save(any(Medico.class));
    }

    @Test
    void deveRecusarAtualizacaoComCrmDeOutroMedico() throws Exception {
        Medico medico = new Medico(2L, "Ana Souza", "123456-CE", "Cardiologia");
        when(medicoRepository.findById(2L)).thenReturn(Optional.of(medico));
        when(medicoRepository.existsByCrmAndIdNot("012345-CE", 2L)).thenReturn(true);

        mockMvc.perform(put("/medicos/2").contentType("application/json").content("""
                {"nome":"Ana Souza", "crm":" 012345-ce ", "especialidade":"Neurologia"}
                """))
                .andExpect(status().isConflict());

        verify(medicoRepository, never()).save(any(Medico.class));
    }

    @Test
    void deveRetornar404ParaMedicoInexistente() throws Exception {
        when(medicoRepository.findById(999L)).thenReturn(Optional.empty());
        mockMvc.perform(get("/medicos/999"))
                .andExpect(status().isNotFound());
        verify(medicoRepository).findById(999L);
    }

    @Test
    void deveListarMedicos() throws Exception {
        Medico medico = new Medico(1L, "Ana Souza", "012345-CE", "Cardiologia");
        when(medicoRepository.findAll()).thenReturn(List.of(medico));
        mockMvc.perform(get("/medicos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Ana Souza"))
                .andExpect(jsonPath("$[0].crm").value("012345-CE"))
                .andExpect(jsonPath("$[0].especialidade").value("Cardiologia"));
    }

    @Test
    void deveListarHospitais() throws Exception {
        Hospital hospital = new Hospital(1L, "Hospital Exemplo", "Rua das Flores, 100");
        when(hospitalRepository.findAll()).thenReturn(List.of(hospital));
        mockMvc.perform(get("/hospitais"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Hospital Exemplo"))
                .andExpect(jsonPath("$[0].endereco").value("Rua das Flores, 100"));
    }

    @Test
    void deveBuscarHospitalPorId() throws Exception {
        Hospital hospital = new Hospital(
                1L, "Hospital Exemplo", "Rua das Flores, 100");

        when(hospitalRepository.findById(1L))
                .thenReturn(Optional.of(hospital));
        mockMvc.perform(get("/hospitais/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Hospital Exemplo"))
                .andExpect(jsonPath("$.endereco").value("Rua das Flores, 100"));
    }

    @Test
    void deveRetornar404ParaHospitalInexistente() throws Exception {
        when(hospitalRepository.findById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/hospitais/999"))
                .andExpect(status().isNotFound());

        verify(hospitalRepository).findById(999L);
    }

    @Test
    void deveCadastrarHospital() throws Exception {
        Hospital salvo = new Hospital(42L, "Hospital São Lucas", "Rua das Flores, 100");
        when(hospitalRepository.save(argThat((Hospital h) -> h.getId() == 0
                && salvo.getNome().equals(h.getNome())
                && salvo.getEndereco().equals(h.getEndereco()))))
                .thenReturn(salvo);
        mockMvc.perform(post("/hospitais")
                .contentType("application/json")
                .content("""
                {"nome":" Hospital São Lucas ", "endereco":" Rua das Flores, 100 "}
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.nome").value("Hospital São Lucas"))
                .andExpect(jsonPath("$.endereco").value("Rua das Flores, 100"));
    }

    @Test
    void deveRejeitarHospitalComDadosIncompletos() throws Exception {
        mockMvc.perform(post("/hospitais")
                .contentType("application/json")
                .content("""
                {"nome":"Hospital São Lucas", "endereco":"   "}
                """))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(hospitalRepository);
    }

    @Test
    void deveRetornarListaVaziaSemPlantoes() throws Exception {
        when(plantaoRepository.findAll()).thenReturn(List.of());
        mockMvc.perform(get("/plantoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void deveListarPlantoes() throws Exception {
        Medico medico = new Medico(1L, "Ana Souza", "012345-CE", "Cardiologia");
        Hospital hospital = new Hospital(1L, "Hospital Exemplo", "Rua das Flores, 100");

        LocalDateTime inicio = LocalDateTime.of(2026, 12, 6, 19, 0);
        LocalDateTime termino = LocalDateTime.of(2026, 12, 7, 7, 0);

        Plantao plantao = new Plantao(1L, medico, hospital, inicio, termino);
        when(plantaoRepository.findAll()).thenReturn(List.of(plantao));

        mockMvc.perform(get("/plantoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].medico.nome").value("Ana Souza"))
                .andExpect(jsonPath("$[0].hospital.nome").value("Hospital Exemplo"))
                .andExpect(jsonPath("$[0].inicio").value("2026-12-06T19:00:00"))
                .andExpect(jsonPath("$[0].termino").value("2026-12-07T07:00:00"))
                .andExpect(jsonPath("$[0].duracaoEmMinutos").value(720));
    }

}
