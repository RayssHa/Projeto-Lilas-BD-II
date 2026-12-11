package br.edu.ifpb.repository;

import br.edu.ifpb.model.Partida;
import br.edu.ifpb.model.ParticipantePartida;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PartidaRepository {

    private final MongoCollection<Document> colecao;

    public PartidaRepository(MongoDatabase banco) {
        this.colecao = banco.getCollection("partidas");
    }

    // Salva uma partida no MongoDB
    public void salvar(Partida partida) {

        List<Document> participantes = new ArrayList<>();

        for (ParticipantePartida participante : partida.getParticipantes()) {

            Document participanteDocumento =
                    new Document("jogadorId", participante.getJogadorId())
                            .append("confirmado", participante.isConfirmado());

            participantes.add(participanteDocumento);
        }

        Document documento = new Document("_id", partida.getId())
                .append("jogoId", partida.getJogoId())
                .append("dataHora", partida.getDataHora().toString())
                .append("local", partida.getLocal())
                .append("participantes", participantes);

        colecao.replaceOne(Filters.eq("_id", partida.getId()),documento,new ReplaceOptions().upsert(true));
    }

    // Busca uma partida pelo ID
    public Partida buscarPorId(String id) {

        Document documento = colecao.find(
                Filters.eq("_id", id)
        ).first();

        return converterParaPartida(documento);
    }

    // Lista todas as partidas
    public List<Partida> listarTodas() {

        List<Partida> partidas = new ArrayList<>();

        for (Document documento : colecao.find()) {
            partidas.add(converterParaPartida(documento));
        }

        return partidas;
    }

    // Busca partidas de um determinado jogo
    public List<Partida> buscarPorJogo(String jogoId) {

        List<Partida> partidas = new ArrayList<>();

        for (Document documento :
                colecao.find(Filters.eq("jogoId", jogoId))) {

            partidas.add(converterParaPartida(documento));
        }

        return partidas;
    }

    // Converte um documento MongoDB em objeto Java
    private Partida converterParaPartida(Document documento) {

        if (documento == null) {
            return null;
        }

        Partida partida = new Partida();

        partida.setId(documento.getString("_id"));
        partida.setJogoId(documento.getString("jogoId"));
        partida.setDataHora(
                LocalDateTime.parse(documento.getString("dataHora"))
        );
        partida.setLocal(documento.getString("local"));

        List<Document> participantes = documento.getList(
                "participantes", Document.class
        );

        if (participantes != null) {

            for (Document participanteDocumento : participantes) {

                ParticipantePartida participante =
                        new ParticipantePartida(
                                participanteDocumento.getString("jogadorId")
                        );

                participante.setConfirmado(
                        participanteDocumento.getBoolean("confirmado", false)
                );

                partida.adicionarParticipante(
                        participante.getJogadorId()
                );

                // Restaura a confirmação do participante
                if (participante.isConfirmado()) {
                    partida.confirmarPresenca(
                            participante.getJogadorId()
                    );
                }
            }
        }

        return partida;
    }
}
