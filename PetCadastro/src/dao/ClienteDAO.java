package dao;

import factory.ConnectionFactory;
import modelo.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public void inserir(Cliente c) throws SQLException {
        c.validar();
        if (existeCpf(c.getCpf(), 0)) {
            throw new IllegalArgumentException("Já existe um cliente cadastrado com este CPF.");
        }
        String sql = "INSERT INTO cliente (nome, cpf, data_nascimento, telefone, endereco, bairro, cidade, estado, cep, status) "
                + "VALUES (?,?,?,?,?,?,?,?,?,TRUE)";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, c);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    c.setId(rs.getInt(1));
                }
            }
        }
    }

    /** O ID nunca é alterado: ele é usado apenas na cláusula WHERE. */
    public void alterar(Cliente c) throws SQLException {
        c.validar();
        if (existeCpf(c.getCpf(), c.getId())) {
            throw new IllegalArgumentException("Já existe outro cliente cadastrado com este CPF.");
        }
        String sql = "UPDATE cliente SET nome=?, cpf=?, data_nascimento=?, telefone=?, endereco=?, bairro=?, cidade=?, "
                + "estado=?, cep=?, data_ultima_alteracao=NOW() WHERE id_cliente=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, c);
            ps.setInt(10, c.getId());
            ps.executeUpdate();
        }
    }

    /** Exclusão lógica: apenas muda o status (nunca executa DELETE). */
    public void alterarStatus(int id, boolean ativo) throws SQLException {
        String sql = "UPDATE cliente SET status=?, data_ultima_alteracao=NOW() WHERE id_cliente=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, ativo);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public List<Cliente> listar(boolean incluirInativos) throws SQLException {
        String sql = "SELECT * FROM cliente " + (incluirInativos ? "" : "WHERE status = TRUE ") + "ORDER BY nome";
        List<Cliente> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public boolean existeCpf(String cpf, int ignorarId) throws SQLException {
        String sql = "SELECT 1 FROM cliente WHERE cpf = ? AND id_cliente <> ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cpf);
            ps.setInt(2, ignorarId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void preencher(PreparedStatement ps, Cliente c) throws SQLException {
        ps.setString(1, c.getNome());
        ps.setString(2, c.getCpf());
        ps.setDate(3, c.getDataNascimento() == null ? null : Date.valueOf(c.getDataNascimento()));
        ps.setString(4, c.getTelefone());
        ps.setString(5, c.getEndereco());
        ps.setString(6, c.getBairro());
        ps.setString(7, c.getCidade());
        ps.setString(8, c.getEstado());
        ps.setString(9, c.getCep());
    }

    static Cliente mapear(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setId(rs.getInt("id_cliente"));
        c.setNome(rs.getString("nome"));
        c.setCpf(rs.getString("cpf"));
        Date d = rs.getDate("data_nascimento");
        c.setDataNascimento(d == null ? null : d.toLocalDate());
        c.setTelefone(rs.getString("telefone"));
        c.setEndereco(rs.getString("endereco"));
        c.setBairro(rs.getString("bairro"));
        c.setCidade(rs.getString("cidade"));
        c.setEstado(rs.getString("estado"));
        c.setCep(rs.getString("cep"));
        c.setStatus(rs.getBoolean("status"));
        Timestamp t = rs.getTimestamp("data_ultima_alteracao");
        c.setDataUltimaAlteracao(t == null ? null : t.toLocalDateTime());
        return c;
    }
}
