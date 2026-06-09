package com.biblioteca.service;

import com.biblioteca.config.DatabaseConnection;
import com.biblioteca.dao.EmprestimoDAO;
import com.biblioteca.dao.LivroDAO;
import com.biblioteca.dao.UsuarioDAO;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Livro;
import com.biblioteca.model.Usuario;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;


public class EmprestimoService {

    private static final int    PRAZO_DIAS    = 7;
    private static final double MULTA_POR_DIA = 2.00;
    private static final int    MAX_EMPRESTIMOS_ATIVO = 3;

    private final EmprestimoDAO emprestimoDAO = new EmprestimoDAO();
    private final LivroDAO      livroDAO      = new LivroDAO();
    private final UsuarioDAO    usuarioDAO    = new UsuarioDAO();

    public Emprestimo realizarEmprestimo(int livroId, int usuarioId) throws Exception {
        Connection conn = DatabaseConnection.getConnection();
        conn.setAutoCommit(false);

        try {
            Livro livro = livroDAO.buscarPorId(livroId)
                    .orElseThrow(() -> new IllegalArgumentException("Livro não encontrado (ID " + livroId + ")."));

            if (!livro.isDisponivel()) {
                throw new IllegalStateException("RN01 – O livro '" + livro.getTitulo() + "' não está disponível para empréstimo.");
            }

            Usuario usuario = usuarioDAO.buscarPorId(usuarioId)
                    .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado (ID " + usuarioId + ")."));

            int emprestimosAtivos = usuarioDAO.contarEmprestimosAtivos(usuarioId);
            if (emprestimosAtivos >= MAX_EMPRESTIMOS_ATIVO) {
                throw new IllegalStateException(
                        "RN02 – Usuário '" + usuario.getNome() + "' já possui " +
                        MAX_EMPRESTIMOS_ATIVO + " empréstimos ativos. Devolva um livro antes de pegar outro.");
            }

            LocalDate hoje  = LocalDate.now();
            Emprestimo emp = new Emprestimo();
            emp.setLivroId(livroId);
            emp.setUsuarioId(usuarioId);
            emp.setDataEmprestimo(hoje);
            emp.setDataPrevistaDevolucao(hoje.plusDays(PRAZO_DIAS));
            emp.setStatus(Emprestimo.Status.ATIVO);

            int novoId = emprestimoDAO.inserir(emp);
            emp.setId(novoId);


            livroDAO.atualizarDisponibilidade(livroId, false);

            conn.commit();


            emp.setLivroTitulo(livro.getTitulo());
            emp.setUsuarioNome(usuario.getNome());

            return emp;

        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }


    public Emprestimo devolverLivro(int emprestimoId) throws Exception {
        Connection conn = DatabaseConnection.getConnection();
        conn.setAutoCommit(false);

        try {

            Emprestimo emp = emprestimoDAO.buscarPorId(emprestimoId)
                    .orElseThrow(() -> new IllegalArgumentException("Empréstimo não encontrado (ID " + emprestimoId + ")."));


            if (emp.getStatus() == Emprestimo.Status.DEVOLVIDO) {
                throw new IllegalStateException("RN05 – Este empréstimo já foi devolvido em " + emp.getDataDevolucao() + ".");
            }


            LocalDate hoje   = LocalDate.now();
            long diasAtraso  = calcularDiasAtraso(emp.getDataPrevistaDevolucao(), hoje);
            BigDecimal multa = calcularMulta(diasAtraso);


            emprestimoDAO.registrarDevolucao(emprestimoId, hoje, multa);


            livroDAO.atualizarDisponibilidade(emp.getLivroId(), true);

            conn.commit();


            emp.setDataDevolucao(hoje);
            emp.setMulta(multa);
            emp.setStatus(Emprestimo.Status.DEVOLVIDO);

            return emp;

        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }


    public void excluirLivro(int livroId) throws Exception {

        if (livroDAO.possuiEmprestimoAtivo(livroId)) {
            throw new IllegalStateException("RN06 – Não é possível excluir: o livro possui empréstimo ativo.");
        }
        boolean ok = livroDAO.excluir(livroId);
        if (!ok) throw new IllegalArgumentException("Livro não encontrado (ID " + livroId + ").");
    }


    private long calcularDiasAtraso(LocalDate prevista, LocalDate devolucao) {
        long dias = ChronoUnit.DAYS.between(prevista, devolucao);
        return Math.max(0, dias);
    }

    private BigDecimal calcularMulta(long diasAtraso) {
        if (diasAtraso <= 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(diasAtraso * MULTA_POR_DIA);
    }
}
