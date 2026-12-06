package com.medscale;

import java.time.Duration;
import java.time.LocalDateTime;

public class Plantao {

    private final long id;
    private final Medico medico;
    private final Hospital hospital;
    private final LocalDateTime inicio;
    private final LocalDateTime termino;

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
