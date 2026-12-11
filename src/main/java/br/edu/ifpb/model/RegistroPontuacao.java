package br.edu.ifpb.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class RegistroPontuacao {

    private String id;
    private String partidaId;
    private String jogadorId;
    private String tipoPontuacao;
    private double valor;
    private LocalDateTime dataHoraRegistro;
    private boolean cancelada;

    public RegistroPontuacao() {
        this.id = UUID.randomUUID().toString();
        this.dataHoraRegistro = LocalDateTime.now();
        this.cancelada = false;
    }

    public RegistroPontuacao(String partidaId, String jogadorId,
                             String tipoPontuacao, double valor) {

        this.id = UUID.randomUUID().toString();
        this.partidaId = partidaId;
        this.jogadorId = jogadorId;
        this.tipoPontuacao = tipoPontuacao;
        this.valor = valor;
        this.dataHoraRegistro = LocalDateTime.now();
        this.cancelada = false;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setPartidaId(String partidaId) {
        this.partidaId = partidaId;
    }

    public void setJogadorId(String jogadorId) {
        this.jogadorId = jogadorId;
    }

    public void setTipoPontuacao(String tipoPontuacao) {
        this.tipoPontuacao = tipoPontuacao;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public void setDataHoraRegistro(LocalDateTime dataHoraRegistro) {
        this.dataHoraRegistro = dataHoraRegistro;
    }

    public String getId() {
        return id;
    }

    public String getPartidaId() {
        return partidaId;
    }

    public String getJogadorId() {
        return jogadorId;
    }

    public String getTipoPontuacao() {
        return tipoPontuacao;
    }

    public double getValor() {
        return valor;
    }

    public LocalDateTime getDataHoraRegistro() {
        return dataHoraRegistro;
    }

    public boolean isCancelada() {
        return cancelada;
    }

    public void setCancelada(boolean cancelada) {
        this.cancelada = cancelada;
    }
}
