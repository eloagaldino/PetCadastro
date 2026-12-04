package dao;

import factory.ConnectionFactory;
import modelo.Animal;
import modelo.Cliente;
import modelo.Raca;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnimalDAO {

    private static final String SELECT =
            "SELECT a.*, c.nome AS c_nome, c.cpf AS c_cpf, c.telefone AS c_telefone, c.status AS c_status, "
          + "r.nome_raca AS r_nome, r.tipo_animal AS r_tipo, r.status AS r_status "
          + "FROM animal a JOIN cliente c ON c.id_cliente = a.id_cliente "
          + "JOIN raca r ON r.id_raca = a.id_raca ";

    public void inserir(Animal a) throws SQLException {
        a.validar();
        String sql = "INSERT INTO animal (nome, data_nascimento, sexo, cor, observacoes, id_cliente, id_raca, status) "
                + "VALUES (?,?,?,?,?,?,?,TRUE)";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, a);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setId(rs.getInt(1));
                }
            }
        }
    }

    public void alterar(Animal a) throws SQLException {
        a.validar();
        String sql = "UPDATE animal SET nome=?, data_nascimento=?, sexo=?, cor=?, observacoes=?, id_cliente=?, id_raca=?, "
                + "data_ultima_alteracao=NOW() WHERE id_animal=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, a);
            ps.setInt(8, a.getId());
            ps.executeUpdate();
        }
    }

    public void alterarStatus(int id, boolean ativo) throws SQLException {
        String sql = "UPDATE animal SET status=?, data_ultima_alteracao=NOW() WHERE id_animal=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, ativo);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public List<Animal> listar(boolean incluirInativos) throws SQLException {
        return consultarPorCliente(null, null, incluirInativos);
    }

    /** Consulta animais filtrando pelo nome do cliente (parcial) e/ou CPF. Filtros vazios são ignorados. */
    public List<Animal> consultarPorCliente(String nomeCliente, String cpf, boolean incluirInativos) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        List<String> params = new ArrayList<>();
        if (!incluirInativos) {
            sql.append("AND a.status = TRUE AND c.status = TRUE ");
        }
        if (nomeCliente != null && !nomeCliente.isBlank()) {
            sql.append("AND c.nome LIKE ? ");
            params.add("%" + nomeCliente.trim() + "%");
        }
        if (cpf != null && !cpf.replaceAll("\\D", "").isEmpty()) {
            sql.append("AND c.cpf = ? ");
            params.add(cpf.replaceAll("\\D", ""));
        }
        sql.append("ORDER BY c.nome, a.nome");

        List<Animal> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private void preencher(PreparedStatement ps, Animal a) throws SQLException {
        ps.setString(1, a.getNome());
        ps.setDate(2, a.getDataNascimento() == null ? null : Date.valueOf(a.getDataNascimento()));
        ps.setString(3, String.valueOf(a.getSexo()));
        ps.setString(4, a.getCor());
        ps.setString(5, a.getObservacoes());
        ps.setInt(6, a.getCliente().getId());
        ps.setInt(7, a.getRaca().getId());
    }

    private Animal mapear(ResultSet rs) throws SQLException {
        Animal a = new Animal();
        a.setId(rs.getInt("id_animal"));
        a.setNome(rs.getString("nome"));
        Date d = rs.getDate("data_nascimento");
        a.setDataNascimento(d == null ? null : d.toLocalDate());
        String sexo = rs.getString("sexo");
        a.setSexo(sexo == null || sexo.isEmpty() ? 'M' : sexo.charAt(0));
        a.setCor(rs.getString("cor"));
        a.setObservacoes(rs.getString("observacoes"));
        a.setStatus(rs.getBoolean("status"));
        Timestamp t = rs.getTimestamp("data_ultima_alteracao");
        a.setDataUltimaAlteracao(t == null ? null : t.toLocalDateTime());

        Cliente c = new Cliente();
        c.setId(rs.getInt("id_cliente"));
        c.setNome(rs.getString("c_nome"));
        c.setCpf(rs.getString("c_cpf"));
        c.setTelefone(rs.getString("c_telefone"));
        c.setStatus(rs.getBoolean("c_status"));
        a.setCliente(c);

        Raca r = new Raca();
        r.setId(rs.getInt("id_raca"));
        r.setNome(rs.getString("r_nome"));
        r.setTipoAnimal(rs.getString("r_tipo"));
        r.setStatus(rs.getBoolean("r_status"));
        a.setRaca(r);
        return a;
    }
}
