package gui;

import factory.BancoSetup;
import factory.ConnectionFactory;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/** Conecta ao MySQL ao abrir o sistema; se falhar, pergunta usuário e senha. */
final class LoginBanco {

    private static boolean lembrar = true;
    private static boolean perguntou = false;

    private LoginBanco() {
    }

    /** @return true se conectou e o banco está pronto; false se o usuário cancelou. */
    static boolean conectar() {
        String erro;
        while (true) {
            try {
                BancoSetup.garantir();
                if (perguntou && lembrar) {
                    try {
                        ConnectionFactory.salvar();
                    } catch (java.io.IOException e) {
                        // não foi possível salvar; segue sem lembrar
                    }
                }
                return true;
            } catch (SQLException e) {
                erro = e.getMessage() == null ? e.toString() : e.getMessage();
                if (erro.contains("Driver JDBC")) {
                    JOptionPane.showMessageDialog(null, erro, "Driver não encontrado", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }
            if (!pedir(erro)) {
                return false;
            }
        }
    }

    private static boolean pedir(String erro) {
        JTextField host = new JTextField(ConnectionFactory.getHost());
        JTextField porta = new JTextField(ConnectionFactory.getPorta());
        JTextField usuario = new JTextField(ConnectionFactory.getUsuario());
        JPasswordField senha = new JPasswordField(ConnectionFactory.getSenha());
        JCheckBox chkLembrar = new JCheckBox("Lembrar neste computador", lembrar);

        String resumo = erro.length() > 160 ? erro.substring(0, 160) + "..." : erro;
        resumo = resumo.replace("<", "&lt;").replace(">", "&gt;");
        JLabel aviso = new JLabel("<html><body style='width:330px'><b>Não foi possível conectar ao MySQL.</b><br>"
                + resumo + "<br><br>Confira se o MySQL está ligado e informe os dados de acesso:</body></html>");

        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));
        campos.add(new JLabel("Servidor:"));
        campos.add(host);
        campos.add(new JLabel("Porta:"));
        campos.add(porta);
        campos.add(new JLabel("Usuário:"));
        campos.add(usuario);
        campos.add(new JLabel("Senha:"));
        campos.add(senha);

        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.add(aviso, BorderLayout.NORTH);
        painel.add(campos, BorderLayout.CENTER);
        painel.add(chkLembrar, BorderLayout.SOUTH);

        int r = JOptionPane.showConfirmDialog(null, painel, "Conectar ao MySQL",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) {
            return false;
        }
        ConnectionFactory.configurar(host.getText(), porta.getText(), usuario.getText(), new String(senha.getPassword()));
        lembrar = chkLembrar.isSelected();
        perguntou = true;
        return true;
    }
}
