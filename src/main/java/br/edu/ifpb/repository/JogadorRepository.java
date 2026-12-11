package br.edu.ifpb.repository;

import br.edu.ifpb.model.Jogador;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class JogadorRepository {

    private final MongoCollection<Document> colecao;

    public JogadorRepository(MongoDatabase banco) {
        this.colecao = banco.getCollection("jogadores");
    }

    // Cadastra um jogador
    public void salvar(Jogador jogador) {
        Document documento = new Document("_id", jogador.getId())
                .append("nome", jogador.getNome())
                .append("email", jogador.getEmail())
                .append("senhaHash", jogador.getSenhaHash());

        colecao.insertOne(documento);
    }

    // Busca um jogador pelo e-mail
    public Jogador buscarPorEmail(String email) {
        Document documento = colecao.find(
                Filters.eq("email", email)
        ).first();

        return converterParaJogador(documento);
    }

    // Busca um jogador pelo ID
    public Jogador buscarPorId(String id) {
        Document documento = colecao.find(
                Filters.eq("_id", id)
        ).first();

        return converterParaJogador(documento);
    }

    // Lista todos os jogadores
    public List<Jogador> listarTodos() {
        List<Jogador> jogadores = new ArrayList<>();

        for (Document documento : colecao.find()) {
            jogadores.add(converterParaJogador(documento));
        }

        return jogadores;
    }

    // Converte um documento do MongoDB em objeto Java
    private Jogador converterParaJogador(Document documento) {
        if (documento == null) {
            return null;
        }

        Jogador jogador = new Jogador();
        jogador.setNome(documento.getString("nome"));
        jogador.setEmail(documento.getString("email"));
        jogador.setSenhaHash(documento.getString("senhaHash"));

        // Recupera o ID gerado no cadastro
        return criarJogadorComId(documento, jogador);
    }

    private Jogador criarJogadorComId(Document documento, Jogador jogador) {
        // O ID será atribuído pelo método de conversão
        jogador.setId(documento.getString("_id"));
        return jogador;
    }



}