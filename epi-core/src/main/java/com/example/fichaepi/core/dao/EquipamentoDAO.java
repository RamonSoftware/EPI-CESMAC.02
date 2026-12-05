package com.example.fichaepi.core.dao;

import com.example.fichaepi.core.model.Equipamento;

/**
 * Contrato DAO para a entidade {@link Equipamento}.
 */
public interface EquipamentoDAO extends GenericDAO<Equipamento> {

    boolean possuiFichas(int equipamentoId);
}
