package gui;

import dao.RacaDAO;
import modelo.Raca;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RacaPanel extends JPanel {

    private final RacaDAO dao = new RacaDAO();
    private List<Raca> racas = new ArrayList<>();

    private final JTextField txtId = Util.campoId();
    private final JTextField txtNome = new JTextField();
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[]{Raca.CACHORRO, Raca.GATO});
    private final JLabel lblStatus = new JLabel("Novo cadastro");
    private final JCheckBox chkInativos = new JCheckBox("Mostrar inativos");
    private final JTable tabela = Util.tabela("ID", "Raça", "Tipo", "Status");
    private final JButton btnStatus = new JButton("Desativar");

    public RacaPanel() {
        setLayout(new BorderLayout());
        add(Util.formulario("ID:", txtId, "Status:", lblStatus,
                "Nome da raça *:", txtNome, "Tipo de animal *:", cmbTipo), BorderLayout.NORTH);

        JButton btnSalvar = new JButton("Salvar");
        JButton btnLimpar = new JButton("Novo / Limpar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnSalvar);
        botoes.add(btnLimpar);
        botoes.add(btnStatus);
        botoes.add(chkInativos);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(botoes, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        btnSalvar.addActionListener(e -> salvar());
        btnLimpar.addActionListener(e -> limpar());
        btnStatus.addActionListener(e -> alternarStatus());
        chkInativos.addActionListener(e -> recarregar());
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selecionar();
            }
        });
        btnStatus.setEnabled(false);
        recarregar();
    }

    public void recarregar() {
        try {
            racas = dao.listar(chkInativos.isSelected());
            Util.modelo(tabela).setRowCount(0);
            for (Raca r : racas) {
                Util.modelo(tabela).addRow(new Object[]{r.getId(), r.getNome(), r.getTipoAnimal(), Util.sim(r.isStatus())});
            }
        } catch (SQLException e) {
            Util.erro(this, e);
        }
    }

    private void salvar() {
        try {
            Raca r = new Raca();
            boolean novo = txtId.getText().isBlank();
            if (!novo) {
                r.setId(Integer.parseInt(txtId.getText()));
            }
            r.setNome(txtNome.getText());
            r.setTipoAnimal((String) cmbTipo.getSelectedItem());
            if (novo) {
                dao.inserir(r);
                Util.sucesso(this, "Raça cadastrada com sucesso!");
            } else {
                dao.alterar(r);
                Util.sucesso(this, "Raça alterada com sucesso!");
            }
            limpar();
            recarregar();
        } catch (IllegalArgumentException | SQLException e) {
            Util.erro(this, e);
        }
    }

    private void alternarStatus() {
        if (txtId.getText().isBlank()) {
            return;
        }
        int id = Integer.parseInt(txtId.getText());
        boolean ativo = btnStatus.getText().equals("Reativar");
        if (!Util.confirmar(this, "Deseja realmente " + (ativo ? "reativar" : "desativar") + " esta raça?")) {
            return;
        }
        try {
            dao.alterarStatus(id, ativo);
            Util.sucesso(this, "Raça " + (ativo ? "reativada" : "desativada") + " com sucesso!");
            limpar();
            recarregar();
        } catch (SQLException e) {
            Util.erro(this, e);
        }
    }

    private void selecionar() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }
        int id = (Integer) tabela.getValueAt(linha, 0);
        for (Raca r : racas) {
            if (r.getId() == id) {
                txtId.setText(String.valueOf(r.getId()));
                txtNome.setText(r.getNome());
                cmbTipo.setSelectedItem(r.getTipoAnimal());
                lblStatus.setText(Util.sim(r.isStatus()));
                btnStatus.setText(r.isStatus() ? "Desativar" : "Reativar");
                btnStatus.setEnabled(true);
                break;
            }
        }
    }

    private void limpar() {
        txtId.setText("");
        txtNome.setText("");
        cmbTipo.setSelectedIndex(0);
        lblStatus.setText("Novo cadastro");
        btnStatus.setText("Desativar");
        btnStatus.setEnabled(false);
        tabela.clearSelection();
    }
}
