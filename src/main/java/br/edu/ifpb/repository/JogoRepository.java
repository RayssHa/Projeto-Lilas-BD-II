package br.edu.ifpb.repository;

import br.edu.ifpb.model.Jogo;
import br.edu.ifpb.model.TipoPontuacao;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class JogoRepository {

    private final MongoCollection<Document> colecao;

    public JogoRepository(MongoDatabase banco) {
        this.colecao = banco.getCollection("jogos");
    }

    // Salva um jogo no MongoDB
    public void salvar(Jogo jogo) {

        List<Document> tipos = new ArrayList<>();

        for (TipoPontuacao tipo : jogo.getTiposPontuacao()) {
            Document tipoDocumento = new Document("tipo", tipo.getTipo())
                    .append("valor", tipo.getValor());

            tipos.add(tipoDocumento);
        }

        Document documento = new Document("_id", jogo.getId())
                .append("nome", jogo.getNome())
                .append("quantidadeMinimaJogadores",
                        jogo.getQuantidadeMinimaJogadores())
                .append("quantidadeMaximaJogadores",
                        jogo.getQuantidadeMaximaJogadores())
                .append("instrucoes", jogo.getInstrucoes())
                .append("tiposPontuacao", tipos);

        colecao.insertOne(documento);
    }

    // Busca um jogo pelo ID
    public Jogo buscarPorId(String id) {
        Document documento = colecao.find(
                Filters.eq("_id", id)
        ).first();

        return converterParaJogo(documento);
    }

    // Lista todos os jogos cadastrados
    public List<Jogo> listarTodos() {
        List<Jogo> jogos = new ArrayList<>();

        for (Document documento : colecao.find()) {
            jogos.add(converterParaJogo(documento));
        }

        return jogos;
    }

    // Converte um documento do MongoDB em objeto Java
    private Jogo converterParaJogo(Document documento) {

        if (documento == null) {
            return null;
        }

        Jogo jogo = new Jogo();

        jogo.setId(documento.getString("_id"));
        jogo.setNome(documento.getString("nome"));

        jogo.setQuantidadeMinimaJogadores(
                documento.getInteger("quantidadeMinimaJogadores")
        );

        jogo.setQuantidadeMaximaJogadores(
                documento.getInteger("quantidadeMaximaJogadores")
        );

        jogo.setInstrucoes(documento.getString("instrucoes"));

        List<Document> tipos = documento.getList(
                "tiposPontuacao", Document.class
        );

        if (tipos != null) {
            for (Document tipoDocumento : tipos) {
                TipoPontuacao tipo = new TipoPontuacao(
                        tipoDocumento.getString("tipo"),
                        tipoDocumento.getDouble("valor")
                );

                jogo.adicionarTipoPontuacao(tipo);
            }
        }

        return jogo;
    }
}