package br.edu.ifpb.repository;

import br.edu.ifpb.model.SolicitacaoCancelamento;
import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.PreparedStatement;
import com.datastax.oss.driver.api.core.cql.ResultSet;
import com.datastax.oss.driver.api.core.cql.Row;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class SolicitacaoCancelamentoRepository {

    private final CqlSession sessao;

    private final PreparedStatement inserir;
    private final PreparedStatement buscarPorPartidaERegistro;

    public SolicitacaoCancelamentoRepository(CqlSession sessao) {

        this.sessao = sessao;

        inserir = sessao.prepare(
                "INSERT INTO lilas.solicitacoes_cancelamento " +
                        "(partida_id, registro_pontuacao_id, id, " +
                        "solicitante_id, data_hora, finalizada, aprovada) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)"
        );

        buscarPorPartidaERegistro = sessao.prepare(
                "SELECT * FROM lilas.solicitacoes_cancelamento " +
                        "WHERE partida_id = ? AND registro_pontuacao_id = ?"
        );
    }

    // Salva a decisão final da solicitação
    public void salvar(
            SolicitacaoCancelamento solicitacao,
            String partidaId) {

        sessao.execute(
                inserir.bind(
                        partidaId,
                        solicitacao.getRegistroPontuacaoId(),
                        solicitacao.getId(),
                        solicitacao.getSolicitanteId(),
                        Instant.now(),
                        solicitacao.isFinalizada(),
                        solicitacao.isAprovada()
                )
        );
    }

    // Busca solicitações relacionadas a uma pontuação
    public List<SolicitacaoCancelamento> buscarPorPartidaERegistro(
            String partidaId,
            String registroPontuacaoId) {

        List<SolicitacaoCancelamento> solicitacoes =
                new ArrayList<>();

        ResultSet resultado = sessao.execute(
                buscarPorPartidaERegistro.bind(
                        partidaId,
                        registroPontuacaoId
                )
        );

        for (Row linha : resultado) {
            solicitacoes.add(converterParaSolicitacao(linha));
        }

        return solicitacoes;
    }

    // Converte uma linha do Cassandra em objeto Java
    private SolicitacaoCancelamento converterParaSolicitacao(Row linha) {

        SolicitacaoCancelamento solicitacao =
                new SolicitacaoCancelamento();

        solicitacao.setId(linha.getString("id"));

        solicitacao.setRegistroPontuacaoId(
                linha.getString("registro_pontuacao_id")
        );

        solicitacao.setSolicitanteId(
                linha.getString("solicitante_id")
        );

        solicitacao.setFinalizada(
                linha.getBoolean("finalizada")
        );

        solicitacao.setAprovada(
                linha.getBoolean("aprovada")
        );

        return solicitacao;
    }
}