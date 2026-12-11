package br.edu.ifpb.model;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SolicitacaoCancelamento {

    private String id;
    private String registroPontuacaoId;
    private String solicitanteId;
    private Set<String> jogadoresQueAprovaram;
    private Set<String> jogadoresQueReprovaram;
    private boolean finalizada;
    private boolean aprovada;

    public SolicitacaoCancelamento() {
        this.id = UUID.randomUUID().toString();
        this.jogadoresQueAprovaram = new HashSet<>();
        this.jogadoresQueReprovaram = new HashSet<>();
        this.finalizada = false;
        this.aprovada = false;
    }

    public SolicitacaoCancelamento(String registroPontuacaoId,
                                   String solicitanteId) {

        this.id = UUID.randomUUID().toString();
        this.registroPontuacaoId = registroPontuacaoId;
        this.solicitanteId = solicitanteId;
        this.jogadoresQueAprovaram = new HashSet<>();
        this.jogadoresQueReprovaram = new HashSet<>();
        this.finalizada = false;
        this.aprovada = false;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setJogadoresQueAprovaram(Set<String> jogadoresQueAprovaram) {
        this.jogadoresQueAprovaram = jogadoresQueAprovaram;
    }

    public void setSolicitanteId(String solicitanteId) {
        this.solicitanteId = solicitanteId;
    }

    public void setRegistroPontuacaoId(String registroPontuacaoId) {
        this.registroPontuacaoId = registroPontuacaoId;
    }

    public void registrarAprovacao(String jogadorId) {
        jogadoresQueAprovaram.add(jogadorId);
    }
    public void registrarReprovacao(String jogadorId) {
        jogadoresQueReprovaram.add(jogadorId);
    }
    public String getId() {
        return id;
    }

    public String getRegistroPontuacaoId() {
        return registroPontuacaoId;
    }

    public String getSolicitanteId() {
        return solicitanteId;
    }

    public Set<String> getJogadoresQueAprovaram() {
        return jogadoresQueAprovaram;
    }

    public boolean isFinalizada() {
        return finalizada;
    }

    public void setFinalizada(boolean finalizada) {
        this.finalizada = finalizada;
    }

    public boolean isAprovada() {
        return aprovada;
    }

    public void setAprovada(boolean aprovada) {
        this.aprovada = aprovada;
    }

    public Set<String> getJogadoresQueReprovaram() {
        return jogadoresQueReprovaram;
    }

    public void setJogadoresQueReprovaram(Set<String> jogadoresQueReprovaram) {
        this.jogadoresQueReprovaram = jogadoresQueReprovaram;
    }
}
