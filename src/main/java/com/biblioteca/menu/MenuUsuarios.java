package com.biblioteca.menu;

import com.biblioteca.dao.UsuarioDAO;
import com.biblioteca.model.Usuario;

import java.util.Optional;
import java.util.Scanner;

public class MenuUsuarios {

    private final Scanner    sc         = new Scanner(System.in);
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public void exibir() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println("""
                    
                    ╔══════════════════════════════╗
                    ║   GERENCIAR USUÁRIOS         ║
                    ╠══════════════════════════════╣
                    ║  1. Listar usuários          ║
                    ║  2. Cadastrar usuário        ║
                    ║  3. Editar usuário           ║
                    ║  4. Excluir usuário          ║
                    ║  0. Voltar                   ║
                    ╚══════════════════════════════╝
                    Opção:\s""");
            String op = sc.nextLine().trim();
            try {
                switch (op) {
                    case "1" -> usuarioDAO.listarTodos().forEach(System.out::println);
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

    private void cadastrar() throws Exception {
        System.out.print("Nome  : ");
        String nome = sc.nextLine().trim();
        System.out.print("Email : ");
        String email = sc.nextLine().trim();

        if (nome.isBlank() || email.isBlank()) {
            System.out.println("✗ Nome e email são obrigatórios.");
            return;
        }
        Usuario u = new Usuario(nome, email);
        int id = usuarioDAO.inserir(u);
        System.out.println("✔ Usuário cadastrado com ID " + id);
    }

    private void editar() throws Exception {
        System.out.print("ID do usuário: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        Optional<Usuario> opt = usuarioDAO.buscarPorId(id);
        if (opt.isEmpty()) { System.out.println("✗ Não encontrado."); return; }

        Usuario u = opt.get();
        System.out.println("Atual: " + u);
        System.out.print("Novo nome  (Enter = manter): ");
        String nome = sc.nextLine().trim();
        System.out.print("Novo email (Enter = manter): ");
        String email = sc.nextLine().trim();

        if (!nome.isBlank())  u.setNome(nome);
        if (!email.isBlank()) u.setEmail(email);
        usuarioDAO.atualizar(u);
        System.out.println("✔ Usuário atualizado.");
    }

    private void excluir() throws Exception {
        System.out.print("ID do usuário: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Confirmar? (s/n): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("s")) return;
        usuarioDAO.excluir(id);
        System.out.println("✔ Usuário excluído.");
    }
}
