package gui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        super("Sistema de Cadastro de Clientes e Animais");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 620);
        setLocationRelativeTo(null);

        ClientePanel clientes = new ClientePanel();
        RacaPanel racas = new RacaPanel();
        AnimalPanel animais = new AnimalPanel();
        ConsultaPanel consulta = new ConsultaPanel();
        RelatorioPanel relatorios = new RelatorioPanel();

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Clientes", clientes);
        abas.addTab("Raças", racas);
        abas.addTab("Animais", animais);
        abas.addTab("Consultar Animais por Cliente", consulta);
        abas.addTab("Relatórios", relatorios);
        // mantém combos e tabelas atualizados ao trocar de aba
        abas.addChangeListener(e -> {
            Component c = abas.getSelectedComponent();
            if (c == clientes) clientes.recarregar();
            else if (c == racas) racas.recarregar();
            else if (c == animais) animais.recarregar();
            else if (c == consulta) consulta.consultar();
        });
        add(abas, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // usa o visual padrão
        }
        SwingUtilities.invokeLater(() -> {
            if (!LoginBanco.conectar()) {
                System.exit(0);
            }
            new MainFrame().setVisible(true);
        });
    }
}
