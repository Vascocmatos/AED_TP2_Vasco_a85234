package R_W;

import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import Pessoas.DataNascimento;
import Pessoas.ListaPessoas;
import Pessoas.Pessoa;

public class Escrita {
    public void escrever(ListaPessoas pessoas, String nomeFicheiro) throws IOException {
        escrever(pessoas, Paths.get(nomeFicheiro));
    }

    public void escrever(ListaPessoas pessoas, Path ficheiro) throws IOException {
        if (pessoas == null) {
            throw new IllegalArgumentException("A lista de pessoas não pode ser nula.");
        }

        List<RegistoBinario> registos = new ArrayList<>();
        for (Pessoa pessoa : pessoas.getPessoas()) {
            registos.add(prepararRegisto(pessoa));
        }

        try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(ficheiro))) {
            for (RegistoBinario registo : registos) {
                out.writeUTF(registo.nome);
                out.writeByte(registo.dia);
                out.writeByte(registo.mes);
                out.writeShort(registo.ano);
                out.writeInt(registo.numero);
            }
        }
    }

    private RegistoBinario prepararRegisto(Pessoa pessoa) throws IOException {
        try {
            if (pessoa == null) {
                throw new IllegalArgumentException("A pessoa não pode ser nula.");
            }
            if (pessoa.getNome() == null || pessoa.getNome().trim().isEmpty()) {
                throw new IllegalArgumentException("O nome não pode estar vazio.");
            }
            DataNascimento.converter(pessoa.getDataNascimento());
            String[] partesData = pessoa.getDataNascimento().split("/");
            return new RegistoBinario(
                    pessoa.getNome(),
                    Integer.parseInt(partesData[0]),
                    Integer.parseInt(partesData[1]),
                    Integer.parseInt(partesData[2]),
                    Integer.parseInt(pessoa.getNumero()));
        } catch (IllegalArgumentException e) {
            throw new IOException("Dados inválidos ao gravar um registo.", e);
        }
    }

    private static class RegistoBinario {
        private final String nome;
        private final int dia;
        private final int mes;
        private final int ano;
        private final int numero;

        private RegistoBinario(String nome, int dia, int mes, int ano, int numero) {
            this.nome = nome;
            this.dia = dia;
            this.mes = mes;
            this.ano = ano;
            this.numero = numero;
        }
    }
}
