package com.biblioteca.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Emprestimo {

    public enum Status { ATIVO, DEVOLVIDO }

    private int        id;
    private int        livroId;
    private int        usuarioId;
    private String     livroTitulo;
    private String     usuarioNome;
    private LocalDate  dataEmprestimo;
    private LocalDate  dataPrevistaDevolucao;
    private LocalDate  dataDevolucao;
    private BigDecimal multa;
    private Status     status;

    public Emprestimo() {}


    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public int getLivroId()                     { return livroId; }
    public void setLivroId(int livroId)         { this.livroId = livroId; }

    public int getUsuarioId()                   { return usuarioId; }
    public void setUsuarioId(int usuarioId)     { this.usuarioId = usuarioId; }

    public String getLivroTitulo()              { return livroTitulo; }
    public void setLivroTitulo(String t)        { this.livroTitulo = t; }

    public String getUsuarioNome()              { return usuarioNome; }
    public void setUsuarioNome(String n)        { this.usuarioNome = n; }

    public LocalDate getDataEmprestimo()                        { return dataEmprestimo; }
    public void setDataEmprestimo(LocalDate dataEmprestimo)     { this.dataEmprestimo = dataEmprestimo; }

    public LocalDate getDataPrevistaDevolucao()                           { return dataPrevistaDevolucao; }
    public void setDataPrevistaDevolucao(LocalDate dataPrevistaDevolucao) { this.dataPrevistaDevolucao = dataPrevistaDevolucao; }

    public LocalDate getDataDevolucao()                     { return dataDevolucao; }
    public void setDataDevolucao(LocalDate dataDevolucao)   { this.dataDevolucao = dataDevolucao; }

    public BigDecimal getMulta()                { return multa; }
    public void setMulta(BigDecimal multa)      { this.multa = multa; }

    public Status getStatus()                   { return status; }
    public void setStatus(Status status)        { this.status = status; }

    @Override
    public String toString() {
        String devolucao = (dataDevolucao != null) ? dataDevolucao.toString() : "Pendente";
        String multaStr  = (multa != null && multa.compareTo(BigDecimal.ZERO) > 0)
                ? String.format("  Multa: R$ %.2f", multa) : "";
        return String.format(
                "[%d] Livro: %-30s | Usuário: %-20s | Empréstimo: %s | Prev. Devolução: %s | Devolução: %s | Status: %s%s",
                id, livroTitulo, usuarioNome, dataEmprestimo, dataPrevistaDevolucao, devolucao, status, multaStr);
    }
}
