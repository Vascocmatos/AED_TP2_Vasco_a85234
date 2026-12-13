import Pessoas.DataNascimento;
import Pessoas.ListaPessoas;
import Pessoas.Pessoa;
import R_W.Leitura;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;

public class TP3App extends JFrame {
    private final JTextField caminhoFicheiro = new JTextField();
    private final JLabel estado = new JLabel("Seleciona um ficheiro binário do TP2.");
    private final TabelaPessoasModel modeloTabela = new TabelaPessoasModel();
    private final Leitura leitura = new Leitura();
    private boolean alteracoesNaoGuardadas;

    public TP3App() {
        super("TP3 - Gestão de registos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 500);
        setLocationRelativeTo(null);

        JButton escolherFicheiro = new JButton("Procurar...");
        escolherFicheiro.addActionListener(evento -> escolherFicheiro());

        JButton carregar = new JButton("Carregar");
        carregar.addActionListener(evento -> carregarFicheiro());

        JButton adicionar = new JButton("Adicionar pessoa");
        adicionar.addActionListener(evento -> adicionarPessoa());

        JButton ordenar = new JButton("Ordenar por nome");
        ordenar.addActionListener(evento -> ordenarPorNome());

        JButton ordenarData = new JButton("Ordenar por data de nascimento");
        ordenarData.addActionListener(evento -> ordenarPorDataNascimento());

        JPanel controlos = new JPanel(new BorderLayout(8, 8));
        controlos.add(new JLabel("Ficheiro de dados:"), BorderLayout.WEST);
        controlos.add(caminhoFicheiro, BorderLayout.CENTER);

        JPanel botoesFicheiro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoesFicheiro.add(escolherFicheiro);
        botoesFicheiro.add(carregar);
        controlos.add(botoesFicheiro, BorderLayout.EAST);

        JPanel acoesLista = new JPanel();
        acoesLista.setLayout(new BoxLayout(acoesLista, BoxLayout.Y_AXIS));
        acoesLista.setBorder(BorderFactory.createTitledBorder("Ações"));
        prepararBotaoAcao(adicionar);
        prepararBotaoAcao(ordenar);
        prepararBotaoAcao(ordenarData);
        acoesLista.add(adicionar);
        acoesLista.add(Box.createVerticalStrut(8));
        acoesLista.add(ordenar);
        acoesLista.add(Box.createVerticalStrut(8));
        acoesLista.add(ordenarData);

        JTable tabela = new JTable(modeloTabela);
        tabela.setFillsViewportHeight(true);

        JPanel conteudo = new JPanel(new BorderLayout(8, 8));
        conteudo.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        conteudo.add(controlos, BorderLayout.NORTH);
        conteudo.add(new JScrollPane(tabela), BorderLayout.CENTER);
        conteudo.add(acoesLista, BorderLayout.EAST);
        conteudo.add(estado, BorderLayout.SOUTH);

        setContentPane(conteudo);
    }

    private void escolherFicheiro() {
        JFileChooser seletor = new JFileChooser();
        if (seletor.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            caminhoFicheiro.setText(seletor.getSelectedFile().getAbsolutePath());
        }
    }

    private void carregarFicheiro() {
        String caminho = caminhoFicheiro.getText().trim();
        if (caminho.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Indica ou procura um ficheiro.",
                    "Ficheiro em falta",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (alteracoesNaoGuardadas) {
            int substituir = JOptionPane.showConfirmDialog(
                    this,
                    "Carregar outro ficheiro vai descartar as pessoas adicionadas. Continuar?",
                    "Alterações por guardar",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (substituir != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            ListaPessoas carregadas = leitura.leitura(caminho);
            modeloTabela.setPessoas(carregadas);
            alteracoesNaoGuardadas = false;
            estado.setText(carregadas.tamanho() + " registo(s) carregado(s).");
        } catch (IOException e) {
            estado.setText("Não foi possível carregar o ficheiro.");
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Erro ao carregar",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void adicionarPessoa() {
        JTextField nome = new JTextField();
        JTextField dataNascimento = new JTextField();
        JTextField numero = new JTextField();

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("Nome completo:"));
        formulario.add(nome);
        formulario.add(new JLabel("Data de nascimento (DD/MM/AAAA):"));
        formulario.add(dataNascimento);
        formulario.add(new JLabel("Número:"));
        formulario.add(numero);

        while (true) {
            int opcao = JOptionPane.showConfirmDialog(
                    this,
                    formulario,
                    "Adicionar pessoa",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (opcao != JOptionPane.OK_OPTION) {
                return;
            }

            try {
                String nomeCompleto = nome.getText().trim();
                if (nomeCompleto.isEmpty()) {
                    throw new IllegalArgumentException("O nome não pode estar vazio.");
                }

                String data = dataNascimento.getText().trim();
                DataNascimento.converter(data);

                String identificador = numero.getText().trim();
                Integer.parseInt(identificador);

                Pessoa pessoa = new Pessoa(nomeCompleto, data, identificador);
                modeloTabela.adicionarPessoa(pessoa);
                alteracoesNaoGuardadas = true;
                estado.setText("Pessoa adicionada (ainda não gravada). Total: "
                        + modeloTabela.getRowCount() + ".");
                return;
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "Não foi possível adicionar a pessoa: " + e.getMessage(),
                        "Dados inválidos",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void ordenarPorNome() {
        modeloTabela.ordenarPorNome();
        if (modeloTabela.getRowCount() > 1) {
            alteracoesNaoGuardadas = true;
        }
        estado.setText("Lista ordenada por nome. Total: "
                + modeloTabela.getRowCount() + ".");
    }

    private void ordenarPorDataNascimento() {
        modeloTabela.ordenarPorDataNascimento();
        if (modeloTabela.getRowCount() > 1) {
            alteracoesNaoGuardadas = true;
        }
        estado.setText("Lista ordenada por data de nascimento. Total: "
                + modeloTabela.getRowCount() + ".");
    }

    private void prepararBotaoAcao(JButton botao) {
        botao.setAlignmentX(Component.LEFT_ALIGNMENT);
        botao.setMaximumSize(new Dimension(220, botao.getPreferredSize().height));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TP3App().setVisible(true));
    }

    private static class TabelaPessoasModel extends AbstractTableModel {
        private final String[] colunas = {"Nome", "Data de nascimento", "Número"};
        private ListaPessoas pessoas = new ListaPessoas();

        public void setPessoas(ListaPessoas pessoas) {
            this.pessoas = pessoas;
            fireTableDataChanged();
        }

        public void adicionarPessoa(Pessoa pessoa) {
            int linha = pessoas.tamanho();
            pessoas.adicionarPessoa(pessoa);
            fireTableRowsInserted(linha, linha);
        }

        public void ordenarPorNome() {
            pessoas.ordenarPorNome();
            fireTableDataChanged();
        }

        public void ordenarPorDataNascimento() {
            pessoas.ordenarPorDataNascimento();
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return pessoas.tamanho();
        }

        @Override
        public int getColumnCount() {
            return colunas.length;
        }

        @Override
        public String getColumnName(int coluna) {
            return colunas[coluna];
        }

        @Override
        public Object getValueAt(int linha, int coluna) {
            Pessoa pessoa = pessoas.getPessoa(linha);
            switch (coluna) {
                case 0:
                    return pessoa.getNome();
                case 1:
                    return pessoa.getDataNascimento();
                case 2:
                    return pessoa.getNumero();
                default:
                    throw new IndexOutOfBoundsException("Coluna inválida: " + coluna);
            }
        }
    }
}
