package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Métodos auxiliares compartilhados pelas telas. */
final class Util {

    static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Util() {
    }

    static LocalDate parseData(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim(), DATA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida. Use o formato dd/mm/aaaa.");
        }
    }

    static String formatar(LocalDate d) {
        return d == null ? "" : d.format(DATA);
    }

    static String texto(JTextField f) {
        String t = f.getText().trim();
        return t.isEmpty() ? null : t;
    }

    static void sucesso(Component pai, String msg) {
        JOptionPane.showMessageDialog(pai, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    static void erro(Component pai, Exception e) {
        String msg;
        String titulo = "Atenção";
        int tipo = JOptionPane.WARNING_MESSAGE;
        if (e instanceof SQLException) {
            msg = "Erro de banco de dados: " + e.getMessage();
            titulo = "Erro";
            tipo = JOptionPane.ERROR_MESSAGE;
        } else {
            msg = e.getMessage();
        }
        JOptionPane.showMessageDialog(pai, msg, titulo, tipo);
    }

    static boolean confirmar(Component pai, String msg) {
        return JOptionPane.showConfirmDialog(pai, msg, "Confirmação", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Monta um formulário com pares rótulo/campo em duas colunas de campos. */
    static JPanel formulario(Object... rotuloCampo) {
        JPanel p = new JPanel(new GridLayout(0, 4, 10, 8));
        for (int i = 0; i < rotuloCampo.length; i += 2) {
            p.add(new JLabel((String) rotuloCampo[i]));
            p.add((Component) rotuloCampo[i + 1]);
        }
        if (rotuloCampo.length / 2 % 2 == 1) {
            p.add(new JLabel());
            p.add(new JLabel());
        }
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        return p;
    }

    static JTable tabela(String... colunas) {
        DefaultTableModel m = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable t = new JTable(m);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(22);
        t.setAutoCreateRowSorter(true);
        return t;
    }

    static DefaultTableModel modelo(JTable t) {
        return (DefaultTableModel) t.getModel();
    }

    static JTextField campoId() {
        JTextField f = new JTextField();
        f.setEditable(false); // o ID não pode ser alterado
        f.setBackground(new Color(238, 238, 238));
        return f;
    }

    static String sim(boolean ativo) {
        return ativo ? "Ativo" : "Inativo";
    }
}
