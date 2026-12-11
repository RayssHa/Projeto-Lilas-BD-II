package br.edu.ifpb.service;

import br.edu.ifpb.model.Jogo;
import br.edu.ifpb.repository.JogoRepository;

public class JogoService {

    private final JogoRepository jogoRepository;

    public JogoService(JogoRepository jogoRepository) {
        this.jogoRepository = jogoRepository;
    }

    public Jogo cadastrar(Jogo jogo) {

        validarJogo(jogo);

        boolean nomeExistente = jogoRepository.listarTodos()
                .stream()
                .anyMatch(j ->
                        j.getNome().equalsIgnoreCase(jogo.getNome())
                );

        if (nomeExistente) {
            throw new IllegalArgumentException(
                    "Já existe um jogo cadastrado com esse nome."
            );
        }

        jogoRepository.salvar(jogo);

        return jogo;
    }

    private void validarJogo(Jogo jogo) {

        if (jogo == null) {
            throw new IllegalArgumentException(
                    "O jogo não pode ser nulo."
            );
        }

        if (jogo.getNome() == null || jogo.getNome().isBlank()) {
            throw new IllegalArgumentException(
                    "O nome do jogo é obrigatório."
            );
        }

        if (jogo.getInstrucoes() == null
                || jogo.getInstrucoes().isBlank()) {
            throw new IllegalArgumentException(
                    "As instruções do jogo são obrigatórias."
            );
        }

        if (jogo.getQuantidadeMinimaJogadores() < 1) {
            throw new IllegalArgumentException(
                    "A quantidade mínima de jogadores deve ser pelo menos 1."
            );
        }

        if (jogo.getQuantidadeMaximaJogadores()
                < jogo.getQuantidadeMinimaJogadores()) {
            throw new IllegalArgumentException(
                    "A quantidade máxima não pode ser menor que a mínima."
            );
        }

        if (jogo.getTiposPontuacao() == null
                || jogo.getTiposPontuacao().isEmpty()) {
            throw new IllegalArgumentException(
                    "O jogo deve possuir pelo menos um tipo de pontuação."
            );
        }

        for (var tipo : jogo.getTiposPontuacao()) {

            if (tipo.getTipo() == null || tipo.getTipo().isBlank()) {
                throw new IllegalArgumentException(
                        "O tipo de pontuação deve possuir um nome."
                );
            }
        }
    }
}