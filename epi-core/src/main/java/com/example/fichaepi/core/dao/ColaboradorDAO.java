package com.example.fichaepi.core.dao;

import com.example.fichaepi.core.model.Colaborador;

/**
 * Contrato DAO para a entidade {@link Colaborador}.
 */
public interface ColaboradorDAO extends GenericDAO<Colaborador> {

    Colaborador buscarPorMatricula(String matricula);

    boolean possuiFichas(int colaboradorId);
}
