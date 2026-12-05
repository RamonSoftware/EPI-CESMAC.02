package com.example.fichaepi.core.dao.jdbc;

import com.example.fichaepi.core.dao.ColaboradorDAO;
import com.example.fichaepi.core.model.Colaborador;
import com.example.fichaepi.core.util.ConnectionFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Implementação JDBC pura do {@link ColaboradorDAO}.
 * Utiliza JOIN com a tabela {@code cargo} para obter o nome do cargo sem duplicação.
 */
public class ColaboradorJdbcDAO extends AbstractJdbcDAO<Colaborador> implements ColaboradorDAO {

    private static final String SQL_BASE =
            "SELECT c.id, c.nome, c.matricula, c.cargo_id, car.nome AS cargo_nome " +
            "FROM colaborador c " +
            "INNER JOIN cargo car ON c.cargo_id = car.id ";

    private static final String SQL_SELECT_ALL = SQL_BASE + "ORDER BY c.nome ASC";
    private static final String SQL_SELECT_BY_ID = SQL_BASE + "WHERE c.id = ?";
    private static final String SQL_SELECT_BY_MATRICULA = SQL_BASE + "WHERE LOWER(TRIM(c.matricula)) = LOWER(TRIM(?))";
    private static final String SQL_INSERT =
            "INSERT INTO colaborador (nome, matricula, cargo_id) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE colaborador SET nome = ?, matricula = ?, cargo_id = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM colaborador WHERE id = ?";
    private static final String SQL_COUNT =
            "SELECT COUNT(*) FROM colaborador";
    private static final String SQL_COUNT_FICHAS =
            "SELECT COUNT(*) FROM ficha_epi WHERE colaborador_id = ?";

    public ColaboradorJdbcDAO(ConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    protected Colaborador mapearLinha(ResultSet rs) throws SQLException {
        return new Colaborador(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("matricula"),
                rs.getInt("cargo_id"),
                rs.getString("cargo_nome")
        );
    }

    @Override
    public List<Colaborador> listarTodos() {
        return consultarLista(SQL_SELECT_ALL);
    }

    @Override
    public Colaborador buscarPorId(int id) {
        return consultarUnico(SQL_SELECT_BY_ID, id);
    }

    @Override
    public Colaborador buscarPorMatricula(String matricula) {
        return consultarUnico(SQL_SELECT_BY_MATRICULA, matricula);
    }

    @Override
    public Colaborador salvar(Colaborador colaborador) {
        int idGerado = inserirComChaveGerada(
                SQL_INSERT,
                colaborador.getNome(),
                colaborador.getMatricula(),
                colaborador.getCargoId()
        );
        colaborador.setId(idGerado);
        return colaborador;
    }

    @Override
    public boolean atualizar(Colaborador colaborador) {
        return executarAtualizacao(
                SQL_UPDATE,
                colaborador.getNome(),
                colaborador.getMatricula(),
                colaborador.getCargoId(),
                colaborador.getId()
        ) > 0;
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
    public boolean possuiFichas(int colaboradorId) {
        return consultarContagem(SQL_COUNT_FICHAS, colaboradorId) > 0;
    }
}
