package com.example.fichaepi.core.dao;

import com.example.fichaepi.core.model.FichaEpi;

import java.util.List;

/**
 * Contrato DAO para a entidade {@link FichaEpi}.
 */
public interface FichaDAO extends GenericDAO<FichaEpi> {

    List<FichaEpi> buscar(String termo);

    List<FichaEpi> listarRecentes(int limite);
}
