package com.example.fichaepi.core.dao;

import com.example.fichaepi.core.model.Usuario;

/**
 * Contrato DAO para a entidade {@link Usuario}.
 */
public interface UsuarioDAO extends GenericDAO<Usuario> {

    Usuario buscarPorEmail(String email);
}
