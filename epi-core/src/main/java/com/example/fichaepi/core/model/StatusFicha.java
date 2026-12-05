package com.example.fichaepi.core.model;

/**
 * Enum que representa a situação calculada de uma Ficha de EPI.
 */
public enum StatusFicha {

    ATIVO("Ativo", "Equipamento Regular"),
    VENCIDO("Vencido", "Aguardando Substituição");

    private final String descricao;
    private final String situacao;

    StatusFicha(String descricao, String situacao) {
        this.descricao = descricao;
        this.situacao = situacao;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getSituacao() {
        return situacao;
    }

    /**
     * Mapeia o status para a classe CSS correspondente usando estrutura {@code switch}.
     *
     * @return nome da classe CSS do badge
     */
    public String getClasseCss() {
        return switch (this) {
            case ATIVO -> "badge-ativo";
            case VENCIDO -> "badge-vencido";
        };
    }

    @Override
    public String toString() {
        return descricao;
    }
}
