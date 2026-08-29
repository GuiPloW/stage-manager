package br.com.guilherme.stagemanager.model;

import java.math.BigDecimal;

public class Vaga {

    private Long id;
    private String titulo;
    private String descricao;
    private BigDecimal bolsa;
    private Integer cargaHoraria;
    private Empresa empresa;

    public Vaga() {
    }

    public Vaga(Long id, String titulo, String descricao,
                BigDecimal bolsa, Integer cargaHoraria, Empresa empresa) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.bolsa = bolsa;
        this.cargaHoraria = cargaHoraria;
        this.empresa = empresa;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getBolsa() {
        return bolsa;
    }

    public void setBolsa(BigDecimal bolsa) {
        this.bolsa = bolsa;
    }

    public Integer getCargaHoraria() {
        return cargaHoraria;
    }

    public void setCargaHoraria(Integer cargaHoraria) {
        this.cargaHoraria = cargaHoraria;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    @Override
    public String toString() {
        return titulo;
    }
}