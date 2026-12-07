
// ALUNOS: Guilherme Torres Postigo e Théo Vera Aguiar da Costa

package academia;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;


public class TelaCadastroAluno extends JFrame {

    private final JTextField txtNome = new JTextField(20);
    private final JTextField txtIdade = new JTextField(20);
    private final JTextField txtPeso = new JTextField(20);
    private final JTextField txtAltura = new JTextField(20);
    private final JTextField txtObjetivo = new JTextField(20);

    private final AlunoDAO dao = new AlunoDAO();

    public TelaCadastroAluno() {
        super("Cadastro de Aluno - Academia");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(criarPainelCampos(), BorderLayout.CENTER);
        add(criarPainelBotoes(), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null); // centraliza na tela
        setResizable(false);
    }

    // Layout

    private JPanel criarPainelCampos() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        String[] rotulos = {"Nome:", "Idade:", "Peso (kg):", "Altura (m):", "Objetivo:"};
        JTextField[] campos = {txtNome, txtIdade, txtPeso, txtAltura, txtObjetivo};

        for (int i = 0; i < rotulos.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0;
            painel.add(new JLabel(rotulos[i]), gbc);

            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1;
            painel.add(campos[i], gbc);
        }
        return painel;
    }

    private JPanel criarPainelBotoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnIncluir = new JButton("Incluir");
        JButton btnLimpar = new JButton("Limpar");
        JButton btnApresentar = new JButton("Apresenta Dados");
        JButton btnSair = new JButton("Sair");

        btnIncluir.addActionListener(e -> incluir());
        btnLimpar.addActionListener(e -> limpar());
        btnApresentar.addActionListener(e -> apresentarDados());
        btnSair.addActionListener(e -> sair());

        painel.add(btnIncluir);
        painel.add(btnLimpar);
        painel.add(btnApresentar);
        painel.add(btnSair);
        return painel;
    }

    // Acoes dos botoes

    // Le os campos da tela e monta um objeto aluno
    private Aluno lerTela() {
        String nome = txtNome.getText();
        int idade = Integer.parseInt(txtIdade.getText().trim());
        float peso = Float.parseFloat(txtPeso.getText().trim().replace(',', '.'));
        float altura = Float.parseFloat(txtAltura.getText().trim().replace(',', '.'));
        String objetivo = txtObjetivo.getText();
        return new Aluno(nome, idade, peso, altura, objetivo);
    }


    private void incluir() {
        try {
            dao.incluir(lerTela());
            JOptionPane.showMessageDialog(this, "Aluno incluído com sucesso.");
        } catch (NumberFormatException ex) {
            mostrarErroNumero();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Não foi possível gravar no banco de dados:\n" + ex.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpar() {
        txtNome.setText("");
        txtIdade.setText("");
        txtPeso.setText("");
        txtAltura.setText("");
        txtObjetivo.setText("");
        txtNome.requestFocus();
    }


    private void apresentarDados() {
        try {
            Aluno aluno = lerTela();
            String json = aluno.toJson();

            JTextArea area = new JTextArea(json);
            area.setEditable(false);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

            JOptionPane.showMessageDialog(this, area, "Dados em JSON",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            mostrarErroNumero();
        }
    }


    private void sair() {
        int opcao = JOptionPane.showConfirmDialog(this, "Deseja sair do sistema?",
            "Sair", JOptionPane.YES_NO_OPTION);
        if (opcao == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    private void mostrarErroNumero() {
        JOptionPane.showMessageDialog(this,
            "Idade deve ser um número inteiro; peso e altura, números (ex.: 72,5 e 1,75).",
            "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaCadastroAluno().setVisible(true));
    }
}
