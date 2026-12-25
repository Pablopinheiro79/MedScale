package com.medscale;

public record HospitalCadastro(String nome, String endereco) {

    public boolean completo() {
        return nome != null && !nome.isBlank()
                && endereco != null && !endereco.isBlank();
    }
}
