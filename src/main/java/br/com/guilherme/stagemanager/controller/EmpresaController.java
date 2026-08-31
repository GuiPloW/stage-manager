package br.com.guilherme.stagemanager.controller;

import br.com.guilherme.stagemanager.model.Empresa;
import br.com.guilherme.stagemanager.service.EmpresaService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import br.com.guilherme.stagemanager.exception.BusinessException;

import javafx.scene.control.TextField;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import java.sql.SQLException;
import java.util.List;

public class EmpresaController {

    @FXML
    private TextField campoRazaoSocial;

    @FXML
    private TextField campoCnpj;

    @FXML
    private TextField campoEmail;

    @FXML
    private TextField campoTelefone;

    @FXML
    private TextField campoEndereco;

    @FXML
    private TableView<Empresa> tabelaEmpresas;

    @FXML
    private TableColumn<Empresa, Long> colId;

    @FXML
    private TableColumn<Empresa, String> colRazaoSocial;

    @FXML
    private TableColumn<Empresa, String> colCnpj;

    @FXML
    private TableColumn<Empresa, String> colEmail;

    @FXML
    private TableColumn<Empresa, String> colTelefone;

    @FXML
    private TextField campoBusca;

    private final ObservableList<Empresa> listaEmpresas =
            FXCollections.observableArrayList();

    private final EmpresaService empresaService =
            new EmpresaService();

    private Empresa empresaSelecionada;

