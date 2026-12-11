package br.edu.ifpb.service;

import br.edu.ifpb.model.Partida;
import br.edu.ifpb.model.ParticipantePartida;
import br.edu.ifpb.model.RegistroPontuacao;
import br.edu.ifpb.model.SolicitacaoCancelamento;
import br.edu.ifpb.repository.PartidaRepository;
import br.edu.ifpb.repository.RegistroPontuacaoRepository;
import br.edu.ifpb.repository.SolicitacaoCancelamentoRepository;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class SolicitacaoCancelamentoService {

    private final PartidaRepository partidaRepository;
    private final RegistroPontuacaoRepository registroRepository;
    private final SolicitacaoCancelamentoRepository solicitacaoRepository;

    // Armazena temporariamente as solicitações em andamento
    private final Map<String, SolicitacaoCancelamento> solicitacoesAtivas =
            new HashMap<>();

    // Guarda o registro relacionado a cada solicitação
    private final Map<String, RegistroPontuacao> registrosAtivos =
            new HashMap<>();

    public SolicitacaoCancelamentoService(
            PartidaRepository partidaRepository,
            RegistroPontuacaoRepository registroRepository,
            SolicitacaoCancelamentoRepository solicitacaoRepository
    ) {
        this.partidaRepository = partidaRepository;
        this.registroRepository = registroRepository;
        this.solicitacaoRepository = solicitacaoRepository;
    }

    public SolicitacaoCancelamento solicitarCancelamento(
            Partida partida,
            RegistroPontuacao registro,
            String solicitanteId
    ) {

        if (partida == null || registro == null) {
            throw new IllegalArgumentException(
                    "Partida e pontuação devem ser informadas."
            );
        }

        if (!partida.getId().equals(registro.getPartidaId())) {
            throw new IllegalArgumentException(
                    "A pontuação não pertence a esta partida."
            );
        }

        if (registro.isCancelada()) {
            throw new IllegalArgumentException(
                    "Esta pontuação já foi cancelada."
            );
        }

        Set<String> jogadoresQueDevemAprovar = new HashSet<>();

        for (ParticipantePartida participante : partida.getParticipantes()) {

            String jogadorId = participante.getJogadorId();

            if (!jogadorId.equals(registro.getJogadorId())) {
                jogadoresQueDevemAprovar.add(jogadorId);
            }
        }

        if (jogadoresQueDevemAprovar.isEmpty()) {
            throw new IllegalArgumentException(
                    "Não existem outros jogadores para aprovar o cancelamento."
            );
        }

        if (!jogadoresQueDevemAprovar.contains(solicitanteId)) {
            throw new IllegalArgumentException(
                    "Somente outro participante da partida pode solicitar o cancelamento."
            );
        }

        SolicitacaoCancelamento solicitacao =
                new SolicitacaoCancelamento();

        solicitacao.setRegistroPontuacaoId(registro.getId());
        solicitacao.setSolicitanteId(solicitanteId);

        // A aprovação de quem solicita já conta como voto favorável
        solicitacao.registrarAprovacao(solicitanteId);

        solicitacoesAtivas.put(solicitacao.getId(), solicitacao);
        registrosAtivos.put(solicitacao.getId(), registro);

        finalizarSeTodosAprovaram(
                solicitacao,
                registro,
                jogadoresQueDevemAprovar
        );

        return solicitacao;
    }

    public void aprovarCancelamento(
            String solicitacaoId,
            String jogadorId,
            Partida partida
    ) {

        SolicitacaoCancelamento solicitacao =
                solicitacoesAtivas.get(solicitacaoId);

        if (solicitacao == null) {
            throw new IllegalArgumentException( "Solicitação não encontrada ou não está mais ativa."
            );
        }

        RegistroPontuacao registro = registrosAtivos.get(solicitacaoId);

        if (registro == null) {
            throw new IllegalArgumentException("Registro de pontuação não encontrado."
            );
        }

        if (solicitacao.isFinalizada()) {
            throw new IllegalArgumentException("Esta solicitação já foi finalizada."
            );
        }

        if (jogadorId.equals(registro.getJogadorId())) {
            throw new IllegalArgumentException("O proprietário da pontuação não pode votar."
            );
        }

        boolean participante = partida.getParticipantes()
                .stream()
                .anyMatch(p -> p.getJogadorId().equals(jogadorId));

        if (!participante) {
            throw new IllegalArgumentException(
                    "O jogador não participa desta partida."
            );
        }

        if (solicitacao.getJogadoresQueAprovaram().contains(jogadorId)||solicitacao.getJogadoresQueReprovaram().contains(jogadorId)) {
            throw new IllegalArgumentException("Este jogador já aprovou o cancelamento."
            );
        }

        solicitacao.registrarAprovacao(jogadorId);

        Set<String> jogadoresQueDevemAprovar = new HashSet<>();

        for (ParticipantePartida p : partida.getParticipantes()) {
            if (!p.getJogadorId().equals(registro.getJogadorId())) {
                jogadoresQueDevemAprovar.add(p.getJogadorId());
            }
        }

        finalizarSeTodosAprovaram(
                solicitacao,
                registro,
                jogadoresQueDevemAprovar
        );
    }

    private void finalizarSeTodosAprovaram(
            SolicitacaoCancelamento solicitacao,
            RegistroPontuacao registro,
            Set<String> jogadoresQueDevemAprovar
    ) {

        if (solicitacao.getJogadoresQueAprovaram()
                .containsAll(jogadoresQueDevemAprovar)) {

            registro.setCancelada(true);

            // Atualiza o registro de pontuação no Cassandra
            registroRepository.salvar(registro);

            solicitacao.setFinalizada(true);
            solicitacao.setAprovada(true);

            // Persiste a decisão final no Cassandra
            solicitacaoRepository.salvar(solicitacao,registro.getPartidaId());

            solicitacoesAtivas.remove(solicitacao.getId());
            registrosAtivos.remove(solicitacao.getId());
        }
    }


    public void rejeitarCancelamento(
            String solicitacaoId,
            String jogadorId,
            Partida partida
    ) {

        SolicitacaoCancelamento solicitacao =
                solicitacoesAtivas.get(solicitacaoId);

        if (solicitacao == null) {
            throw new IllegalArgumentException(
                    "Solicitação não encontrada ou não está mais ativa."
            );
        }

        RegistroPontuacao registro =
                registrosAtivos.get(solicitacaoId);

        if (registro == null) {
            throw new IllegalArgumentException(
                    "Registro de pontuação não encontrado."
            );
        }

        if (partida == null ||
                !partida.getId().equals(registro.getPartidaId())) {
            throw new IllegalArgumentException(
                    "Partida inválida para esta solicitação."
            );
        }

        if (solicitacao.isFinalizada()) {
            throw new IllegalArgumentException(
                    "Esta solicitação já foi finalizada."
            );
        }

        if (jogadorId.equals(registro.getJogadorId())) {
            throw new IllegalArgumentException(
                    "O proprietário da pontuação não pode votar."
            );
        }

        boolean participante = partida.getParticipantes()
                .stream()
                .anyMatch(p -> p.getJogadorId().equals(jogadorId));

        if (!participante) {
            throw new IllegalArgumentException(
                    "O jogador não participa desta partida."
            );
        }

        if (solicitacao.getJogadoresQueAprovaram()
                .contains(jogadorId)
                || solicitacao.getJogadoresQueReprovaram()
                .contains(jogadorId)) {
            throw new IllegalArgumentException(
                    "Este jogador já votou nesta solicitação."
            );
        }

        solicitacao.registrarReprovacao(jogadorId);

        // Uma reprovação encerra a votação sem cancelar a pontuação.
        solicitacao.setFinalizada(true);
        solicitacao.setAprovada(false);

        solicitacaoRepository.salvar(
                solicitacao,
                registro.getPartidaId()
        );

        solicitacoesAtivas.remove(solicitacaoId);
        registrosAtivos.remove(solicitacaoId);
    }

}