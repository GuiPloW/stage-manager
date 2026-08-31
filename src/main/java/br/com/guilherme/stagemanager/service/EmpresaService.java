package br.com.guilherme.stagemanager.service;

import br.com.guilherme.stagemanager.dao.EmpresaDAO;
import br.com.guilherme.stagemanager.model.Empresa;
import br.com.guilherme.stagemanager.exception.BusinessException;

import java.sql.SQLException;
import java.util.List;

public class EmpresaService {

    private final EmpresaDAO empresaDAO;

    public EmpresaService() {
        this.empresaDAO = new EmpresaDAO();
    }

    public Empresa salvar(Empresa empresa) throws SQLException {

        validarEmpresa(empresa);

        try {
            return empresaDAO.salvar(empresa);

        } catch (SQLException e) {

            String mensagem = e.getMessage();

            if (mensagem != null && mensagem.contains("empresa_cnpj_key")) {
                throw new BusinessException(
                        "Já existe uma empresa cadastrada com este CNPJ."
                );
            }

            throw e;
        }
    }

    public List<Empresa> listarTodos() throws SQLException {
        return empresaDAO.listarTodos();
    }

    public Empresa buscarPorId(Long id) throws SQLException {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID inválido.");
        }

        return empresaDAO.buscarPorId(id);
    }

    public void atualizar(Empresa empresa) throws SQLException {

        if (empresa.getId() == null) {
            throw new IllegalArgumentException(
                    "Empresa precisa possuir um ID para ser atualizada."
            );
        }

        validarEmpresa(empresa);

        empresaDAO.atualizar(empresa);
    }

    public void excluir(Long id) throws SQLException {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID inválido.");
        }

        try {
            empresaDAO.excluir(id);

        } catch (SQLException e) {

            String mensagem = e.getMessage();

            if (mensagem != null && mensagem.contains("fk_vaga_empresa")) {
                throw new BusinessException(
                        "Não é possível excluir esta empresa porque existem vagas vinculadas a ela."
                );
            }

            throw e;
        }
    }

    private void validarEmpresa(Empresa empresa) {

        if (empresa == null) {
            throw new IllegalArgumentException(
                    "Empresa não pode ser nula."
            );
        }

        if (empresa.getRazaoSocial() == null
                || empresa.getRazaoSocial().isBlank()) {

            throw new IllegalArgumentException(
                    "Razão social é obrigatória."
            );
        }

        if (empresa.getCnpj() == null
                || empresa.getCnpj().isBlank()) {

            throw new IllegalArgumentException(
                    "CNPJ é obrigatório."
            );
        }

        if (empresa.getEmail() != null
                && !empresa.getEmail().isBlank()
                && !empresa.getEmail().contains("@")) {

            throw new IllegalArgumentException(
                    "E-mail inválido."
            );
        }
    }
}