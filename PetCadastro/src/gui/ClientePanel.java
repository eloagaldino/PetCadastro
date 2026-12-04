package gui;

import dao.ClienteDAO;
import modelo.Cliente;
import modelo.ValidadorCPF;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientePanel extends JPanel {

    private final ClienteDAO dao = new ClienteDAO();
    private List<Cliente> clientes = new ArrayList<>();

    private final JTextField txtId = Util.campoId();
    private final JTextField txtNome = new JTextField();
    private final JTextField txtCpf = new JTextField();
    private final JTextField txtNascimento = new JTextField();
    private final JTextField txtTelefone = new JTextField();
    private final JTextField txtEndereco = new JTextField();
    private final JTextField txtBairro = new JTextField();
    private final JTextField txtCidade = new JTextField();
    private final JTextField txtEstado = new JTextField();
    private final JTextField txtCep = new JTextField();
    private final JLabel lblStatus = new JLabel("Novo cadastro");
    private final JCheckBox chkInativos = new JCheckBox("Mostrar inativos");
    private final JTable tabela = Util.tabela("ID", "Nome", "CPF", "Nascimento", "Telefone", "Cidade", "UF", "Status");
    private final JButton btnStatus = new JButton("Desativar");

    public ClientePanel() {
        setLayout(new BorderLayout());
        add(Util.formulario(
                "ID:", txtId, "Status:", lblStatus,
                "Nome *:", txtNome, "CPF *:", txtCpf,
                "Nascimento (dd/mm/aaaa):", txtNascimento, "Telefone:", txtTelefone,
                "Endereço:", txtEndereco, "Bairro:", txtBairro,
                "Cidade:", txtCidade, "Estado (UF):", txtEstado,
                "CEP:", txtCep), BorderLayout.NORTH);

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
            clientes = dao.listar(chkInativos.isSelected());
            Util.modelo(tabela).setRowCount(0);
            for (Cliente c : clientes) {
                Util.modelo(tabela).addRow(new Object[]{c.getId(), c.getNome(), ValidadorCPF.formatar(c.getCpf()),
                        Util.formatar(c.getDataNascimento()), c.getTelefone(), c.getCidade(), c.getEstado(),
                        Util.sim(c.isStatus())});
            }
        } catch (SQLException e) {
            Util.erro(this, e);
        }
    }

    private void salvar() {
        try {
            Cliente c = new Cliente();
            boolean novo = txtId.getText().isBlank();
            if (!novo) {
                c.setId(Integer.parseInt(txtId.getText()));
            }
            c.setNome(txtNome.getText());
            c.setCpf(txtCpf.getText());
            c.setDataNascimento(Util.parseData(txtNascimento.getText()));
            c.setTelefone(Util.texto(txtTelefone));
            c.setEndereco(Util.texto(txtEndereco));
            c.setBairro(Util.texto(txtBairro));
            c.setCidade(Util.texto(txtCidade));
            c.setEstado(txtEstado.getText());
            c.setCep(txtCep.getText());
            if (novo) {
                dao.inserir(c);
                Util.sucesso(this, "Cliente cadastrado com sucesso!");
            } else {
                dao.alterar(c);
                Util.sucesso(this, "Cliente alterado com sucesso!");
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
        String acao = ativo ? "reativar" : "desativar";
        if (!Util.confirmar(this, "Deseja realmente " + acao + " este cliente?")) {
            return;
        }
        try {
            dao.alterarStatus(id, ativo);
            Util.sucesso(this, "Cliente " + (ativo ? "reativado" : "desativado") + " com sucesso!");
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
        for (Cliente c : clientes) {
            if (c.getId() == id) {
                txtId.setText(String.valueOf(c.getId()));
                txtNome.setText(c.getNome());
                txtCpf.setText(ValidadorCPF.formatar(c.getCpf()));
                txtNascimento.setText(Util.formatar(c.getDataNascimento()));
                txtTelefone.setText(c.getTelefone());
                txtEndereco.setText(c.getEndereco());
                txtBairro.setText(c.getBairro());
                txtCidade.setText(c.getCidade());
                txtEstado.setText(c.getEstado());
                txtCep.setText(c.getCep());
                lblStatus.setText(Util.sim(c.isStatus()));
                btnStatus.setText(c.isStatus() ? "Desativar" : "Reativar");
                btnStatus.setEnabled(true);
                break;
            }
        }
    }

    private void limpar() {
        for (JTextField f : new JTextField[]{txtId, txtNome, txtCpf, txtNascimento, txtTelefone, txtEndereco,
                txtBairro, txtCidade, txtEstado, txtCep}) {
            f.setText("");
        }
        lblStatus.setText("Novo cadastro");
        btnStatus.setText("Desativar");
        btnStatus.setEnabled(false);
        tabela.clearSelection();
    }
}
