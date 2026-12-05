package com.example.fichaepi.core.model;

import com.example.fichaepi.core.util.DataUtil;

import java.time.LocalDate;

/**
 * Representa uma Ficha de Entrega de EPI (tabela {@code ficha_epi} normalizada em 3FN).
 * O status não é persistido no banco: é sempre calculado dinamicamente pela data de validade.
 */
public class FichaEpi extends EntidadeBase {

    private Integer colaboradorId;
    private Integer equipamentoId;
    private LocalDate dataEntrega;
    private LocalDate validade;

    // Campos derivados via JOIN (não duplicados na tabela ficha_epi)
    private String colaboradorNome;
    private String colaboradorMatricula;
    private String cargoNome;
    private String equipamentoNome;
    private String equipamentoCategoria;

    public FichaEpi() {
    }

    public FichaEpi(int id, Integer colaboradorId, Integer equipamentoId, LocalDate dataEntrega, LocalDate validade) {
        super(id);
        this.colaboradorId = colaboradorId;
        this.equipamentoId = equipamentoId;
        this.dataEntrega = dataEntrega;
        this.validade = validade;
    }

    /**
     * Calcula o status dinamicamente em função da data de validade.
     *
     * @return {@link StatusFicha#ATIVO} ou {@link StatusFicha#VENCIDO}
     */
    public StatusFicha getStatus() {
        return DataUtil.calcularStatus(validade);
    }

    public String getStatusDescricao() {
        return getStatus().getDescricao();
    }

    public String getStatusClasseCss() {
        return getStatus().getClasseCss();
    }

    public String getStatusSituacao() {
        return getStatus().getSituacao();
    }

    public String getDataEntregaFormatada() {
        return DataUtil.formatar(dataEntrega);
    }

    public String getValidadeFormatada() {
        return DataUtil.formatar(validade);
    }

    public Integer getColaboradorId() {
        return colaboradorId;
    }

    public void setColaboradorId(Integer colaboradorId) {
        this.colaboradorId = colaboradorId;
    }

    public Integer getEquipamentoId() {
        return equipamentoId;
    }

    public void setEquipamentoId(Integer equipamentoId) {
        this.equipamentoId = equipamentoId;
    }

    public LocalDate getDataEntrega() {
        return dataEntrega;
    }

    public void setDataEntrega(LocalDate dataEntrega) {
        this.dataEntrega = dataEntrega;
    }

    public LocalDate getValidade() {
        return validade;
    }

    public void setValidade(LocalDate validade) {
        this.validade = validade;
    }

    public String getColaboradorNome() {
        return colaboradorNome;
    }

    public void setColaboradorNome(String colaboradorNome) {
        this.colaboradorNome = colaboradorNome;
    }

    public String getColaboradorMatricula() {
        return colaboradorMatricula;
    }

    public void setColaboradorMatricula(String colaboradorMatricula) {
        this.colaboradorMatricula = colaboradorMatricula;
    }

    public String getCargoNome() {
        return cargoNome;
    }

    public void setCargoNome(String cargoNome) {
        this.cargoNome = cargoNome;
    }

    public String getEquipamentoNome() {
        return equipamentoNome;
    }

    public void setEquipamentoNome(String equipamentoNome) {
        this.equipamentoNome = equipamentoNome;
    }

    public String getEquipamentoCategoria() {
        return equipamentoCategoria;
    }

    public void setEquipamentoCategoria(String equipamentoCategoria) {
        this.equipamentoCategoria = equipamentoCategoria;
    }

    @Override
    public String toString() {
        return "FichaEpi{id=" + getId()
                + ", colaboradorId=" + colaboradorId
                + ", equipamentoId=" + equipamentoId
                + ", dataEntrega=" + dataEntrega
                + ", validade=" + validade
                + ", status=" + getStatus() + "}";
    }
}
