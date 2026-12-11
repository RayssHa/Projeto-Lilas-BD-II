package br.edu.ifpb;

import br.edu.ifpb.model.*;
import br.edu.ifpb.repository.JogadorRepository;
import br.edu.ifpb.repository.JogoRepository;
import br.edu.ifpb.repository.PartidaRepository;
import br.edu.ifpb.repository.RegistroPontuacaoRepository;
import br.edu.ifpb.service.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Menu {

    private final Scanner scanner = new Scanner(System.in);

    private final JogadorService jogadorService;
    private final JogoService jogoService;
    private final PartidaService partidaService;
    private final RegistroPontuacaoService registroService;
    private final SolicitacaoCancelamentoService solicitacaoService;

    private final JogadorRepository jogadorRepository;
    private final JogoRepository jogoRepository;
    private final PartidaRepository partidaRepository;
    private final RegistroPontuacaoRepository registroRepository;

    public Menu(
            JogadorService jogadorService,
            JogoService jogoService,
            PartidaService partidaService,
            RegistroPontuacaoService registroService,
            SolicitacaoCancelamentoService solicitacaoService,
            JogadorRepository jogadorRepository,
            JogoRepository jogoRepository,
            PartidaRepository partidaRepository,
            RegistroPontuacaoRepository registroRepository) {

        this.jogadorService = jogadorService;
        this.jogoService = jogoService;
        this.partidaService = partidaService;
        this.registroService = registroService;
        this.solicitacaoService = solicitacaoService;

        this.jogadorRepository = jogadorRepository;
        this.jogoRepository = jogoRepository;
        this.partidaRepository = partidaRepository;
        this.registroRepository = registroRepository;
    }


    private  void exibirMenu() {
        System.out.println("\n********** APLICACAO LILAS **********");
        System.out.println("1 - Cadastrar jogador");
        System.out.println("2 - Cadastrar jogo");
        System.out.println("3 - Criar partida");
        System.out.println("4 - Confirmar presença");
        System.out.println("5 - Registrar pontuacao");
        System.out.println("6 - Solicitar cancelamento de pontuacao");
        System.out.println("7 - Aprovar cancelamento");
        System.out.println("8 - Rejeitar cancelamento");
        System.out.println("0 - Sair");

        System.out.print("Escolha uma opcao: ");
    }

    private  void cadastrarJogador() {
        System.out.println("\n--- CADASTRO DE JOGADOR ---");

        System.out.print("Nome: ");
        String nome = scanner.nextLine();

        System.out.print("E-mail: ");
        String email = scanner.nextLine();

        System.out.print("Senha: ");
        String senha = scanner.nextLine();

        try {
            Jogador jogador = jogadorService.cadastrar(nome, email, senha);

            System.out.println("\nJogador cadastrado com sucesso!");
            System.out.println("ID: " + jogador.getId());

        } catch (IllegalArgumentException e) {
            System.out.println("\nErro ao cadastrar jogador: " + e.getMessage());
        }
    }
    private  void cadastrarJogo() {
        System.out.println("\n**** CADASTRO DE JOGO ****");

        try {
            Jogo jogo = new Jogo();

            System.out.print("Nome do jogo: ");
            jogo.setNome(scanner.nextLine());

            System.out.print("Quantidade minima de jogadores: ");
            jogo.setQuantidadeMinimaJogadores(Integer.parseInt(scanner.nextLine()));

            System.out.print("Quantidade maxima de jogadores: ");
            jogo.setQuantidadeMaximaJogadores(Integer.parseInt(scanner.nextLine()));
            System.out.print("Instrucoes do jogo: ");
            jogo.setInstrucoes(scanner.nextLine());
            System.out.println("\n--- TIPOS DE PONTUACAO ---");
            String continuar;
            do {
                System.out.print("Nome do tipo de pontuacao: ");
                String tipo = scanner.nextLine();
                System.out.print("Valor da pontuacao: ");
                double valor = Double.parseDouble(scanner.nextLine());
                jogo.adicionarTipoPontuacao(new TipoPontuacao(tipo, valor));
                System.out.print("Adicionar outro tipo? (s/n): ");
                continuar = scanner.nextLine();
            } while (continuar.equalsIgnoreCase("s"));
            jogoService.cadastrar(jogo);
            System.out.println("\nJogo cadastrado com sucesso!");
            System.out.println("ID: " + jogo.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("\nErro ao cadastrar jogo: " + e.getMessage());
        }
    }
    private  void criarPartida() {

        System.out.println("\n--- CRIAR PARTIDA ---");

        try {
            System.out.println("\nJogos cadastrados:");

            for (Jogo jogo : jogoRepository.listarTodos()) {
                System.out.println(
                        "ID: " + jogo.getId()
                                + " | Nome: " + jogo.getNome()
                );
            }

            System.out.print("\nInforme o ID do jogo: ");
            String jogoId = scanner.nextLine();

            System.out.println("\nJogadores cadastrados:");

            for (Jogador jogador : jogadorRepository.listarTodos()) {
                System.out.println(
                        "ID: " + jogador.getId()
                                + " | Nome: " + jogador.getNome()
                );
            }

            System.out.print(
                    "\nInforme os IDs dos jogadores separados por virgula: "
            );

            String entradaIds = scanner.nextLine();

            List<String> jogadorIds = new ArrayList<>();

            for (String id : entradaIds.split(",")) {
                jogadorIds.add(id.trim());
            }

            System.out.print(
                    "\nData e hora (formato: 2026-12-15T18:30): "
            );

            LocalDateTime dataHora = LocalDateTime.parse(
                    scanner.nextLine()
            );

            System.out.print("Local da partida: ");
            String local = scanner.nextLine();

            partidaService.criarPartida(
                    jogoId,
                    dataHora,
                    local,
                    jogadorIds
            );

            System.out.println("\nPartida criada com sucesso!");

        } catch (DateTimeParseException e) {
            System.out.println(
                    "\nFormato de data invalido. Utilize AAAA-MM-DDTHH:MM."
            );

        } catch (IllegalArgumentException e) {
            System.out.println(
                    "\nErro ao criar partida: " + e.getMessage()
            );
        }
    }
    private  void confirmarPresenca() {
        System.out.println("\n--- CONFIRMAR PRESENCA ---");

        System.out.print("ID da partida: ");
        String partidaId = scanner.nextLine();

        System.out.print("ID do jogador: ");
        String jogadorId = scanner.nextLine();

        try {
            partidaService.confirmarPresenca(partidaId, jogadorId);

            System.out.println("\nPresenca confirmada com sucesso!");

        } catch (IllegalArgumentException e) {
            System.out.println(
                    "\nErro ao confirmar presenca: " + e.getMessage()
            );
        }
    }
    private  void registrarPontuacao() {
        System.out.println("\n--- REGISTRAR PONTUACAO ---");
        try {
            System.out.print("ID da partida: ");
            String partidaId = scanner.nextLine();

            Partida partida = partidaRepository.buscarPorId(partidaId);

            if (partida == null) {
                System.out.println("Partida nao encontrada!");
                return;
            }

            Jogo jogo = jogoRepository.buscarPorId(partida.getJogoId());

            if (jogo == null) {
                System.out.println("Jogo nao encontrado!");
                return;
            }

            System.out.println("\nTipos de pontuacao disponiveis:");

            for (TipoPontuacao tipo : jogo.getTiposPontuacao()) {
                System.out.println(
                        "Tipo: " + tipo.getTipo()
                                + " | Valor: " + tipo.getValor()
                );
            }

            System.out.print("\nID do jogador: ");
            String jogadorId = scanner.nextLine();

            System.out.print("Tipo de pontuacao: ");
            String tipoPontuacao = scanner.nextLine();

            registroService.registrarPontuacao(
                    partidaId,
                    jogadorId,
                    tipoPontuacao
            );

            System.out.println("\nPontuacao registrada com sucesso!");

            } catch (IllegalArgumentException e) {
            System.out.println(
                    "\nErro ao registrar pontuacao: " + e.getMessage()
            );
        }
    }
    private  void solicitarCancelamento() {

        System.out.println("\n--- SOLICITAR CANCELAMENTO ---");

        try {
            System.out.print("ID da partida: ");
            String partidaId = scanner.nextLine();

            Partida partida = partidaRepository.buscarPorId(partidaId);

            if (partida == null) {
                System.out.println("Partida nao encontrada!");
                return;
            }

            System.out.print("ID do jogador que registrou a pontuacao: ");
            String jogadorId = scanner.nextLine();

            List<RegistroPontuacao> registros =
                    registroRepository.buscarPorPartidaEJogador(
                            partidaId, jogadorId
                    );

            if (registros.isEmpty()) {
                System.out.println("Nenhuma pontuacao encontrada!");
                return;
            }

            System.out.println("\nPontuacoes encontradas:");

            for (RegistroPontuacao registro : registros) {
                System.out.println(
                        "ID: " + registro.getId()
                                + " | Tipo: " + registro.getTipoPontuacao()
                                + " | Valor: " + registro.getValor()
                                + " | Cancelada: " + registro.isCancelada()
                );
            }

            System.out.print("\nID da pontuacao que deseja cancelar: ");
            String registroId = scanner.nextLine();

            RegistroPontuacao registroSelecionado = null;

            for (RegistroPontuacao registro : registros) {
                if (registro.getId().equals(registroId)) {
                    registroSelecionado = registro;
                    break;
                }
            }

            if (registroSelecionado == null) {
                System.out.println("Pontuacao nao encontrada!");
                return;
            }

            System.out.print("ID do jogador que esta solicitando: ");
            String solicitanteId = scanner.nextLine();

            SolicitacaoCancelamento solicitacao =
                    solicitacaoService.solicitarCancelamento(
                            partida,
                            registroSelecionado,
                            solicitanteId
                    );

            System.out.println("\nSolicitacao criada!");
            System.out.println("ID da solicitacao: " + solicitacao.getId());

        } catch (IllegalArgumentException e) {
            System.out.println(
                    "\nErro ao solicitar cancelamento: " + e.getMessage()
            );
        }
    }
    private  void aprovarCancelamento() {

        System.out.println("\n--- APROVAR CANCELAMENTO ---");

        try {
            System.out.print("ID da solicitacao: ");
            String solicitacaoId = scanner.nextLine();

            System.out.print("ID da partida: ");
            String partidaId = scanner.nextLine();

            Partida partida = partidaRepository.buscarPorId(partidaId);

            if (partida == null) {
                System.out.println("Partida nao encontrada!");
                return;
            }

            System.out.print("ID do jogador que esta aprovando: ");
            String jogadorId = scanner.nextLine();

            solicitacaoService.aprovarCancelamento(
                    solicitacaoId,
                    jogadorId,
                    partida
            );

            System.out.println("\nAprovacao registrada com sucesso!");

        } catch (IllegalArgumentException e) {
            System.out.println(
                    "\nErro ao aprovar cancelamento: " + e.getMessage()
            );
        }
    }
    private  void rejeitarCancelamento() {

        System.out.println("\n--- REJEITAR CANCELAMENTO ---");

        try {
            System.out.print("ID da solicitacao: ");
            String solicitacaoId = scanner.nextLine();

            System.out.print("ID da partida: ");
            String partidaId = scanner.nextLine();

            Partida partida = partidaRepository.buscarPorId(partidaId);

            if (partida == null) {
                System.out.println("Partida nao encontrada!");
                return;
            }

            System.out.print("ID do jogador que esta rejeitando: ");
            String jogadorId = scanner.nextLine();

            solicitacaoService.rejeitarCancelamento(
                    solicitacaoId,
                    jogadorId,
                    partida
            );

            System.out.println("\nCancelamento rejeitado!");
            System.out.println("A pontuacao permanece valida.");

        } catch (IllegalArgumentException e) {
            System.out.println(
                    "\nErro ao rejeitar cancelamento: " + e.getMessage()
            );
        }
    }

    public void executar() {
        int opcao;

        do {
            exibirMenu();

            try {
                opcao = Integer.parseInt(scanner.nextLine());

                switch (opcao) {
                    case 1:
                        cadastrarJogador();
                        break;

                    case 2:
                        cadastrarJogo();
                        break;

                    case 3:
                        criarPartida();
                        break;

                    case 4:
                        confirmarPresenca();
                        break;

                    case 5:
                        registrarPontuacao();
                        break;

                    case 6:
                        solicitarCancelamento();
                        break;

                    case 7:
                        aprovarCancelamento();
                        break;

                    case 8:
                        rejeitarCancelamento();
                        break;

                    case 0:
                        System.out.println("Encerrando o Projeto Lilas...");
                        break;

                    default:
                        System.out.println("Opcao invalida!");
                }

            } catch (NumberFormatException e) {
                System.out.println("Digite somente numeros!");
                opcao = -1;
            }

        } while (opcao != 0);
    }

}
