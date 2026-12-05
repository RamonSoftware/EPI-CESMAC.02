package com.example.fichaepi.core.dao.jdbc;

import com.example.fichaepi.core.dao.CargoDAO;
import com.example.fichaepi.core.model.Cargo;
import com.example.fichaepi.core.util.ConnectionFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Implementação JDBC pura do {@link CargoDAO}.
 */
public class CargoJdbcDAO extends AbstractJdbcDAO<Cargo> implements CargoDAO {

    private static final String SQL_SELECT_ALL =
            "SELECT id, nome, departamento FROM cargo ORDER BY nome ASC";
    private static final String SQL_SELECT_BY_ID =
            "SELECT id, nome, departamento FROM cargo WHERE id = ?";
    private static final String SQL_SELECT_BY_NOME =
            "SELECT id, nome, departamento FROM cargo WHERE LOWER(TRIM(nome)) = LOWER(TRIM(?))";
    private static final String SQL_INSERT =
            "INSERT INTO cargo (nome, departamento) VALUES (?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE cargo SET nome = ?, departamento = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM cargo WHERE id = ?";
    private static final String SQL_COUNT =
            "SELECT COUNT(*) FROM cargo";
    private static final String SQL_COUNT_COLABORADORES =
            "SELECT COUNT(*) FROM colaborador WHERE cargo_id = ?";

    public CargoJdbcDAO(ConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    protected Cargo mapearLinha(ResultSet rs) throws SQLException {
        return new Cargo(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("departamento")
        );
    }

    @Override
    public List<Cargo> listarTodos() {
        return consultarLista(SQL_SELECT_ALL);
    }

    @Override
    public Cargo buscarPorId(int id) {
        return consultarUnico(SQL_SELECT_BY_ID, id);
    }

    @Override
    public Cargo buscarPorNome(String nome) {
        return consultarUnico(SQL_SELECT_BY_NOME, nome);
    }

    @Override
    public Cargo salvar(Cargo cargo) {
        int idGerado = inserirComChaveGerada(SQL_INSERT, cargo.getNome(), cargo.getDepartamento());
        cargo.setId(idGerado);
        return cargo;
    }

    @Override
    public boolean atualizar(Cargo cargo) {
        return executarAtualizacao(SQL_UPDATE, cargo.getNome(), cargo.getDepartamento(), cargo.getId()) > 0;
    }

    @Override
    public boolean excluir(int id) {
        return executarAtualizacao(SQL_DELETE, id) > 0;
    }

    @Override
    public int contarTotal() {
        return consultarContagem(SQL_COUNT);
    }

    @Override
    public boolean possuiColaboradores(int cargoId) {
        return consultarContagem(SQL_COUNT_COLABORADORES, cargoId) > 0;
    }
}
