package com.medscale;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MedscaleController.class)
class MedscaleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveRetornarStatusDaAplicacao() throws Exception {
        mockMvc.perform(get("/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aplicacao").value("MedScale"))
                .andExpect(jsonPath("$.online").value(true));
    }

    @Test
    void deveListarMedicos() throws Exception {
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
        mockMvc.perform(get("/hospitais"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Hospital Exemplo"))
                .andExpect(jsonPath("$[0].endereco").value("Rua das Flores, 100"));
    }

    @Test
    void deveListarPlantoes() throws Exception {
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
