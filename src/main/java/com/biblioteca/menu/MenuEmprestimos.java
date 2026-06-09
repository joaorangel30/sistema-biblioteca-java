package com.biblioteca.menu;

import com.biblioteca.dao.EmprestimoDAO;
import com.biblioteca.dao.LivroDAO;
import com.biblioteca.dao.UsuarioDAO;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Livro;
import com.biblioteca.model.Usuario;
import com.biblioteca.service.EmprestimoService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class MenuEmprestimos {

    private final Scanner          sc              = new Scanner(System.in);
    private final EmprestimoService service         = new EmprestimoService();
    private final EmprestimoDAO    emprestimoDAO   = new EmprestimoDAO();
    private final LivroDAO         livroDAO        = new LivroDAO();
    private final UsuarioDAO       usuarioDAO      = new UsuarioDAO();

    public void exibir() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println("""
                    
                    ╔═══════════════════════════════════╗
                    ║        GESTÃO DE EMPRÉSTIMOS      ║
                    ╠═══════════════════════════════════╣
                    ║  1. Realizar empréstimo (UC02)    ║
                    ║  2. Devolver livro     (UC03)     ║
                    ║  3. Listar empréstimos ativos     ║
                    ║  4. Listar todos os empréstimos   ║
                    ║  0. Voltar                        ║
                    ╚═══════════════════════════════════╝
                    Opção:\s""");
            String op = sc.nextLine().trim();
            try {
                switch (op) {
                    case "1" -> realizarEmprestimo();
                    case "2" -> devolverLivro();
                    case "3" -> listarAtivos();
                    case "4" -> listarTodos();
                    case "0" -> voltar = true;
                    default  -> System.out.println("Opção inválida.");
                }
            } catch (Exception e) {
                System.out.println("✗ " + e.getMessage());
            }
        }
    }

    private void realizarEmprestimo() throws Exception {
        System.out.println("\n=== UC02 – REALIZAR EMPRÉSTIMO ===");

        List<Livro> disponiveis = livroDAO.listarDisponiveis();
        if (disponiveis.isEmpty()) {
            System.out.println("✗ Nenhum livro disponível no momento.");
            return;
        }
        System.out.println("Livros disponíveis:");
        disponiveis.forEach(System.out::println);

        System.out.print("\nID do livro : ");
        int livroId = Integer.parseInt(sc.nextLine().trim());

        List<Usuario> usuarios = usuarioDAO.listarTodos();
        System.out.println("\nUsuários cadastrados:");
        usuarios.forEach(System.out::println);

        System.out.print("\nID do usuário : ");
        int usuarioId = Integer.parseInt(sc.nextLine().trim());

        Emprestimo emp = service.realizarEmprestimo(livroId, usuarioId);

        System.out.println("\n✔ Empréstimo realizado com sucesso!");
        System.out.printf("   Livro    : %s%n", emp.getLivroTitulo());
        System.out.printf("   Usuário  : %s%n", emp.getUsuarioNome());
        System.out.printf("   Data     : %s%n", emp.getDataEmprestimo());
        System.out.printf("   Devolver : %s%n", emp.getDataPrevistaDevolucao());
    }

    private void devolverLivro() throws Exception {
        System.out.println("\n=== UC03 – DEVOLVER LIVRO ===");

        List<Emprestimo> ativos = emprestimoDAO.listarAtivos();
        if (ativos.isEmpty()) {
            System.out.println("Nenhum empréstimo ativo no momento.");
            return;
        }
        System.out.println("Empréstimos ativos:");
        ativos.forEach(System.out::println);

        System.out.print("\nID do empréstimo a devolver: ");
        int emprestimoId = Integer.parseInt(sc.nextLine().trim());

        Emprestimo emp = service.devolverLivro(emprestimoId);

        System.out.println("\n✔ Devolução registrada!");
        System.out.printf("   Livro         : %s%n", emp.getLivroTitulo());
        System.out.printf("   Usuário       : %s%n", emp.getUsuarioNome());
        System.out.printf("   Devolvido em  : %s%n", emp.getDataDevolucao());

        BigDecimal multa = emp.getMulta();
        if (multa != null && multa.compareTo(BigDecimal.ZERO) > 0) {
            System.out.printf("   ⚠  Multa por atraso: R$ %.2f%n", multa);
        } else {
            System.out.println("   Sem multa – devolvido no prazo!");
        }
    }

    private void listarAtivos() throws Exception {
        List<Emprestimo> lista = emprestimoDAO.listarAtivos();
        if (lista.isEmpty()) System.out.println("Nenhum empréstimo ativo.");
        else lista.forEach(System.out::println);
    }

    private void listarTodos() throws Exception {
        List<Emprestimo> lista = emprestimoDAO.listarTodos();
        if (lista.isEmpty()) System.out.println("Nenhum empréstimo registrado.");
        else lista.forEach(System.out::println);
    }
}
