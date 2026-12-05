package com.example.fichaepi.core.dao.jdbc;

import com.example.fichaepi.core.dao.FichaDAO;
import com.example.fichaepi.core.model.FichaEpi;
import com.example.fichaepi.core.util.ConnectionFactory;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Implementação JDBC pura do {@link FichaDAO}.
 * Realiza JOIN entre {@code ficha_epi}, {@code colaborador}, {@code cargo} e {@code equipamento}.
 */
public class FichaJdbcDAO extends AbstractJdbcDAO<FichaEpi> implements FichaDAO {

    private static final String SQL_BASE =
            "SELECT f.id, f.colaborador_id, f.equipamento_id, f.data_entrega, f.validade, " +
            "c.nome AS colaborador_nome, c.matricula AS colaborador_matricula, " +
            "car.nome AS cargo_nome, e.nome AS equipamento_nome, e.categoria AS equipamento_categoria " +
            "FROM ficha_epi f " +
            "INNER JOIN colaborador c ON f.colaborador_id = c.id " +
            "INNER JOIN cargo car ON c.cargo_id = car.id " +
            "INNER JOIN equipamento e ON f.equipamento_id = e.id ";

    private static final String SQL_SELECT_ALL = SQL_BASE + "ORDER BY f.id DESC";
    private static final String SQL_SELECT_RECENTES = SQL_BASE + "ORDER BY f.id DESC LIMIT ?";
    private static final String SQL_SELECT_BY_ID = SQL_BASE + "WHERE f.id = ?";
    private static final String SQL_SELECT_SEARCH = SQL_BASE +
            "WHERE LOWER(c.nome) LIKE LOWER(?) " +
            "OR LOWER(c.matricula) LIKE LOWER(?) " +
            "OR LOWER(car.nome) LIKE LOWER(?) " +
            "OR LOWER(e.nome) LIKE LOWER(?) " +
            "ORDER BY f.id DESC";

    private static final String SQL_INSERT =
            "INSERT INTO ficha_epi (colaborador_id, equipamento_id, data_entrega, validade) VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE ficha_epi SET colaborador_id = ?, equipamento_id = ?, data_entrega = ?, validade = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM ficha_epi WHERE id = ?";
    private static final String SQL_COUNT =
            "SELECT COUNT(*) FROM ficha_epi";

    public FichaJdbcDAO(ConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    protected FichaEpi mapearLinha(ResultSet rs) throws SQLException {
        Date dataEntregaSql = rs.getDate("data_entrega");
        Date validadeSql = rs.getDate("validade");

        FichaEpi ficha = new FichaEpi(
                rs.getInt("id"),
                rs.getInt("colaborador_id"),
                rs.getInt("equipamento_id"),
                dataEntregaSql != null ? dataEntregaSql.toLocalDate() : null,
                validadeSql != null ? validadeSql.toLocalDate() : null
        );
        ficha.setColaboradorNome(rs.getString("colaborador_nome"));
        ficha.setColaboradorMatricula(rs.getString("colaborador_matricula"));
        ficha.setCargoNome(rs.getString("cargo_nome"));
        ficha.setEquipamentoNome(rs.getString("equipamento_nome"));
        ficha.setEquipamentoCategoria(rs.getString("equipamento_categoria"));
        return ficha;
    }

    @Override
    public List<FichaEpi> listarTodos() {
        return consultarLista(SQL_SELECT_ALL);
    }

    @Override
    public List<FichaEpi> listarRecentes(int limite) {
        return consultarLista(SQL_SELECT_RECENTES, limite);
    }

    @Override
    public FichaEpi buscarPorId(int id) {
        return consultarUnico(SQL_SELECT_BY_ID, id);
    }

    @Override
    public List<FichaEpi> buscar(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return listarTodos();
        }
        String parametro = "%" + termo.trim() + "%";
        return consultarLista(SQL_SELECT_SEARCH, parametro, parametro, parametro, parametro);
    }

    @Override
    public FichaEpi salvar(FichaEpi ficha) {
        int idGerado = inserirComChaveGerada(
                SQL_INSERT,
                ficha.getColaboradorId(),
                ficha.getEquipamentoId(),
                ficha.getDataEntrega(),
                ficha.getValidade()
        );
        ficha.setId(idGerado);
        return ficha;
    }

    @Override
    public boolean atualizar(FichaEpi ficha) {
        return executarAtualizacao(
                SQL_UPDATE,
                ficha.getColaboradorId(),
                ficha.getEquipamentoId(),
                ficha.getDataEntrega(),
                ficha.getValidade(),
                ficha.getId()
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
}
