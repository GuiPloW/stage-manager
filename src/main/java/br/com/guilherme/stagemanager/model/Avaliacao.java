package br.com.guilherme.stagemanager.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Avaliacao {

    private Long id;
    private Estagio estagio;
    private BigDecimal nota;
    private String observacao;
    private LocalDate dataAvaliacao;

    public Avaliacao() {
    }

    public Avaliacao(Long id, Estagio estagio, BigDecimal nota,
                     String observacao, LocalDate dataAvaliacao) {
        this.id = id;
        this.estagio = estagio;
        this.nota = nota;
        this.observacao = observacao;
        this.dataAvaliacao = dataAvaliacao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Estagio getEstagio() {
        return estagio;
    }

    public void setEstagio(Estagio estagio) {
        this.estagio = estagio;
    }

    public BigDecimal getNota() {
        return nota;
    }

    public void setNota(BigDecimal nota) {
        this.nota = nota;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public LocalDate getDataAvaliacao() {
        return dataAvaliacao;
    }

    public void setDataAvaliacao(LocalDate dataAvaliacao) {
        this.dataAvaliacao = dataAvaliacao;
    }

    @Override
    public String toString() {
        return "Avaliação - " + estagio.getAluno().getNome();
    }
}