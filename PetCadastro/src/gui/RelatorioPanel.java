package gui;

import dao.RelatorioDAO;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.LocalDate;

/** Geração dos relatórios .txt na pasta "relatorios". */
public class RelatorioPanel extends JPanel {

    private final RelatorioDAO dao = new RelatorioDAO();
    private final JComboBox<String> cmbMes = new JComboBox<>();
    private final JTextArea previa = new JTextArea();

    public RelatorioPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        for (int m = 1; m <= 12; m++) {
            cmbMes.addItem(m + " - " + RelatorioDAO.nomeMes(m));
        }
        cmbMes.setSelectedIndex(LocalDate.now().getMonthValue() - 1);

        JButton b1 = new JButton("Todos os clientes e seus animais");
        JButton b2 = new JButton("Animais aniversariantes do mês");
        JButton b3 = new JButton("Clientes aniversariantes do mês");

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topo.add(b1);
        topo.add(new JLabel("Mês:"));
        topo.add(cmbMes);
        topo.add(b2);
        topo.add(b3);
        add(topo, BorderLayout.NORTH);

        previa.setEditable(false);
        previa.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(previa), BorderLayout.CENTER);

        b1.addActionListener(e -> gerar(() -> dao.gerarTodosClientesEAnimais(arquivo("todos_clientes_animais"))));
        b2.addActionListener(e -> gerar(() -> dao.gerarAnimaisAniversariantes(mes(), arquivo("animais_aniversariantes_mes" + mes()))));
        b3.addActionListener(e -> gerar(() -> dao.gerarClientesAniversariantes(mes(), arquivo("clientes_aniversariantes_mes" + mes()))));
    }

    private int mes() {
        return cmbMes.getSelectedIndex() + 1;
    }

    private Path arquivo(String nome) {
        return Paths.get("relatorios", nome + ".txt");
    }

    private interface Geracao {
        Path executar() throws SQLException, IOException;
    }

    private void gerar(Geracao g) {
        try {
            Path p = g.executar();
            previa.setText(java.nio.file.Files.readString(p));
            previa.setCaretPosition(0);
            Util.sucesso(this, "Relatório gerado com sucesso em:\n" + p.toAbsolutePath());
        } catch (SQLException e) {
            Util.erro(this, e);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao gravar o arquivo: " + e.getMessage(), "Erro",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
