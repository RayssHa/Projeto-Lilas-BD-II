package br.edu.ifpb.service;

import br.edu.ifpb.model.Jogo;
import br.edu.ifpb.model.Jogador;
import br.edu.ifpb.model.Partida;
import br.edu.ifpb.repository.JogadorRepository;
import br.edu.ifpb.repository.JogoRepository;
import br.edu.ifpb.repository.PartidaRepository;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PartidaService {

    private final PartidaRepository partidaRepository;
    private final JogoRepository jogoRepository;
    private final JogadorRepository jogadorRepository;

    public PartidaService(
            PartidaRepository partidaRepository,
            JogoRepository jogoRepository,
            JogadorRepository jogadorRepository
    ) {
        this.partidaRepository = partidaRepository;
        this.jogoRepository = jogoRepository;
        this.jogadorRepository = jogadorRepository;
    }

    public Partida criarPartida(
            String jogoId,
            LocalDateTime dataHora,
            String local,
            List<String> jogadorIds
    ) {

        if (jogoId == null || jogoId.isBlank()) {
            throw new IllegalArgumentException(
                    "O jogo deve ser informado."
            );
        }

        Jogo jogo = jogoRepository.buscarPorId(jogoId);

        if (jogo == null) {
            throw new IllegalArgumentException(
                    "O jogo informado não existe."
            );
        }

        if (dataHora == null || dataHora.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Informe uma data e horário válidos."
            );
        }

        if (local == null || local.isBlank()) {
            throw new IllegalArgumentException(
                    "O local da partida é obrigatório."
            );
        }

        if (jogadorIds == null) {
            throw new IllegalArgumentException(
                    "Informe os jogadores da partida."
            );
        }

        if (jogadorIds.size() < jogo.getQuantidadeMinimaJogadores()) {
            throw new IllegalArgumentException(
                    "A partida não possui a quantidade mínima de jogadores."
            );
        }

        if (jogadorIds.size() > jogo.getQuantidadeMaximaJogadores()) {
            throw new IllegalArgumentException(
                    "A partida ultrapassa a quantidade máxima de jogadores."
            );
        }

        Set<String> idsUnicos = new HashSet<>(jogadorIds);

        if (idsUnicos.size() != jogadorIds.size()) {
            throw new IllegalArgumentException(
                    "Não é permitido adicionar o mesmo jogador duas vezes."
            );
        }

        for (String jogadorId : jogadorIds) {

            Jogador jogador = jogadorRepository.buscarPorId(jogadorId);

            if (jogador == null) {
                throw new IllegalArgumentException(
                        "Jogador não encontrado: " + jogadorId
                );
            }
        }

        Partida partida = new Partida();

        partida.setJogoId(jogoId);
        partida.setDataHora(dataHora);
        partida.setLocal(local);

        for (String jogadorId : jogadorIds) {
            partida.adicionarParticipante(jogadorId);
        }

        partidaRepository.salvar(partida);

        return partida;
    }

    public void confirmarPresenca(String partidaId,String jogadorId) {
        Partida partida = partidaRepository.buscarPorId(partidaId);
        if (partida == null) {
            throw new IllegalArgumentException("Partida não encontrada.");
        }
        boolean participanteEncontrado = partida.getParticipantes()
                .stream()
                .anyMatch(p -> p.getJogadorId().equals(jogadorId));
        if (!participanteEncontrado) {
            throw new IllegalArgumentException("O jogador não está inscrito nesta partida.");
        }
        partida.confirmarPresenca(jogadorId);
        partidaRepository.salvar(partida);
    }
}