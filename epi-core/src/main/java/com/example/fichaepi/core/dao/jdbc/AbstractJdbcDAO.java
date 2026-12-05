package com.example.fichaepi.core.dao.jdbc;

import com.example.fichaepi.core.dao.GenericDAO;
import com.example.fichaepi.core.exception.EpiException;
import com.example.fichaepi.core.exception.ValidacaoException;
import com.example.fichaepi.core.model.EntidadeBase;
import com.example.fichaepi.core.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe abstrata base para os DAOs JDBC (herança e padrão Template Method).
 * Centraliza abertura de conexão, {@link PreparedStatement}, tratamento de exceções e {@code try-with-resources}.
 *
 * @param <T> tipo da entidade gerenciada
 */
public abstract class AbstractJdbcDAO<T extends EntidadeBase> implements GenericDAO<T> {

    protected final ConnectionFactory connectionFactory;

    protected AbstractJdbcDAO(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    /**
     * Método abstrato que cada subclasse implementa para mapear uma linha do {@link ResultSet} em objeto.
     */
    protected abstract T mapearLinha(ResultSet rs) throws SQLException;

    protected List<T> consultarLista(String sql, Object... parametros) {
        List<T> lista = new ArrayList<>();
        try (Connection conn = connectionFactory.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            preencherParametros(stmt, parametros);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearLinha(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new EpiException("Erro ao consultar registros no banco de dados.", e);
        }
    }

    protected T consultarUnico(String sql, Object... parametros) {
        List<T> resultados = consultarLista(sql, parametros);
        return resultados.isEmpty() ? null : resultados.get(0);
    }

    protected int inserirComChaveGerada(String sql, Object... parametros) {
        try (Connection conn = connectionFactory.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherParametros(stmt, parametros);
            stmt.executeUpdate();
            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next()) {
                    return chaves.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            throw traduzir("Erro ao inserir registro no banco de dados.", e);
        }
    }

    protected int executarAtualizacao(String sql, Object... parametros) {
        try (Connection conn = connectionFactory.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            preencherParametros(stmt, parametros);
            return stmt.executeUpdate();
        } catch (SQLException e) {
            throw traduzir("Erro ao atualizar ou excluir registro no banco de dados.", e);
        }
    }

    protected int consultarContagem(String sql, Object... parametros) {
        try (Connection conn = connectionFactory.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            preencherParametros(stmt, parametros);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        } catch (SQLException e) {
            throw new EpiException("Erro ao contar registros no banco de dados.", e);
        }
    }

    /**
     * Converte violações de integridade (SQLState classe 23: chave única, chave estrangeira, CHECK, NOT NULL)
     * em {@link ValidacaoException}, com mensagem amigável, em vez de um erro genérico de persistência.
     */
    private EpiException traduzir(String mensagemPadrao, SQLException e) {
        String estado = e.getSQLState();
        if (estado != null && estado.startsWith("23")) {
            return new ValidacaoException(switch (estado) {
                case "23505" -> "Já existe um registro com os mesmos dados únicos (por exemplo, nome ou matrícula).";
                case "23503" -> "A operação não pode ser concluída porque há registros relacionados.";
                default -> "Os dados informados violam uma regra de integridade do banco de dados.";
            });
        }
        return new EpiException(mensagemPadrao, e);
    }

    private void preencherParametros(PreparedStatement stmt, Object... parametros) throws SQLException {
        // Laço for indexado para vincular todos os parâmetros com PreparedStatement (evita SQL Injection)
        for (int i = 0; i < parametros.length; i++) {
            Object valor = parametros[i];
            if (valor instanceof LocalDate data) {
                stmt.setDate(i + 1, Date.valueOf(data));
            } else {
                stmt.setObject(i + 1, valor);
            }
        }
    }
}
