package br.edu.ifpb.model;

public class ParticipantePartida {

    private String jogadorId;
    private boolean confirmado;

    public ParticipantePartida() {
    }

    public ParticipantePartida(String jogadorId) {
        this.jogadorId = jogadorId;
        this.confirmado = false;
    }

    public String getJogadorId() {
        return jogadorId;
    }

    public boolean isConfirmado() {
        return confirmado;
    }

    public void setConfirmado(boolean confirmado) {
        this.confirmado = confirmado;
    }
}
