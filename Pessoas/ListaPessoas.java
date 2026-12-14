package Pessoas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class ListaPessoas {
    private ArrayList<Pessoa> pessoas;

    public ListaPessoas() {
        this.pessoas = new ArrayList<>();
    }

    public void adicionarPessoa(Pessoa pessoa) {
        if (pessoa == null) {
            throw new IllegalArgumentException("A pessoa não pode ser nula.");
        }
        pessoas.add(pessoa);
    }

    public void removerPessoa(int indice) {
        if (indice >= 0 && indice < pessoas.size()) {
            pessoas.remove(indice);
        }
    }

    public Pessoa getPessoa(int indice) {
        if (indice >= 0 && indice < pessoas.size()) {
            return pessoas.get(indice);
        }
        return null;
    }

    public int tamanho() {
        return pessoas.size();
    }

    public ArrayList<Pessoa> getPessoas() {
        return new ArrayList<>(pessoas);
    }

    public void ordenarPorNome() {
        Collections.sort(pessoas, Comparator.comparing(
                Pessoa::getNome,
                Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)));
    }

    public void ordenarPorDataNascimento() {
        Collections.sort(pessoas, Comparator.comparing(
                pessoa -> DataNascimento.converter(pessoa.getDataNascimento())));
    }

    public ListaPessoas maioresDeIdade() {
        return filtrarPorIdade(true);
    }

    public ListaPessoas menoresDeIdade() {
        return filtrarPorIdade(false);
    }

    public boolean removerPessoa(Pessoa pessoa) {
        return pessoas.remove(pessoa);
    }

    private ListaPessoas filtrarPorIdade(boolean maiorDeIdade) {
        ListaPessoas resultado = new ListaPessoas();
        for (Pessoa pessoa : pessoas) {
            if ((maiorDeIdade && pessoa.getIdade() >= 18)
                    || (!maiorDeIdade && pessoa.getIdade() < 18)) {
                resultado.adicionarPessoa(pessoa);
            }
        }
        return resultado;
    }

    public void listarPessoas() {
        for (int i = 0; i < pessoas.size(); i++) {
            System.out.println((i + 1) + " - " + pessoas.get(i));
        }
    }
}
