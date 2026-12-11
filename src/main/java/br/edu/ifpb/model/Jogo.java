package br.edu.ifpb.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Jogo {

    private String id;
    private String nome;
    private int quantidadeMinimaJogadores;
    private int quantidadeMaximaJogadores;
    private String instrucoes;
    private List<TipoPontuacao> tiposPontuacao;

    public Jogo() {
        this.id = UUID.randomUUID().toString();
        this.tiposPontuacao = new ArrayList<>();
    }

    public Jogo(String nome, int quantidadeMinimaJogadores,
                int quantidadeMaximaJogadores, String instrucoes) {

        this.id = UUID.randomUUID().toString();
        this.nome = nome;
        this.quantidadeMinimaJogadores = quantidadeMinimaJogadores;
        this.quantidadeMaximaJogadores = quantidadeMaximaJogadores;
        this.instrucoes = instrucoes;
        this.tiposPontuacao = new ArrayList<>();
    }

    public void adicionarTipoPontuacao(TipoPontuacao tipo) {
        tiposPontuacao.add(tipo);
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

    public int getQuantidadeMinimaJogadores() {
        return quantidadeMinimaJogadores;
    }

    public void setQuantidadeMinimaJogadores(int quantidadeMinimaJogadores) {
        this.quantidadeMinimaJogadores = quantidadeMinimaJogadores;
    }

    public int getQuantidadeMaximaJogadores() {
        return quantidadeMaximaJogadores;
    }

    public void setQuantidadeMaximaJogadores(int quantidadeMaximaJogadores) {
        this.quantidadeMaximaJogadores = quantidadeMaximaJogadores;
    }

    public String getInstrucoes() {
        return instrucoes;
    }

    public void setInstrucoes(String instrucoes) {
        this.instrucoes = instrucoes;
    }

    public List<TipoPontuacao> getTiposPontuacao() {
        return tiposPontuacao;
    }
}
