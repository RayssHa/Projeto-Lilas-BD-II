package br.edu.ifpb.repository;

import br.edu.ifpb.model.RegistroPontuacao;
import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.PreparedStatement;
import com.datastax.oss.driver.api.core.cql.ResultSet;
import com.datastax.oss.driver.api.core.cql.Row;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

public class RegistroPontuacaoRepository {

    private final CqlSession sessao;

    private final PreparedStatement inserir;
    private final PreparedStatement buscarPorPartidaEJogador;

    public RegistroPontuacaoRepository(CqlSession sessao) {

        this.sessao = sessao;

        inserir = sessao.prepare(
                "INSERT INTO lilas.registros_pontuacao " +
                        "(partida_id, jogador_id, data_hora_registro, id, " +
                        "tipo_pontuacao, valor, cancelada) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)"
        );

        buscarPorPartidaEJogador = sessao.prepare(
                "SELECT * FROM lilas.registros_pontuacao " +
                        "WHERE partida_id = ? AND jogador_id = ?"
        );
    }

    // Salva um registro de pontuação
    public void salvar(RegistroPontuacao registro) {

        sessao.execute(
                inserir.bind(
                        registro.getPartidaId(),
                        registro.getJogadorId(),
                        registro.getDataHoraRegistro()
                                .toInstant(ZoneOffset.UTC),
                        registro.getId(),
                        registro.getTipoPontuacao(),
                        registro.getValor(),
                        registro.isCancelada()
                )
        );
    }

    // Busca os registros de um jogador em uma partida
    public List<RegistroPontuacao> buscarPorPartidaEJogador(
            String partidaId, String jogadorId) {

        List<RegistroPontuacao> registros = new ArrayList<>();

        ResultSet resultado = sessao.execute(
                buscarPorPartidaEJogador.bind(partidaId, jogadorId)
        );

        for (Row linha : resultado) {
            registros.add(converterParaRegistro(linha));
        }

        return registros;
    }

    // Converte uma linha do Cassandra em objeto Java
    private RegistroPontuacao converterParaRegistro(Row linha) {

        RegistroPontuacao registro = new RegistroPontuacao();

        registro.setId(linha.getString("id"));
        registro.setPartidaId(linha.getString("partida_id"));
        registro.setJogadorId(linha.getString("jogador_id"));
        registro.setTipoPontuacao(linha.getString("tipo_pontuacao"));
        registro.setValor(linha.getDouble("valor"));

        registro.setDataHoraRegistro(
                LocalDateTime.ofInstant(
                        linha.getInstant("data_hora_registro"),
                        ZoneOffset.UTC
                )
        );

        registro.setCancelada(linha.getBoolean("cancelada"));

        return registro;
    }
}