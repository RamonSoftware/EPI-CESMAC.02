package com.example.fichaepi.core.dao.jdbc;

import com.example.fichaepi.core.dao.EquipamentoDAO;
import com.example.fichaepi.core.model.Equipamento;
import com.example.fichaepi.core.util.ConnectionFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Implementação JDBC pura do {@link EquipamentoDAO}.
 */
public class EquipamentoJdbcDAO extends AbstractJdbcDAO<Equipamento> implements EquipamentoDAO {

    private static final String SQL_SELECT_ALL =
            "SELECT id, nome, categoria, norma, descricao, validade_padrao_meses FROM equipamento ORDER BY nome ASC";
    private static final String SQL_SELECT_BY_ID =
            "SELECT id, nome, categoria, norma, descricao, validade_padrao_meses FROM equipamento WHERE id = ?";
    private static final String SQL_INSERT =
            "INSERT INTO equipamento (nome, categoria, norma, descricao, validade_padrao_meses) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE equipamento SET nome = ?, categoria = ?, norma = ?, descricao = ?, validade_padrao_meses = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM equipamento WHERE id = ?";
    private static final String SQL_COUNT =
            "SELECT COUNT(*) FROM equipamento";
    private static final String SQL_COUNT_FICHAS =
            "SELECT COUNT(*) FROM ficha_epi WHERE equipamento_id = ?";

    public EquipamentoJdbcDAO(ConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    protected Equipamento mapearLinha(ResultSet rs) throws SQLException {
        return new Equipamento(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("categoria"),
                rs.getString("norma"),
                rs.getString("descricao"),
                rs.getInt("validade_padrao_meses")
        );
    }

    @Override
    public List<Equipamento> listarTodos() {
        return consultarLista(SQL_SELECT_ALL);
    }

    @Override
    public Equipamento buscarPorId(int id) {
        return consultarUnico(SQL_SELECT_BY_ID, id);
    }

    @Override
    public Equipamento salvar(Equipamento equipamento) {
        int idGerado = inserirComChaveGerada(
                SQL_INSERT,
                equipamento.getNome(),
                equipamento.getCategoria(),
                equipamento.getNorma(),
                equipamento.getDescricao(),
                equipamento.getValidadePadraoMeses()
        );
        equipamento.setId(idGerado);
        return equipamento;
    }

    @Override
    public boolean atualizar(Equipamento equipamento) {
        return executarAtualizacao(
                SQL_UPDATE,
                equipamento.getNome(),
                equipamento.getCategoria(),
                equipamento.getNorma(),
                equipamento.getDescricao(),
                equipamento.getValidadePadraoMeses(),
                equipamento.getId()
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
    public boolean possuiFichas(int equipamentoId) {
        return consultarContagem(SQL_COUNT_FICHAS, equipamentoId) > 0;
    }
}
