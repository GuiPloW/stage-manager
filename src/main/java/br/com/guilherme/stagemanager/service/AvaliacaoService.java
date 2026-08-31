package br.com.guilherme.stagemanager.service;

import br.com.guilherme.stagemanager.dao.AvaliacaoDAO;
import br.com.guilherme.stagemanager.model.Avaliacao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class AvaliacaoService {

    private final AvaliacaoDAO avaliacaoDAO;

    public AvaliacaoService() {
        this.avaliacaoDAO = new AvaliacaoDAO();
    }

    public Avaliacao salvar(Avaliacao avaliacao) throws SQLException {

        validarAvaliacao(avaliacao);

        return avaliacaoDAO.salvar(avaliacao);
    }

    public List<Avaliacao> listarTodos() throws SQLException {
        return avaliacaoDAO.listarTodos();
    }

    public void atualizar(Avaliacao avaliacao) throws SQLException {

        if (avaliacao == null || avaliacao.getId() == null) {
            throw new IllegalArgumentException(
                    "Avaliação precisa possuir um ID para ser atualizada."
            );
        }

        validarAvaliacao(avaliacao);

        avaliacaoDAO.atualizar(avaliacao);
    }

    public void excluir(Long id) throws SQLException {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "ID inválido."
            );
        }

        avaliacaoDAO.excluir(id);
    }

    private void validarAvaliacao(Avaliacao avaliacao) {

        if (avaliacao == null) {
            throw new IllegalArgumentException(
                    "Avaliação não pode ser nula."
            );
        }

        if (avaliacao.getEstagio() == null
                || avaliacao.getEstagio().getId() == null) {

            throw new IllegalArgumentException(
                    "Selecione um estágio."
            );
        }

        if (avaliacao.getNota() == null) {
            throw new IllegalArgumentException(
                    "Nota é obrigatória."
            );
        }

        if (avaliacao.getNota().compareTo(BigDecimal.ZERO) < 0
                || avaliacao.getNota().compareTo(
                new BigDecimal("10")
        ) > 0) {

            throw new IllegalArgumentException(
                    "Nota deve estar entre 0 e 10."
            );
        }

        if (avaliacao.getDataAvaliacao() == null) {
            throw new IllegalArgumentException(
                    "Data da avaliação é obrigatória."
            );
        }
    }
}