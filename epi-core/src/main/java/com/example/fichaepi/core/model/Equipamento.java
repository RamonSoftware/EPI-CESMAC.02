package com.example.fichaepi.core.model;

/**
 * Representa um Equipamento de Proteção Individual - EPI (tabela {@code equipamento}).
 */
public class Equipamento extends EntidadeBase {

    private String nome;
    private String categoria;
    private String norma;
    private String descricao;
    private Integer validadePadraoMeses = 12;

    public Equipamento() {
    }

    public Equipamento(int id, String nome, String categoria, String norma, String descricao, Integer validadePadraoMeses) {
        super(id);
        this.nome = nome;
        this.categoria = categoria;
        this.norma = norma;
        this.descricao = descricao;
        this.validadePadraoMeses = validadePadraoMeses != null ? validadePadraoMeses : 12;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getNorma() {
        return norma;
    }

    public void setNorma(String norma) {
        this.norma = norma;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Integer getValidadePadraoMeses() {
        return validadePadraoMeses;
    }

    public void setValidadePadraoMeses(Integer validadePadraoMeses) {
        this.validadePadraoMeses = validadePadraoMeses;
    }

    @Override
    public String toString() {
        return "Equipamento{id=" + getId() + ", nome='" + nome + "', categoria='" + categoria + "', norma='" + norma + "', validadePadraoMeses=" + validadePadraoMeses + "}";
    }
}
