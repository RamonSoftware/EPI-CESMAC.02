package com.example.fichaepi.core.model;

/**
 * Representa um Colaborador associado a um Cargo via chave estrangeira {@code cargo_id} (3FN).
 */
public class Colaborador extends EntidadeBase {

    private String nome;
    private String matricula;
    private Integer cargoId;
    // Campo preenchido apenas em consultas com JOIN para exibição
    private String cargoNome;

    public Colaborador() {
    }

    public Colaborador(int id, String nome, String matricula, Integer cargoId) {
        super(id);
        this.nome = nome;
        this.matricula = matricula;
        this.cargoId = cargoId;
    }

    public Colaborador(int id, String nome, String matricula, Integer cargoId, String cargoNome) {
        this(id, nome, matricula, cargoId);
        this.cargoNome = cargoNome;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public Integer getCargoId() {
        return cargoId;
    }

    public void setCargoId(Integer cargoId) {
        this.cargoId = cargoId;
    }

    public String getCargoNome() {
        return cargoNome;
    }

    public void setCargoNome(String cargoNome) {
        this.cargoNome = cargoNome;
    }

    @Override
    public String toString() {
        return "Colaborador{id=" + getId() + ", nome='" + nome + "', matricula='" + matricula + "', cargoId=" + cargoId + "}";
    }
}
