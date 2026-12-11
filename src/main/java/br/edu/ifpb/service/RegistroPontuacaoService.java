package br.edu.ifpb.service;

import br.edu.ifpb.model.Jogo;
import br.edu.ifpb.model.Partida;
import br.edu.ifpb.model.ParticipantePartida;
import br.edu.ifpb.model.RegistroPontuacao;
import br.edu.ifpb.model.TipoPontuacao;
import br.edu.ifpb.repository.JogoRepository;
import br.edu.ifpb.repository.PartidaRepository;
import br.edu.ifpb.repository.RegistroPontuacaoRepository;

public class RegistroPontuacaoService {

    private final RegistroPontuacaoRepository registroRepository;
    private final PartidaRepository partidaRepository;
    private final JogoRepository jogoRepository;

    public RegistroPontuacaoService(
            RegistroPontuacaoRepository registroRepository,
            PartidaRepository partidaRepository,
            JogoRepository jogoRepository
    ) {
        this.registroRepository = registroRepository;
        this.partidaRepository = partidaRepository;
        this.jogoRepository = jogoRepository;
    }

    public RegistroPontuacao registrarPontuacao(
            String partidaId,
            String jogadorId,
            String tipoPontuacao
    ) {

        // 1. Buscar a partida
        Partida partida = partidaRepository.buscarPorId(partidaId);

        if (partida == null) {
            throw new IllegalArgumentException(
                    "Partida não encontrada."
            );
        }

        // 2. Verificar se o jogador está inscrito e confirmou presença
        ParticipantePartida participante = partida.getParticipantes()
                .stream()
                .filter(p -> p.getJogadorId().equals(jogadorId))
                .findFirst()
                .orElse(null);

        if (participante == null) {
            throw new IllegalArgumentException(
                    "Jogador não está inscrito nesta partida."
            );
        }

        if (!participante.isConfirmado()) {
            throw new IllegalArgumentException(
                    "O jogador precisa confirmar presença antes de pontuar."
            );
        }

        // 3. Buscar o jogo associado à partida
        Jogo jogo = jogoRepository.buscarPorId(partida.getJogoId());

        if (jogo == null) {
            throw new IllegalArgumentException(
                    "Jogo associado à partida não encontrado."
            );
        }

        // 4. Verificar se o tipo de pontuação pertence ao jogo
        TipoPontuacao tipoEncontrado = jogo.getTiposPontuacao()
                .stream()
                .filter(t -> t.getTipo().equalsIgnoreCase(tipoPontuacao))
                .findFirst()
                .orElse(null);

        if (tipoEncontrado == null) {
            throw new IllegalArgumentException(
                    "Tipo de pontuação não permitido para este jogo."
            );
        }

        // 5. Criar o registro de pontuação
        RegistroPontuacao registro = new RegistroPontuacao(
                partidaId,
                jogadorId,
                tipoEncontrado.getTipo(),
                tipoEncontrado.getValor()
        );

        // 6. Salvar no Cassandra
        registroRepository.salvar(registro);

        return registro;
    }
}