package com.example.fichaepi.core.model;

/**
 * Representa um Cargo / Função da empresa (tabela {@code cargo}).
 */
public class Cargo extends EntidadeBase {

    private String nome;
    private String departamento;

    public Cargo() {
    }

    public Cargo(int id, String nome, String departamento) {
        super(id);
        this.nome = nome;
        this.departamento = departamento;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    @Override
    public String toString() {
        return "Cargo{id=" + getId() + ", nome='" + nome + "', departamento='" + departamento + "'}";
    }
}
