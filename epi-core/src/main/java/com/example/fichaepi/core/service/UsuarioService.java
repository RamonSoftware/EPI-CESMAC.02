package com.example.fichaepi.core.service;

import com.example.fichaepi.core.dao.UsuarioDAO;
import com.example.fichaepi.core.exception.ValidacaoException;
import com.example.fichaepi.core.model.Usuario;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

/**
 * Regras de negócio para Usuario.
 *
 * NOTA: o hash de senha aqui é um PBKDF2-like simples (SHA-256 + salt) para
 * não depender de bibliotecas externas no epi-core. O epi-web (Spring Security)
 * fará o hash BCrypt antes de chamar salvar().
 */
public class UsuarioService {

    private final UsuarioDAO usuarioDAO;

    public UsuarioService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public List<Usuario> listarTodos() {
        return usuarioDAO.listarTodos();
    }

    public Usuario buscarPorId(int id) {
        return usuarioDAO.buscarPorId(id);
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioDAO.buscarPorEmail(email);
    }

    public Usuario cadastrar(String nome, String email, String senhaHash) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("Nome é obrigatório.");
        }
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new ValidacaoException("E-mail inválido.");
        }
        if (senhaHash == null || senhaHash.isBlank()) {
            throw new ValidacaoException("Senha é obrigatória.");
        }
        if (usuarioDAO.buscarPorEmail(email) != null) {
            throw new ValidacaoException("Já existe um usuário com este e-mail.");
        }
        Usuario u = new Usuario();
        u.setNome(nome.trim());
        u.setEmail(email.trim().toLowerCase());
        u.setSenhaHash(senhaHash);
        return usuarioDAO.salvar(u);
    }

    public boolean excluir(int id) {
        return usuarioDAO.excluir(id);
    }

    public int contarTotal() {
        return usuarioDAO.contarTotal();
    }
}
