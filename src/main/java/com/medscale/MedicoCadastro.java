package com.medscale;

public record MedicoCadastro(String nome, String crm, String especialidade) {
    public boolean completo() {
        return nome != null && !nome.isBlank()
                && crm != null && !crm.isBlank()
                && especialidade != null && !especialidade.isBlank();
    }
}
