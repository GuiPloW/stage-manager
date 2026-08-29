package br.com.guilherme.stagemanager.model;

import java.time.LocalDate;

public class Estagio {

    private Long id;
    private Aluno aluno;
    private Vaga vaga;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private String status;

    public Estagio() {
    }

    public Estagio(Long id, Aluno aluno, Vaga vaga,
                   LocalDate dataInicio, LocalDate dataFim, String status) {
        this.id = id;
        this.aluno = aluno;
        this.vaga = vaga;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public void setAluno(Aluno aluno) {
        this.aluno = aluno;
    }

    public Vaga getVaga() {
        return vaga;
    }

    public void setVaga(Vaga vaga) {
        this.vaga = vaga;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return aluno.getNome() + " - " + vaga.getTitulo();
    }
}