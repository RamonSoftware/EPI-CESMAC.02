package com.example.fichaepi.core.dao;

import com.example.fichaepi.core.model.Cargo;

/**
 * Contrato DAO para a entidade {@link Cargo}.
 */
public interface CargoDAO extends GenericDAO<Cargo> {

    Cargo buscarPorNome(String nome);

    boolean possuiColaboradores(int cargoId);
}
