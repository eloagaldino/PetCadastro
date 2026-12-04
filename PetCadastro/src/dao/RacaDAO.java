package dao;

import factory.ConnectionFactory;
import modelo.Raca;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RacaDAO {

    public void inserir(Raca r) throws SQLException {
        r.validar();
        if (existeRaca(r.getNome(), r.getTipoAnimal(), 0)) {
            throw new IllegalArgumentException("Já existe a raça \"" + r.getNome() + "\" para o tipo " + r.getTipoAnimal() + ".");
        }
        String sql = "INSERT INTO raca (nome_raca, tipo_animal, status) VALUES (?,?,TRUE)";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getNome());
            ps.setString(2, r.getTipoAnimal());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    r.setId(rs.getInt(1));
                }
            }
        }
    }

    public void alterar(Raca r) throws SQLException {
        r.validar();
        if (existeRaca(r.getNome(), r.getTipoAnimal(), r.getId())) {
            throw new IllegalArgumentException("Já existe a raça \"" + r.getNome() + "\" para o tipo " + r.getTipoAnimal() + ".");
        }
        String sql = "UPDATE raca SET nome_raca=?, tipo_animal=?, data_ultima_alteracao=NOW() WHERE id_raca=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getNome());
            ps.setString(2, r.getTipoAnimal());
            ps.setInt(3, r.getId());
            ps.executeUpdate();
        }
    }

    public void alterarStatus(int id, boolean ativo) throws SQLException {
        String sql = "UPDATE raca SET status=?, data_ultima_alteracao=NOW() WHERE id_raca=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, ativo);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public List<Raca> listar(boolean incluirInativos) throws SQLException {
        String sql = "SELECT * FROM raca " + (incluirInativos ? "" : "WHERE status = TRUE ")
                + "ORDER BY tipo_animal, nome_raca";
        List<Raca> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public boolean existeRaca(String nome, String tipo, int ignorarId) throws SQLException {
        String sql = "SELECT 1 FROM raca WHERE LOWER(nome_raca) = LOWER(?) AND tipo_animal = ? AND id_raca <> ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nome);
            ps.setString(2, tipo);
            ps.setInt(3, ignorarId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    static Raca mapear(ResultSet rs) throws SQLException {
        Raca r = new Raca();
        r.setId(rs.getInt("id_raca"));
        r.setNome(rs.getString("nome_raca"));
        r.setTipoAnimal(rs.getString("tipo_animal"));
        r.setStatus(rs.getBoolean("status"));
        Timestamp t = rs.getTimestamp("data_ultima_alteracao");
        r.setDataUltimaAlteracao(t == null ? null : t.toLocalDateTime());
        return r;
    }
}
