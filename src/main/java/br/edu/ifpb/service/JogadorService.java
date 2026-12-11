package br.edu.ifpb.service;

import br.edu.ifpb.model.Jogador;
import br.edu.ifpb.repository.JogadorRepository;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class JogadorService {

    private final JogadorRepository jogadorRepository;

    public JogadorService(JogadorRepository jogadorRepository) {
        this.jogadorRepository = jogadorRepository;
    }

    public Jogador cadastrar(String nome, String email, String senha) {

        validarDados(nome, email, senha);

        Jogador jogadorExistente =
                jogadorRepository.buscarPorEmail(email);

        if (jogadorExistente != null) {
            throw new IllegalArgumentException(
                    "Este e-mail já está cadastrado."
            );
        }

        String senhaHash = gerarHashSenha(senha);

        Jogador jogador = new Jogador(
                nome,
                email,
                senhaHash
        );

        jogadorRepository.salvar(jogador);

        return jogador;
    }

    private void validarDados(
            String nome,
            String email,
            String senha
    ) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome é obrigatório."
            );
        }

        if (email == null || email.isBlank()
                || !email.contains("@")) {
            throw new IllegalArgumentException(
                    "Informe um e-mail válido."
            );
        }

        if (senha == null || senha.length() < 8) {
            throw new IllegalArgumentException(
                    "A senha deve possuir pelo menos 8 caracteres."
            );
        }
    }

    private String gerarHashSenha(String senha) {

        try {
            int iteracoes = 65536;
            byte[] salt = new byte[16];

            SecureRandom random = new SecureRandom();
            random.nextBytes(salt);

            PBEKeySpec spec = new PBEKeySpec(
                    senha.toCharArray(),
                    salt,
                    iteracoes,
                    256
            );

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            spec.clearPassword();

            return iteracoes + ":"
                    + Base64.getEncoder().encodeToString(salt) + ":"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erro ao proteger a senha.", e
            );
        }
    }
}