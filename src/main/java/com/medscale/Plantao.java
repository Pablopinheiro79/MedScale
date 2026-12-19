package com.medscale;

import java.time.Duration;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "plantoes")
public class Plantao {

    @Id
    private long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "medico_id")
    private Medico medico;
    @ManyToOne(optional = false)
    @JoinColumn(name = "hospital_id")
    private Hospital hospital;
    @Column(nullable = false)
    private LocalDateTime inicio;
    @Column(nullable = false)
    private LocalDateTime termino;

    protected Plantao() {
    }

    public Plantao(long id, Medico medico, Hospital hospital,
            LocalDateTime inicio, LocalDateTime termino) {
        if (inicio == null || termino == null) {
            throw new IllegalArgumentException("Informe o início e o término do plantão.");
        }

        if (!termino.isAfter(inicio)) {
            throw new IllegalArgumentException("O término deve ser posterior ao início do plantão.");
        }
        this.id = id;
        this.medico = medico;
        this.hospital = hospital;
        this.inicio = inicio;
        this.termino = termino;
    }

    public long getId() {
        return id;
    }

    public Medico getMedico() {
        return medico;
    }

    public Hospital getHospital() {
        return hospital;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getTermino() {
        return termino;
    }

    public long calcularDuracaoEmMinutos() {
        return Duration.between(inicio, termino).toMinutes();
    }
}
