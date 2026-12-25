package com.medscale;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MedscaleController {

    private final MedicoRepository medicoRepository;
    private final HospitalRepository hospitalRepository;
    private final PlantaoRepository plantaoRepository;

    public MedscaleController(MedicoRepository medicoRepository,
            HospitalRepository hospitalRepository, PlantaoRepository plantaoRepository) {
        this.medicoRepository = medicoRepository;
        this.hospitalRepository = hospitalRepository;
        this.plantaoRepository = plantaoRepository;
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

    @GetMapping("/medicos/{id}")
    public ResponseEntity<Medico> buscarMedicoPorId(@PathVariable long id) {
        return ResponseEntity.of(medicoRepository.findById(id));
    }

    @PostMapping("/medicos")
    public ResponseEntity<Medico> cadastrarMedico(@RequestBody MedicoCadastro cadastro) {
        if (!cadastro.completo()) {
            return ResponseEntity.badRequest().build();
        }
        String crm = cadastro.crm().strip().toUpperCase(Locale.ROOT);
        if (medicoRepository.existsByCrm(crm)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        Medico medico = new Medico(cadastro.nome().strip(), crm, cadastro.especialidade().strip());
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(medicoRepository.save(medico));
        } catch (DataIntegrityViolationException erro) {
            // Outro pedido pode ter gravado o mesmo CRM após a consulta.
            if (erro.getCause() instanceof ConstraintViolationException violacao
                    && "ux_medicos_crm".equals(violacao.getConstraintName())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            throw erro;
        }
    }

    @PutMapping("/medicos/{id}")
    public ResponseEntity<Medico> atualizarMedico(
            @PathVariable long id,
            @RequestBody MedicoCadastro cadastro) {

        Optional<Medico> medicoEncontrado = medicoRepository.findById(id);

        if (medicoEncontrado.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        if (!cadastro.completo()) {
            return ResponseEntity.badRequest().build();
        }

        String crm = cadastro.crm().strip().toUpperCase(Locale.ROOT);

        if (medicoRepository.existsByCrmAndIdNot(crm, id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        Medico medico = medicoEncontrado.get();

        medico.atualizarDados(
                cadastro.nome().strip(),
                crm,
                cadastro.especialidade().strip()
        );

        Medico medicoAtualizado = medicoRepository.save(medico);

        return ResponseEntity.ok(medicoAtualizado);
    }

    @GetMapping("/hospitais")
    public List<Hospital> listarHospitais() {
        return hospitalRepository.findAll();
    }

    @GetMapping("/hospitais/{id}")
    public ResponseEntity<Hospital> buscarHospitalPorId(@PathVariable Long id) {
        return ResponseEntity.of(hospitalRepository.findById(id));
    }

    @PostMapping("/hospitais")
    public ResponseEntity<Hospital> cadastrarHospital(@RequestBody HospitalCadastro cadastro) {
        if (!cadastro.completo()) {
            return ResponseEntity.badRequest().build();
        }
        Hospital hospital = new Hospital(
                cadastro.nome().strip(),
                cadastro.endereco().strip()
        );

        Hospital hospitalSalvo = hospitalRepository.save(hospital);

        return ResponseEntity.status(HttpStatus.CREATED).body(hospitalSalvo);
    }

    @GetMapping("/plantoes")
    public List<PlantaoResposta> listarPlantoes() {
        return plantaoRepository.findAll().stream()
                .map(PlantaoResposta::de)
                .toList();
    }

}
