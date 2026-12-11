package br.edu.ifpb.model;

import java.util.UUID;

public class Jogador {

    private String id;
    private String nome;
    private String email;
    private String senhaHash;

    public Jogador() {
        this.id = UUID.randomUUID().toString();
    }

    public Jogador(String nome, String email, String senhaHash) {
        this.id = UUID.randomUUID().toString();
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
    }
    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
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
}
