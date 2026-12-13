import Pessoas.ListaPessoas;
import Pessoas.Pessoa;

public class TesteBiblioteca {
    public static void main(String[] args) {
        ListaPessoas lista = new ListaPessoas();
        Pessoa pessoa = new Pessoa("Maria Silva", "12/03/2000", "123456789");

        lista.adicionarPessoa(pessoa);

        if (lista.tamanho() != 1
                || !lista.getPessoa(0).getNome().equals("Maria Silva")) {
            throw new IllegalStateException("O teste da biblioteca falhou.");
        }

        System.out.println("Biblioteca OK: " + lista.tamanho() + " registo.");
    }
}