package br.com.guilherme.stagemanager.service;

import br.com.guilherme.stagemanager.dao.VagaDAO;
import br.com.guilherme.stagemanager.model.Vaga;
import br.com.guilherme.stagemanager.exception.BusinessException;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class VagaService {

    private final VagaDAO vagaDAO;

    public VagaService() {
        this.vagaDAO = new VagaDAO();
    }

    public Vaga salvar(Vaga vaga) throws SQLException {

        validarVaga(vaga);

        return vagaDAO.salvar(vaga);
    }

    public List<Vaga> listarTodos() throws SQLException {
        return vagaDAO.listarTodos();
    }

    public void atualizar(Vaga vaga) throws SQLException {

        if (vaga == null || vaga.getId() == null) {
            throw new IllegalArgumentException(
                    "Vaga precisa possuir um ID para ser atualizada."
            );
        }

        validarVaga(vaga);

        vagaDAO.atualizar(vaga);
    }

    public void excluir(Long id) throws SQLException {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID inválido.");
        }

        try {
            vagaDAO.excluir(id);

        } catch (SQLException e) {

            String mensagem = e.getMessage();

            if (mensagem != null && mensagem.contains("fk_estagio_vaga")) {
                throw new BusinessException(
                        "Não é possível excluir esta vaga porque existem estágios vinculados a ela."
                );
            }

            throw e;
        }
    }

    private void validarVaga(Vaga vaga) {

        if (vaga == null) {
            throw new IllegalArgumentException(
                    "Vaga não pode ser nula."
            );
        }

        if (vaga.getTitulo() == null
                || vaga.getTitulo().isBlank()) {

            throw new IllegalArgumentException(
                    "Título da vaga é obrigatório."
            );
        }

        if (vaga.getBolsa() == null
                || vaga.getBolsa().compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Bolsa deve ser maior ou igual a zero."
            );
        }

        if (vaga.getCargaHoraria() == null
                || vaga.getCargaHoraria() <= 0) {

            throw new IllegalArgumentException(
                    "Carga horária deve ser maior que zero."
            );
        }

        if (vaga.getEmpresa() == null
                || vaga.getEmpresa().getId() == null) {

            throw new IllegalArgumentException(
                    "Selecione uma empresa."
            );
        }
    }
}