    @FXML
    public void initialize() {

        configurarTabela();
        configurarBusca();
        carregarEmpresas();

        tabelaEmpresas.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabelaEmpresas.setPlaceholder(
                new Label("Nenhuma empresa cadastrada.")
        );

        tabelaEmpresas.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, antigo, selecionado) -> {

                    if (selecionado != null) {
                        preencherCampos(selecionado);
                    }
                });
    }

    private void configurarTabela() {

        colId.setCellValueFactory(
                new PropertyValueFactory<>("id")
        );

        colRazaoSocial.setCellValueFactory(
                new PropertyValueFactory<>("razaoSocial")
        );

        colCnpj.setCellValueFactory(
                new PropertyValueFactory<>("cnpj")
        );

        colEmail.setCellValueFactory(
                new PropertyValueFactory<>("email")
        );

        colTelefone.setCellValueFactory(
                new PropertyValueFactory<>("telefone")
        );
    }

    private void carregarEmpresas() {

        try {

            listaEmpresas.setAll(
                    empresaService.listarTodos()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao carregar empresas",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void salvarEmpresa() {

        try {

            Empresa empresa = new Empresa();

            empresa.setRazaoSocial(
                    campoRazaoSocial.getText()
            );

            empresa.setCnpj(
                    campoCnpj.getText()
            );

            empresa.setEmail(
                    campoEmail.getText()
            );

            empresa.setTelefone(
                    campoTelefone.getText()
            );

            empresa.setEndereco(
                    campoEndereco.getText()
            );

            empresaService.salvar(empresa);

            mostrarInformacao(
                    "Sucesso",
                    "Empresa cadastrada com sucesso!"
            );

            limparCampos();
            carregarEmpresas();

        } catch (IllegalArgumentException e) {

            mostrarErro(
                    "Dados inválidos",
                    e.getMessage()
            );

        } catch (BusinessException e) {

            mostrarErro(
                    "Não foi possível cadastrar",
                    e.getMessage()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao cadastrar empresa",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void atualizarEmpresa() {

        if (empresaSelecionada == null) {

            mostrarErro(
                    "Nenhuma empresa selecionada",
                    "Selecione uma empresa na tabela."
            );

            return;
        }

        try {

            empresaSelecionada.setRazaoSocial(
                    campoRazaoSocial.getText()
            );

            empresaSelecionada.setCnpj(
                    campoCnpj.getText()
            );

            empresaSelecionada.setEmail(
                    campoEmail.getText()
            );

            empresaSelecionada.setTelefone(
                    campoTelefone.getText()
            );

            empresaSelecionada.setEndereco(
                    campoEndereco.getText()
            );

            empresaService.atualizar(
                    empresaSelecionada
            );

            mostrarInformacao(
                    "Sucesso",
                    "Empresa atualizada com sucesso!"
            );

            limparCampos();
            carregarEmpresas();

        } catch (IllegalArgumentException e) {

            mostrarErro(
                    "Dados inválidos",
                    e.getMessage()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao atualizar empresa",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void excluirEmpresa() {

        if (empresaSelecionada == null) {

            mostrarErro(
                    "Nenhuma empresa selecionada",
                    "Selecione uma empresa na tabela."
            );

            return;
        }

        Alert confirmacao =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle("StageManager");
        confirmacao.setHeaderText("Excluir empresa");

        confirmacao.setContentText(
                "Deseja realmente excluir "
                        + empresaSelecionada.getRazaoSocial()
                        + "?"
        );

        confirmacao.showAndWait()
                .ifPresent(resposta -> {

                    if (resposta == ButtonType.OK) {

                        try {

                            empresaService.excluir(
                                    empresaSelecionada.getId()
                            );

                            mostrarInformacao(
                                    "Sucesso",
                                    "Empresa excluída com sucesso!"
                            );

                            limparCampos();
                            carregarEmpresas();

                        } catch (BusinessException e) {

                            mostrarErro(
                                    "Não foi possível excluir",
                                    e.getMessage()
                            );

                        } catch (SQLException e) {

                            mostrarErro(
                                    "Erro ao excluir empresa",
                                    e.getMessage()
                            );
                        }
                    }
                });
    }

    private void preencherCampos(Empresa empresa) {

        empresaSelecionada = empresa;

        campoRazaoSocial.setText(
                empresa.getRazaoSocial()
        );

        campoCnpj.setText(
                empresa.getCnpj()
        );

        campoEmail.setText(
                empresa.getEmail()
        );

        campoTelefone.setText(
                empresa.getTelefone()
        );

        campoEndereco.setText(
                empresa.getEndereco()
        );
    }

    @FXML
    private void limparCampos() {

        campoRazaoSocial.clear();
        campoCnpj.clear();
        campoEmail.clear();
        campoTelefone.clear();
        campoEndereco.clear();

        empresaSelecionada = null;

        tabelaEmpresas
                .getSelectionModel()
                .clearSelection();

        campoRazaoSocial.requestFocus();
    }

    private void mostrarErro(
            String titulo,
            String mensagem
    ) {

        Alert alert =
                new Alert(Alert.AlertType.ERROR);

        alert.setTitle("StageManager");
        alert.setHeaderText(titulo);
        alert.setContentText(mensagem);

        alert.showAndWait();
    }

    private void mostrarInformacao(
            String titulo,
            String mensagem
    ) {

        Alert alert =
                new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("StageManager");
        alert.setHeaderText(titulo);
        alert.setContentText(mensagem);

        alert.showAndWait();
    }

    private void configurarBusca() {

        FilteredList<Empresa> empresasFiltradas =
                new FilteredList<>(
                        listaEmpresas,
                        empresa -> true
                );

        campoBusca.textProperty().addListener(
                (observable, valorAntigo, valorNovo) -> {

                    empresasFiltradas.setPredicate(empresa -> {

                        if (valorNovo == null ||
                                valorNovo.isBlank()) {
                            return true;
                        }

                        String busca =
                                valorNovo.toLowerCase().trim();

                        boolean razaoSocial =
                                empresa.getRazaoSocial() != null &&
                                        empresa.getRazaoSocial()
                                                .toLowerCase()
                                                .contains(busca);

                        boolean cnpj =
                                empresa.getCnpj() != null &&
                                        empresa.getCnpj()
                                                .toLowerCase()
                                                .contains(busca);

                        boolean email =
                                empresa.getEmail() != null &&
                                        empresa.getEmail()
                                                .toLowerCase()
                                                .contains(busca);

                        return razaoSocial || cnpj || email;
                    });
                }
        );

        tabelaEmpresas.setItems(empresasFiltradas);
    }
}