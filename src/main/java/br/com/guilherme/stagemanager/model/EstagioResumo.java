package br.com.guilherme.stagemanager.model;

public class EstagioResumo {

    private final String aluno;
    private final String empresa;
    private final String vaga;
    private final String status;

    public EstagioResumo(
            String aluno,
            String empresa,
            String vaga,
            String status
    ) {
        this.aluno = aluno;
        this.empresa = empresa;
        this.vaga = vaga;
        this.status = status;
    }

    public String getAluno() {
        return aluno;
    }

    public String getEmpresa() {
        return empresa;
    }

    public String getVaga() {
        return vaga;
    }

    public String getStatus() {
        return status;
    }
}