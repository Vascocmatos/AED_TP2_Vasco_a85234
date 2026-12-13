package R_W;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.PushbackInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

import Pessoas.ListaPessoas;
import Pessoas.Pessoa;

public class Leitura {
    public ListaPessoas leitura(String nomeFicheiro) throws IOException {
        return ler(Paths.get(nomeFicheiro));
    }

    public ListaPessoas ler(String nomeFicheiro) throws IOException {
        return ler(Paths.get(nomeFicheiro));
    }

    public ListaPessoas lerTexto(String nomeFicheiro) throws IOException {
        return lerTexto(Paths.get(nomeFicheiro));
    }

    public ListaPessoas lerTexto(Path ficheiro) throws IOException {
        ListaPessoas lista = new ListaPessoas();

        try (BufferedReader leitor = Files.newBufferedReader(
                ficheiro, StandardCharsets.UTF_8)) {
            int numeroRegisto = 0;
            String nome;

            while ((nome = leitor.readLine()) != null) {
                numeroRegisto++;
                String dataNascimento = leitor.readLine();
                String numero = leitor.readLine();

                if (dataNascimento == null || numero == null) {
                    throw new IOException(
                            "Registo " + numeroRegisto + " incompleto no ficheiro de texto.");
                }

                try {
                    nome = nome.trim();
                    dataNascimento = dataNascimento.trim();
                    numero = Integer.toString(Integer.parseInt(numero.trim()));
                    if (nome.isEmpty()) {
                        throw new IllegalArgumentException("O nome não pode estar vazio.");
                    }
                    lista.adicionarPessoa(new Pessoa(nome, dataNascimento, numero));
                } catch (IllegalArgumentException e) {
                    throw new IOException(
                            "Dados inválidos no registo " + numeroRegisto + ": "
                                    + e.getMessage(),
                            e);
                }
            }
        }

        return lista;
    }

    public ListaPessoas ler(Path ficheiro) throws IOException {
        ListaPessoas lista = new ListaPessoas();
        try (PushbackInputStream bytes = new PushbackInputStream(
                Files.newInputStream(ficheiro), 1);
                DataInputStream in = new DataInputStream(bytes)) {
            int numeroRegisto = 0;
            while (true) {
                int primeiroByte = bytes.read();
                if (primeiroByte == -1) {
                    break;
                }
                bytes.unread(primeiroByte);
                numeroRegisto++;

                try {
                    String nomeCompleto = in.readUTF();
                    int dia = in.readUnsignedByte();
                    int mes = in.readUnsignedByte();
                    int ano = in.readUnsignedShort();
                    int numero = in.readInt();
                    String dataNascimento = String.format(
                            Locale.ROOT, "%02d/%02d/%04d", dia, mes, ano);

                    lista.adicionarPessoa(new Pessoa(nomeCompleto, dataNascimento,
                            String.valueOf(numero)));
                } catch (EOFException e) {
                    throw new IOException(
                            "Registo " + numeroRegisto + " incompleto.",
                            e);
                } catch (IllegalArgumentException e) {
                    throw new IOException(
                            "Dados inválidos no registo " + numeroRegisto + ": "
                                    + e.getMessage(),
                            e);
                } catch (IOException e) {
                    throw new IOException(
                            "Não foi possível ler o registo " + numeroRegisto + ".",
                            e);
                }
            }
        }

        return lista;
    }
}
