package com.example.fichaepi.core.model;

/**
 * Representa um usuário do sistema (tabela {@code usuario}).
 * A senha é armazenada apenas como hash BCrypt (nunca em texto puro).
 */
public class Usuario extends EntidadeBase {

    private String nome;
    private String email;
    private String senhaHash;

    public Usuario() {
    }

    public Usuario(int id, String nome, String email, String senhaHash) {
        super(id);
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    @Override
    public String toString() {
        return "Usuario{id=" + getId() + ", nome='" + nome + "', email='" + email + "'}";
    }
}
