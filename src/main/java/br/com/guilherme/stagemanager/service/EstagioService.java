package br.com.guilherme.stagemanager.service;

import br.com.guilherme.stagemanager.dao.EstagioDAO;
import br.com.guilherme.stagemanager.model.Estagio;
import br.com.guilherme.stagemanager.exception.BusinessException;

import java.sql.SQLException;
import java.util.List;

public class EstagioService {

    private final EstagioDAO estagioDAO;

    public EstagioService() {
        this.estagioDAO = new EstagioDAO();
    }

    public Estagio salvar(Estagio estagio) throws SQLException {

        validarEstagio(estagio);

        return estagioDAO.salvar(estagio);
    }

    public List<Estagio> listarTodos() throws SQLException {
        return estagioDAO.listarTodos();
    }

    public void atualizar(Estagio estagio) throws SQLException {

        if (estagio == null || estagio.getId() == null) {
            throw new IllegalArgumentException(
                    "Estágio precisa possuir um ID para ser atualizado."
            );
        }

        validarEstagio(estagio);

        estagioDAO.atualizar(estagio);
    }

    public void excluir(Long id) throws SQLException {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID inválido.");
        }

        try {
            estagioDAO.excluir(id);

        } catch (SQLException e) {

            String mensagem = e.getMessage();

            if (mensagem != null && mensagem.contains("fk_avaliacao_estagio")) {
                throw new BusinessException(
                        "Não é possível excluir este estágio porque existem avaliações vinculadas a ele."
                );
            }

            throw e;
        }
    }

    private void validarEstagio(Estagio estagio) {

        if (estagio == null) {
            throw new IllegalArgumentException(
                    "Estágio não pode ser nulo."
            );
        }

        if (estagio.getAluno() == null
                || estagio.getAluno().getId() == null) {

            throw new IllegalArgumentException(
                    "Selecione um aluno."
            );
        }

        if (estagio.getVaga() == null
                || estagio.getVaga().getId() == null) {

            throw new IllegalArgumentException(
                    "Selecione uma vaga."
            );
        }

        if (estagio.getDataInicio() == null) {
            throw new IllegalArgumentException(
                    "Data de início é obrigatória."
            );
        }

        if (estagio.getDataFim() != null
                && estagio.getDataFim()
                .isBefore(estagio.getDataInicio())) {

            throw new IllegalArgumentException(
                    "Data final não pode ser anterior à data inicial."
            );
        }

        if (estagio.getStatus() == null
                || estagio.getStatus().isBlank()) {

            throw new IllegalArgumentException(
                    "Status é obrigatório."
            );
        }

        if (!estagio.getStatus().equals("ATIVO")
                && !estagio.getStatus().equals("FINALIZADO")
                && !estagio.getStatus().equals("CANCELADO")) {

            throw new IllegalArgumentException(
                    "Status inválido."
            );
        }
    }
}