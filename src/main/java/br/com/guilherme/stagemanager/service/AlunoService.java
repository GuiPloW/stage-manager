package br.com.guilherme.stagemanager.service;

import br.com.guilherme.stagemanager.dao.AlunoDAO;
import br.com.guilherme.stagemanager.model.Aluno;

import java.sql.SQLException;
import java.util.List;

public class AlunoService {

    private final AlunoDAO alunoDAO;

    public AlunoService() {
        this.alunoDAO = new AlunoDAO();
    }

    public Aluno salvar(Aluno aluno) throws SQLException {

        validarAluno(aluno);

        return alunoDAO.salvar(aluno);
    }

    public List<Aluno> listarTodos() throws SQLException {
        return alunoDAO.listarTodos();
    }

    public Aluno buscarPorId(Long id) throws SQLException {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID inválido.");
        }

        return alunoDAO.buscarPorId(id);
    }

    public void atualizar(Aluno aluno) throws SQLException {

        if (aluno.getId() == null) {
            throw new IllegalArgumentException(
                    "Aluno precisa possuir um ID para ser atualizado."
            );
        }

        validarAluno(aluno);

        alunoDAO.atualizar(aluno);
    }

    public void excluir(Long id) throws SQLException {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID inválido.");
        }

        alunoDAO.excluir(id);
    }

    private void validarAluno(Aluno aluno) {

        if (aluno == null) {
            throw new IllegalArgumentException("Aluno não pode ser nulo.");
        }

        if (aluno.getNome() == null || aluno.getNome().isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório.");
        }

        if (aluno.getCpf() == null || aluno.getCpf().isBlank()) {
            throw new IllegalArgumentException("CPF é obrigatório.");
        }

        if (aluno.getEmail() == null || aluno.getEmail().isBlank()) {
            throw new IllegalArgumentException("E-mail é obrigatório.");
        }

        if (!aluno.getEmail().contains("@")) {
            throw new IllegalArgumentException("E-mail inválido.");
        }

        if (aluno.getCurso() == null || aluno.getCurso().isBlank()) {
            throw new IllegalArgumentException("Curso é obrigatório.");
        }

        if (aluno.getSemestre() == null || aluno.getSemestre() <= 0) {
            throw new IllegalArgumentException(
                    "Semestre deve ser maior que zero."
            );
        }
    }
}