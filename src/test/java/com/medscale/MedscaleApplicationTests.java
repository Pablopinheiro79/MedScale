package com.medscale;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

@SpringBootTest
class MedscaleApplicationTests {

	@Test
	@Transactional
	void deveGerarIdEConsultarMedico(@Autowired MedicoRepository medicos,
			@Autowired EntityManager entityManager) {
		Medico salvo = medicos.saveAndFlush(new Medico("Teste", "987654-CE", "Cardiologia"));
		assertTrue(salvo.getId() > 0);
		entityManager.clear();
		assertEquals("987654-CE", medicos.findById(salvo.getId()).orElseThrow().getCrm());
	}

	@Test
	@Transactional
	void deveProtegerCrmPorUf(@Autowired MedicoRepository medicos) {
		medicos.saveAndFlush(new Medico("Teste", "987653-CE", "Cardiologia"));
		assertTrue(medicos.existsByCrm("987653-ce"));
		assertFalse(medicos.existsByCrm("987653-SP"));
		var erro = assertThrows(DataIntegrityViolationException.class, () ->
				medicos.saveAndFlush(new Medico("Outro", " 987653-ce ", "Pediatria")));
		assertTrue(erro.getCause() instanceof org.hibernate.exception.ConstraintViolationException causa
				&& "ux_medicos_crm".equals(causa.getConstraintName()));
	}

	@Test
	void contextLoads() {
	}

}
