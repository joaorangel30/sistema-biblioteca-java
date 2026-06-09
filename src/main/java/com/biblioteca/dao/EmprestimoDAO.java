package com.biblioteca.dao;

import com.biblioteca.config.DatabaseConnection;
import com.biblioteca.model.Emprestimo;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmprestimoDAO {

    public int inserir(Emprestimo e) throws SQLException {
        String sql = """
                INSERT INTO emprestimos
                    (livro_id, usuario_id, data_emprestimo, data_prevista_devolucao, status)
                VALUES (?, ?, ?, ?, 'ATIVO')
                """;
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getLivroId());
            ps.setInt(2, e.getUsuarioId());
            ps.setDate(3, Date.valueOf(e.getDataEmprestimo()));
            ps.setDate(4, Date.valueOf(e.getDataPrevistaDevolucao()));
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }

    public boolean registrarDevolucao(int emprestimoId, LocalDate dataDevolucao,
                                      java.math.BigDecimal multa) throws SQLException {
        String sql = """
                UPDATE emprestimos
                   SET data_devolucao = ?, multa = ?, status = 'DEVOLVIDO'
                 WHERE id = ?
                """;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dataDevolucao));
            ps.setBigDecimal(2, multa);
            ps.setInt(3, emprestimoId);
            return ps.executeUpdate() > 0;
        }
    }

    public Optional<Emprestimo> buscarPorId(int id) throws SQLException {
        String sql = """
                SELECT e.*, l.titulo AS livro_titulo, u.nome AS usuario_nome
                  FROM emprestimos e
                  JOIN livros   l ON l.id = e.livro_id
                  JOIN usuarios u ON u.id = e.usuario_id
                 WHERE e.id = ?
                """;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapear(rs));
        }
        return Optional.empty();
    }

    public List<Emprestimo> listarAtivos() throws SQLException {
        return listar("WHERE e.status = 'ATIVO'");
    }

    public List<Emprestimo> listarTodos() throws SQLException {
        return listar("");
    }

    public List<Emprestimo> listarPorUsuario(int usuarioId) throws SQLException {
        return listar("WHERE e.usuario_id = " + usuarioId);
    }

    private List<Emprestimo> listar(String filtro) throws SQLException {
        List<Emprestimo> lista = new ArrayList<>();
        String espaco = filtro.isBlank() ? "" : " ";
        String sql = """
                SELECT e.*, l.titulo AS livro_titulo, u.nome AS usuario_nome
                  FROM emprestimos e
                  JOIN livros   l ON l.id = e.livro_id
                  JOIN usuarios u ON u.id = e.usuario_id
                """ + espaco + filtro + """
                 ORDER BY e.id DESC
                """;

        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Emprestimo mapear(ResultSet rs) throws SQLException {
        Emprestimo e = new Emprestimo();
        e.setId(rs.getInt("id"));
        e.setLivroId(rs.getInt("livro_id"));
        e.setUsuarioId(rs.getInt("usuario_id"));
        e.setLivroTitulo(rs.getString("livro_titulo"));
        e.setUsuarioNome(rs.getString("usuario_nome"));

        e.setDataEmprestimo(rs.getDate("data_emprestimo").toLocalDate());
        e.setDataPrevistaDevolucao(rs.getDate("data_prevista_devolucao").toLocalDate());

        Date dd = rs.getDate("data_devolucao");
        if (dd != null) {
            e.setDataDevolucao(dd.toLocalDate());
        }

        java.math.BigDecimal m = rs.getBigDecimal("multa");
        e.setMulta(m != null ? m : java.math.BigDecimal.ZERO);

        String statusStr = rs.getString("status");
        if (statusStr != null) {
            e.setStatus(Emprestimo.Status.valueOf(statusStr.trim().toUpperCase()));
        }

        return e;
    }
}