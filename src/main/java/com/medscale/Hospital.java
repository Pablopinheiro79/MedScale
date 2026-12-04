package com.medscale;

public class Hospital {

    private final long id;
    private final String nome;
    private final String endereco;

    public Hospital(long id, String nome, String endereco) {
        this.id = id;
        this.nome = nome;
        this.endereco = endereco;
    }

    public long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEndereco() {
        return endereco;
    }
}
