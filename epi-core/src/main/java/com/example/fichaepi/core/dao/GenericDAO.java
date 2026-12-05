package com.example.fichaepi.core.dao;

import com.example.fichaepi.core.model.EntidadeBase;

import java.util.List;

/**
 * Interface genérica de acesso a dados (padrão DAO + Generics + Polimorfismo).
 *
 * @param <T> tipo da entidade que estende {@link EntidadeBase}
 */
public interface GenericDAO<T extends EntidadeBase> {

    List<T> listarTodos();

    T buscarPorId(int id);

    T salvar(T entidade);

    boolean atualizar(T entidade);

    boolean excluir(int id);

    int contarTotal();
}
