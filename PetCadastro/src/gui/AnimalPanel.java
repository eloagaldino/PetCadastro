package gui;

import dao.AnimalDAO;
import dao.ClienteDAO;
import dao.RacaDAO;
import modelo.Animal;
import modelo.Cliente;
import modelo.Raca;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AnimalPanel extends JPanel {

    private final AnimalDAO dao = new AnimalDAO();
    private List<Animal> animais = new ArrayList<>();

    private final JTextField txtId = Util.campoId();
    private final JTextField txtNome = new JTextField();
    private final JTextField txtNascimento = new JTextField();
    private final JComboBox<String> cmbSexo = new JComboBox<>(new String[]{"M", "F"});
    private final JTextField txtCor = new JTextField();
    private final JTextField txtObs = new JTextField();
    private final JComboBox<Cliente> cmbCliente = new JComboBox<>();
    private final JComboBox<Raca> cmbRaca = new JComboBox<>();
    private final JLabel lblStatus = new JLabel("Novo cadastro");
    private final JCheckBox chkInativos = new JCheckBox("Mostrar inativos");
    private final JTable tabela = Util.tabela("ID", "Animal", "Cliente", "Raça", "Tipo", "Idade", "Sexo", "Status");
    private final JButton btnStatus = new JButton("Desativar");

    public AnimalPanel() {
        setLayout(new BorderLayout());
        add(Util.formulario(
                "ID:", txtId, "Status:", lblStatus,
                "Nome *:", txtNome, "Nascimento (dd/mm/aaaa):", txtNascimento,
                "Sexo *:", cmbSexo, "Cor:", txtCor,
                "Cliente (tutor) *:", cmbCliente, "Raça *:", cmbRaca,
                "Observações:", txtObs), BorderLayout.NORTH);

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

    /** Recarrega as combos (clientes e raças ativos) e a tabela. */
    public void recarregar() {
        try {
            Cliente cSel = (Cliente) cmbCliente.getSelectedItem();
            Raca rSel = (Raca) cmbRaca.getSelectedItem();
            cmbCliente.removeAllItems();
            for (Cliente c : new ClienteDAO().listar(false)) {
                cmbCliente.addItem(c);
            }
            cmbRaca.removeAllItems();
            for (Raca r : new RacaDAO().listar(false)) {
                cmbRaca.addItem(r);
            }
            selecionarCombo(cmbCliente, cSel == null ? 0 : cSel.getId());
            selecionarCombo(cmbRaca, rSel == null ? 0 : rSel.getId());

            animais = dao.listar(chkInativos.isSelected());
            Util.modelo(tabela).setRowCount(0);
            for (Animal a : animais) {
                Util.modelo(tabela).addRow(new Object[]{a.getId(), a.getNome(), a.getCliente().getNome(),
                        a.getRaca().getNome(), a.getRaca().getTipoAnimal(), a.getIdade(), a.getSexo(),
                        Util.sim(a.isStatus())});
            }
        } catch (SQLException e) {
            Util.erro(this, e);
        }
    }

    private void salvar() {
        try {
            Animal a = new Animal();
            boolean novo = txtId.getText().isBlank();
            if (!novo) {
                a.setId(Integer.parseInt(txtId.getText()));
            }
            a.setNome(txtNome.getText());
            a.setDataNascimento(Util.parseData(txtNascimento.getText()));
            a.setSexo(((String) cmbSexo.getSelectedItem()).charAt(0));
            a.setCor(Util.texto(txtCor));
            a.setObservacoes(Util.texto(txtObs));
            a.setCliente((Cliente) cmbCliente.getSelectedItem());
            a.setRaca((Raca) cmbRaca.getSelectedItem());
            if (novo) {
                dao.inserir(a);
                Util.sucesso(this, "Animal cadastrado com sucesso!");
            } else {
                dao.alterar(a);
                Util.sucesso(this, "Animal alterado com sucesso!");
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
        if (!Util.confirmar(this, "Deseja realmente " + (ativo ? "reativar" : "desativar") + " este animal?")) {
            return;
        }
        try {
            dao.alterarStatus(id, ativo);
            Util.sucesso(this, "Animal " + (ativo ? "reativado" : "desativado") + " com sucesso!");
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
        for (Animal a : animais) {
            if (a.getId() == id) {
                txtId.setText(String.valueOf(a.getId()));
                txtNome.setText(a.getNome());
                txtNascimento.setText(Util.formatar(a.getDataNascimento()));
                cmbSexo.setSelectedItem(String.valueOf(a.getSexo()));
                txtCor.setText(a.getCor());
                txtObs.setText(a.getObservacoes());
                selecionarCombo(cmbCliente, a.getCliente().getId());
                selecionarCombo(cmbRaca, a.getRaca().getId());
                lblStatus.setText(Util.sim(a.isStatus()));
                btnStatus.setText(a.isStatus() ? "Desativar" : "Reativar");
                btnStatus.setEnabled(true);
                break;
            }
        }
    }

    private <T> void selecionarCombo(JComboBox<T> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            T item = combo.getItemAt(i);
            int itemId = item instanceof Cliente ? ((Cliente) item).getId() : ((Raca) item).getId();
            if (itemId == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void limpar() {
        for (JTextField f : new JTextField[]{txtId, txtNome, txtNascimento, txtCor, txtObs}) {
            f.setText("");
        }
        cmbSexo.setSelectedIndex(0);
        lblStatus.setText("Novo cadastro");
        btnStatus.setText("Desativar");
        btnStatus.setEnabled(false);
        tabela.clearSelection();
    }
}
