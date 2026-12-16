package com.example.fichaepi.core.dao.jdbc;

import com.example.fichaepi.core.dao.UsuarioDAO;
import com.example.fichaepi.core.model.Usuario;
import com.example.fichaepi.core.util.ConnectionFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Implementação JDBC pura do {@link UsuarioDAO}.
 */
public class UsuarioJdbcDAO extends AbstractJdbcDAO<Usuario> implements UsuarioDAO {

    private static final String SQL_SELECT_ALL =
            "SELECT id, nome, email, senha_hash FROM usuario ORDER BY nome ASC";
    private static final String SQL_SELECT_BY_ID =
            "SELECT id, nome, email, senha_hash FROM usuario WHERE id = ?";
    private static final String SQL_SELECT_BY_EMAIL =
            "SELECT id, nome, email, senha_hash FROM usuario WHERE LOWER(TRIM(email)) = LOWER(TRIM(?))";
    private static final String SQL_INSERT =
            "INSERT INTO usuario (nome, email, senha_hash) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE usuario SET nome = ?, email = ?, senha_hash = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM usuario WHERE id = ?";
    private static final String SQL_COUNT =
            "SELECT COUNT(*) FROM usuario";

    public UsuarioJdbcDAO(ConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    protected Usuario mapearLinha(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("email"),
                rs.getString("senha_hash")
        );
    }

    @Override
    public List<Usuario> listarTodos() {
        return consultarLista(SQL_SELECT_ALL);
    }

    @Override
    public Usuario buscarPorId(int id) {
        return consultarUnico(SQL_SELECT_BY_ID, id);
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        return consultarUnico(SQL_SELECT_BY_EMAIL, email);
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        int idGerado = inserirComChaveGerada(SQL_INSERT,
                usuario.getNome(), usuario.getEmail(), usuario.getSenhaHash());
        usuario.setId(idGerado);
        return usuario;
    }

    @Override
    public boolean atualizar(Usuario usuario) {
        return executarAtualizacao(SQL_UPDATE,
                usuario.getNome(), usuario.getEmail(), usuario.getSenhaHash(), usuario.getId()) > 0;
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
