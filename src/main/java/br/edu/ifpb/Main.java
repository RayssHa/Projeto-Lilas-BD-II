package br.edu.ifpb;

import br.edu.ifpb.model.*;
import br.edu.ifpb.repository.*;
import br.edu.ifpb.service.*;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

import com.datastax.oss.driver.api.core.CqlSession;

import java.net.InetSocketAddress;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        try (ConexaoBanco conexao = new ConexaoBanco()) {

            // Repositórios do MongoDB
            JogadorRepository jogadorRepository =new JogadorRepository(conexao.getMongoDatabase());
            JogoRepository jogoRepository =new JogoRepository(conexao.getMongoDatabase());
            PartidaRepository partidaRepository =new PartidaRepository(conexao.getMongoDatabase());
            // Repositórios do Cassandra
            RegistroPontuacaoRepository registroRepository =new RegistroPontuacaoRepository(conexao.getCassandraSession());
            SolicitacaoCancelamentoRepository solicitacaoRepository =new SolicitacaoCancelamentoRepository(conexao.getCassandraSession());

            System.out.println(" APLICACOAO LILAS");
            System.out.println("MongoDB conectado com sucesso!");
            System.out.println("Cassandra conectado com sucesso!");
            System.out.println("Cinco repositorios inicializados!");


            // Serviços
            JogadorService jogadorService =new JogadorService(jogadorRepository);

            JogoService jogoService = new JogoService(jogoRepository);

            PartidaService partidaService =new PartidaService(
                            partidaRepository,
                            jogoRepository,
                            jogadorRepository
                    );

            RegistroPontuacaoService registroService = new RegistroPontuacaoService(
                            registroRepository,
                            partidaRepository,
                            jogoRepository
                    );

            SolicitacaoCancelamentoService solicitacaoService =new SolicitacaoCancelamentoService(
                            partidaRepository,
                            registroRepository,
                            solicitacaoRepository
                    );

            System.out.println("Cinco servicos inicializados com sucesso!");

            Menu menu=new Menu(
                    jogadorService,
                    jogoService,
                    partidaService,
                    registroService,
                    solicitacaoService,
                    jogadorRepository,
                    jogoRepository,
                    partidaRepository,
                    registroRepository);
            menu.executar();

        } catch (Exception e) {
            System.out.println("Erro ao iniciar a aplicacao:");
            e.printStackTrace();
        }
        }
    }
