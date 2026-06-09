package com.biblioteca;

import com.biblioteca.config.DatabaseConnection;
import com.biblioteca.menu.MenuEmprestimos;
import com.biblioteca.menu.MenuLivros;
import com.biblioteca.menu.MenuUsuarios;

import java.util.Scanner;


public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("╔════════════════════════════════════╗");
        System.out.println("║      SISTEMA DE BIBLIOTECA         ║");
        System.out.println("╚════════════════════════════════════╝");


        try {
            DatabaseConnection.getConnection();
            System.out.println("✔ Conectado ao banco de dados.\n");
        } catch (Exception e) {
            System.err.println("✗ Falha na conexão com o banco: " + e.getMessage());
            System.err.println("  Verifique as configurações em DatabaseConnection.java");
            return;
        }

        MenuLivros      menuLivros      = new MenuLivros();
        MenuEmprestimos menuEmprestimos = new MenuEmprestimos();
        MenuUsuarios    menuUsuarios    = new MenuUsuarios();

        boolean rodando = true;
        while (rodando) {
            System.out.println("""
                    ╔════════════════════════════════════╗
                    ║           MENU PRINCIPAL           ║
                    ╠════════════════════════════════════╣
                    ║  1. Gerenciar Livros    (UC01)     ║
                    ║  2. Realizar Empréstimo (UC02)     ║
                    ║  3. Devolver Livro      (UC03)     ║
                    ║  4. Gerenciar Usuários             ║
                    ║  0. Sair                           ║
                    ╚════════════════════════════════════╝
                    Opção:\s""");

            String opcao = sc.nextLine().trim();
            switch (opcao) {
                case "1" -> menuLivros.exibir();
                case "2" -> menuEmprestimos.exibir();
                case "3" -> menuEmprestimos.exibir();
                case "4" -> menuUsuarios.exibir();
                case "0" -> rodando = false;
                default  -> System.out.println("Opção inválida. Tente novamente.");
            }
        }

        DatabaseConnection.close();
        System.out.println("Sistema encerrado. Até mais!");
    }
}
