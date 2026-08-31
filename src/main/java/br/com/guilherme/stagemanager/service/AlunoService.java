package br.com.guilherme.stagemanager.service;

import br.com.guilherme.stagemanager.dao.AlunoDAO;
import br.com.guilherme.stagemanager.model.Aluno;
import br.com.guilherme.stagemanager.exception.BusinessException;

import java.sql.SQLException;
import java.util.List;

public class AlunoService {

    private final AlunoDAO alunoDAO;

    public AlunoService() {
        this.alunoDAO = new AlunoDAO();
    }

    public Aluno salvar(Aluno aluno) throws SQLException {

        validarAluno(aluno);

        try {
            return alunoDAO.salvar(aluno);

        } catch (SQLException e) {

            String mensagem = e.getMessage();

            if (mensagem != null && mensagem.contains("aluno_cpf_key")) {
                throw new BusinessException(
                        "Já existe um aluno cadastrado com este CPF."
                );
            }

            if (mensagem != null && mensagem.contains("aluno_email_key")) {
                throw new BusinessException(
                        "Já existe um aluno cadastrado com este e-mail."
                );
            }

            throw e;
        }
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

        try {
            alunoDAO.excluir(id);

        } catch (SQLException e) {

            String mensagem = e.getMessage();

            if (mensagem != null && mensagem.contains("fk_estagio_aluno")) {
                throw new BusinessException(
                        "Não é possível excluir este aluno porque existem estágios vinculados a ele."
                );
            }

            throw e;
        }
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