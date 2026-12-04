package dao;

import factory.ConnectionFactory;
import modelo.ValidadorCPF;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/** Consulta o banco e grava os relatórios em arquivos .txt (somente registros ativos). */
public class RelatorioDAO {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String LINHA = "=".repeat(70);

    public Path gerarTodosClientesEAnimais(Path arquivo) throws SQLException, IOException {
        String sql = "SELECT c.id_cliente, c.nome AS c_nome, c.cpf, a.nome AS a_nome, r.nome_raca, a.data_nascimento "
                + "FROM cliente c LEFT JOIN animal a ON a.id_cliente = c.id_cliente AND a.status = TRUE "
                + "LEFT JOIN raca r ON r.id_raca = a.id_raca "
                + "WHERE c.status = TRUE ORDER BY c.nome, a.nome";
        StringBuilder sb = cabecalho("RELATÓRIO - TODOS OS CLIENTES E SEUS ANIMAIS");
        int ultimoCliente = -1;
        int totalClientes = 0;
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id_cliente");
                if (id != ultimoCliente) {
                    ultimoCliente = id;
                    totalClientes++;
                    sb.append("\nCliente: ").append(rs.getString("c_nome"))
                      .append("  |  CPF: ").append(ValidadorCPF.formatar(rs.getString("cpf"))).append('\n');
                }
                String animal = rs.getString("a_nome");
                if (animal == null) {
                    sb.append("    (nenhum animal cadastrado)\n");
                } else {
                    sb.append("    - Animal: ").append(animal)
                      .append("  |  Raça: ").append(rs.getString("nome_raca"))
                      .append("  |  Nascimento: ").append(data(rs.getDate("data_nascimento"))).append('\n');
                }
            }
        }
        sb.append('\n').append("Total de clientes: ").append(totalClientes).append('\n');
        return gravar(arquivo, sb);
    }

    public Path gerarAnimaisAniversariantes(int mes, Path arquivo) throws SQLException, IOException {
        String sql = "SELECT a.nome AS a_nome, c.nome AS c_nome, c.telefone, a.data_nascimento "
                + "FROM animal a JOIN cliente c ON c.id_cliente = a.id_cliente "
                + "WHERE a.status = TRUE AND c.status = TRUE AND MONTH(a.data_nascimento) = ? "
                + "ORDER BY DAY(a.data_nascimento), a.nome";
        StringBuilder sb = cabecalho("RELATÓRIO - ANIMAIS ANIVERSARIANTES DE " + nomeMes(mes).toUpperCase());
        int total = 0;
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, mes);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    total++;
                    sb.append("\nAnimal: ").append(rs.getString("a_nome")).append('\n')
                      .append("  Cliente : ").append(rs.getString("c_nome")).append('\n')
                      .append("  Telefone: ").append(vazio(rs.getString("telefone"))).append('\n')
                      .append("  Nascimento: ").append(data(rs.getDate("data_nascimento"))).append('\n');
                }
            }
        }
        sb.append('\n').append("Total de aniversariantes: ").append(total).append('\n');
        return gravar(arquivo, sb);
    }

    public Path gerarClientesAniversariantes(int mes, Path arquivo) throws SQLException, IOException {
        String sql = "SELECT nome, cpf, data_nascimento, telefone FROM cliente "
                + "WHERE status = TRUE AND MONTH(data_nascimento) = ? ORDER BY DAY(data_nascimento), nome";
        StringBuilder sb = cabecalho("RELATÓRIO - CLIENTES ANIVERSARIANTES DE " + nomeMes(mes).toUpperCase());
        int total = 0;
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, mes);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    total++;
                    sb.append("\nNome      : ").append(rs.getString("nome")).append('\n')
                      .append("  CPF       : ").append(ValidadorCPF.formatar(rs.getString("cpf"))).append('\n')
                      .append("  Nascimento: ").append(data(rs.getDate("data_nascimento"))).append('\n')
                      .append("  Telefone  : ").append(vazio(rs.getString("telefone"))).append('\n');
                }
            }
        }
        sb.append('\n').append("Total de aniversariantes: ").append(total).append('\n');
        return gravar(arquivo, sb);
    }

    public static String nomeMes(int mes) {
        return java.time.Month.of(mes).getDisplayName(TextStyle.FULL, Locale.forLanguageTag("pt-BR"));
    }

    private StringBuilder cabecalho(String titulo) {
        return new StringBuilder(LINHA).append('\n').append(titulo).append('\n')
                .append("Gerado em: ").append(LocalDateTime.now().format(DATA_HORA)).append('\n')
                .append(LINHA).append('\n');
    }

    private Path gravar(Path arquivo, StringBuilder conteudo) throws IOException {
        if (arquivo.getParent() != null) {
            Files.createDirectories(arquivo.getParent());
        }
        Files.writeString(arquivo, conteudo.toString(), StandardCharsets.UTF_8);
        return arquivo;
    }

    private String data(Date d) {
        return d == null ? "-" : d.toLocalDate().format(DATA);
    }

    private String vazio(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }
}
