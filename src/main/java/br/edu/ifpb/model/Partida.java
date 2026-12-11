package br.edu.ifpb.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Partida {

    private String id;
    private String jogoId;
    private LocalDateTime dataHora;
    private String local;
    private List<ParticipantePartida> participantes;

    public Partida() {
        this.id = UUID.randomUUID().toString();
        this.participantes = new ArrayList<>();
    }

    public Partida(String jogoId, LocalDateTime dataHora, String local) {
        this.id = UUID.randomUUID().toString();
        this.jogoId = jogoId;
        this.dataHora = dataHora;
        this.local = local;
        this.participantes = new ArrayList<>();
    }

    public void adicionarParticipante(String jogadorId) {
        participantes.add(new ParticipantePartida(jogadorId));
    }

    public void confirmarPresenca(String jogadorId) {
        for (ParticipantePartida participante : participantes) {
            if (participante.getJogadorId().equals(jogadorId)) {
                participante.setConfirmado(true);
                return;
            }
        }
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public String getJogoId() {
        return jogoId;
    }

    public void setJogoId(String jogoId) {
        this.jogoId = jogoId;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public List<ParticipantePartida> getParticipantes() {
        return participantes;
    }
}
