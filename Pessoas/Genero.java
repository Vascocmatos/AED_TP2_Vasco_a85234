package Pessoas;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import R_W.Escrita;

public class Genero {
    private ListaPessoas mulheres;
    private ListaPessoas homens;
    private ListaPessoas naoClassificadas;
    private final List<String> nomesFemininos;
    private final List<String> nomesMasculinos;

    public Genero() throws IOException {
        mulheres = new ListaPessoas();
        homens = new ListaPessoas();
        naoClassificadas = new ListaPessoas();
        nomesFemininos = lerNomes("/Pessoas/listas/feminino_limpo.txt");
        nomesMasculinos = lerNomes("/Pessoas/listas/masculino_limpo.txt");
    }

    public void organizar(ListaPessoas pessoas) {
        if (pessoas == null) {
            throw new IllegalArgumentException("A lista de pessoas não pode ser nula.");
        }
        mulheres = new ListaPessoas();
        homens = new ListaPessoas();
        naoClassificadas = new ListaPessoas();

        for (Pessoa pessoa : pessoas.getPessoas()) {
            adicionarPessoa(pessoa);
        }
    }

    public String adicionarPessoa(Pessoa pessoa) {
        if (pessoa == null || pessoa.getPrimeiroNome() == null
                || pessoa.getPrimeiroNome().trim().isEmpty()) {
            throw new IllegalArgumentException("A pessoa tem de ter um primeiro nome.");
        }

        String primeiroNome = pessoa.getPrimeiroNome().toLowerCase(Locale.ROOT);
        boolean nomeMasculino = pesquisaBinaria(nomesMasculinos, primeiroNome);
        boolean nomeFeminino = pesquisaBinaria(nomesFemininos, primeiroNome);

        if (nomeMasculino) {
            homens.adicionarPessoa(pessoa);
            return "homem";
        }

        if (nomeFeminino) {
            mulheres.adicionarPessoa(pessoa);
            return "mulher";
        }

        if (primeiroNome.endsWith("o")) {
            homens.adicionarPessoa(pessoa);
            return "homem";
        }

        if (primeiroNome.endsWith("a")) {
            mulheres.adicionarPessoa(pessoa);
            return "mulher";
        }

        naoClassificadas.adicionarPessoa(pessoa);
        return "não classificado";
    }

    public void gravarListas() throws IOException {
        gravarListas(Paths.get("output"));
    }

    public void gravarListas(Path diretorio) throws IOException {
        Files.createDirectories(diretorio);
        Escrita escrita = new Escrita();
        escrita.escrever(mulheres, diretorio.resolve("mulheres.bin"));
        escrita.escrever(homens, diretorio.resolve("homens.bin"));
    }

    private List<String> lerNomes(String recurso) throws IOException {
        List<String> nomes = new ArrayList<>();

        InputStream fluxo = Genero.class.getResourceAsStream(recurso);
        if (fluxo == null) {
            throw new IOException("Não foi encontrado o recurso de nomes: " + recurso);
        }

        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(fluxo, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                String nome = linha.trim();
                if (!nome.isEmpty() && !nome.endsWith(":")) {
                    nomes.add(nome.toLowerCase(Locale.ROOT));
                }
            }
        }

        Collections.sort(nomes);
        return nomes;
    }

    private boolean pesquisaBinaria(List<String> nomes, String nome) {
        int minimo = 0;
        int maximo = nomes.size() - 1;

        while (minimo <= maximo) {
            int meio = minimo + (maximo - minimo) / 2;
            int comparacao = nome.compareTo(nomes.get(meio));

            if (comparacao == 0) {
                return true;
            }
            if (comparacao < 0) {
                maximo = meio - 1;
            } else {
                minimo = meio + 1;
            }
        }

        return false;
    }

    public ListaPessoas getMulheres() {
        return mulheres;
    }

    public ListaPessoas getHomens() {
        return homens;
    }

    public ListaPessoas getNaoClassificadas() {
        return naoClassificadas;
    }
}
