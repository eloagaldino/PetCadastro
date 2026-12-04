package gui;

import dao.AnimalDAO;
import modelo.Animal;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/** Consulta de animais por cliente (filtros: nome do cliente e CPF). */
public class ConsultaPanel extends JPanel {

    private final AnimalDAO dao = new AnimalDAO();
    private final JTextField txtNome = new JTextField(20);
    private final JTextField txtCpf = new JTextField(14);
    private final JCheckBox chkInativos = new JCheckBox("Incluir inativos");
    private final JTable tabela = Util.tabela("Cliente", "Animal", "Raça", "Idade", "Sexo", "Status");
    private final JLabel lblTotal = new JLabel(" ");

    public ConsultaPanel() {
        setLayout(new BorderLayout());
        JButton btnBuscar = new JButton("Consultar");
        JButton btnLimpar = new JButton("Limpar");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filtros.add(new JLabel("Nome do cliente:"));
        filtros.add(txtNome);
        filtros.add(new JLabel("CPF:"));
        filtros.add(txtCpf);
        filtros.add(chkInativos);
        filtros.add(btnBuscar);
        filtros.add(btnLimpar);

        add(filtros, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(lblTotal, BorderLayout.SOUTH);
        lblTotal.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        btnBuscar.addActionListener(e -> consultar());
        txtNome.addActionListener(e -> consultar());
        txtCpf.addActionListener(e -> consultar());
        btnLimpar.addActionListener(e -> {
            txtNome.setText("");
            txtCpf.setText("");
            consultar();
        });
    }

    public void consultar() {
        try {
            List<Animal> lista = dao.consultarPorCliente(txtNome.getText(), txtCpf.getText(), chkInativos.isSelected());
            Util.modelo(tabela).setRowCount(0);
            for (Animal a : lista) {
                Util.modelo(tabela).addRow(new Object[]{a.getCliente().getNome(), a.getNome(), a.getRaca().getNome(),
                        a.getIdade(), a.getSexo(), Util.sim(a.isStatus())});
            }
            lblTotal.setText(lista.size() + " animal(is) encontrado(s).");
        } catch (SQLException e) {
            Util.erro(this, e);
        }
    }
}
