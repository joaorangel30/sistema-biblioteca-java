package com.biblioteca.menu;

import com.biblioteca.dao.LivroDAO;
import com.biblioteca.model.Livro;
import com.biblioteca.service.EmprestimoService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class MenuLivros {

    private final Scanner          sc              = new Scanner(System.in);
    private final LivroDAO         livroDAO        = new LivroDAO();
    private final EmprestimoService emprestimoService = new EmprestimoService();

    public void exibir() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println("""
                    
                    ╔══════════════════════════════╗
                    ║     UC01 – GERENCIAR LIVROS  ║
                    ╠══════════════════════════════╣
                    ║  1. Listar todos os livros   ║
                    ║  2. Cadastrar livro           ║
                    ║  3. Editar livro              ║
                    ║  4. Excluir livro             ║
                    ║  0. Voltar                   ║
                    ╚══════════════════════════════╝
                    Opção:\s""");
            String op = sc.nextLine().trim();
            try {
                switch (op) {
                    case "1" -> listar();
                    case "2" -> cadastrar();
                    case "3" -> editar();
                    case "4" -> excluir();
                    case "0" -> voltar = true;
                    default  -> System.out.println("Opção inválida.");
                }
            } catch (Exception e) {
                System.out.println("✗ Erro: " + e.getMessage());
            }
        }
    }

    private void listar() throws Exception {
        List<Livro> livros = livroDAO.listarTodos();
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro cadastrado.");
        } else {
            System.out.println("\n=== LIVROS CADASTRADOS ===");
            livros.forEach(System.out::println);
        }
    }

    private void cadastrar() throws Exception {
        System.out.print("Título : ");
        String titulo = sc.nextLine().trim();
        System.out.print("Autor  : ");
        String autor = sc.nextLine().trim();

        if (titulo.isBlank() || autor.isBlank()) {
            System.out.println("✗ Título e autor são obrigatórios.");
            return;
        }

        Livro livro = new Livro(titulo, autor);
        int id = livroDAO.inserir(livro);
        System.out.println("✔ Livro cadastrado com ID " + id);
    }

    private void editar() throws Exception {
        System.out.print("ID do livro a editar: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        Optional<Livro> opt = livroDAO.buscarPorId(id);
        if (opt.isEmpty()) {
            System.out.println("✗ Livro não encontrado.");
            return;
        }

        Livro livro = opt.get();
        System.out.println("Livro atual: " + livro);
        System.out.print("Novo título (Enter para manter): ");
        String titulo = sc.nextLine().trim();
        System.out.print("Novo autor  (Enter para manter): ");
        String autor = sc.nextLine().trim();

        if (!titulo.isBlank()) livro.setTitulo(titulo);
        if (!autor.isBlank())  livro.setAutor(autor);

        livroDAO.atualizar(livro);
        System.out.println("✔ Livro atualizado.");
    }

    private void excluir() throws Exception {
        System.out.print("ID do livro a excluir: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        Optional<Livro> opt = livroDAO.buscarPorId(id);
        if (opt.isEmpty()) {
            System.out.println("✗ Livro não encontrado.");
            return;
        }

        System.out.println("Livro: " + opt.get());
        System.out.print("Confirmar exclusão? (s/n): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("s")) {
            System.out.println("Exclusão cancelada.");
            return;
        }

        emprestimoService.excluirLivro(id);
        System.out.println("✔ Livro excluído.");
    }
}
