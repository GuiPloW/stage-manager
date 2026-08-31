package br.com.guilherme.stagemanager.controller;

import br.com.guilherme.stagemanager.model.Empresa;
import br.com.guilherme.stagemanager.model.Vaga;
import br.com.guilherme.stagemanager.service.EmpresaService;
import br.com.guilherme.stagemanager.service.VagaService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import br.com.guilherme.stagemanager.exception.BusinessException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class VagaController {

    @FXML
    private TextField campoTitulo;

    @FXML
    private TextArea campoDescricao;

    @FXML
    private TextField campoBolsa;

    @FXML
    private TextField campoCargaHoraria;

    @FXML
    private ComboBox<Empresa> comboEmpresa;

    @FXML
    private TableView<Vaga> tabelaVagas;

    @FXML
    private TableColumn<Vaga, Long> colId;

    @FXML
    private TableColumn<Vaga, String> colTitulo;

    @FXML
    private TableColumn<Vaga, String> colEmpresa;

    @FXML
    private TableColumn<Vaga, BigDecimal> colBolsa;

    @FXML
    private TableColumn<Vaga, Integer> colCargaHoraria;

    @FXML
    private TextField campoBusca;

    private final ObservableList<Vaga> listaVagas =
            FXCollections.observableArrayList();

    private final VagaService vagaService = new VagaService();
    private final EmpresaService empresaService = new EmpresaService();

    private Vaga vagaSelecionada;

    @FXML
    public void initialize() {

        configurarTabela();
        carregarEmpresas();

        configurarBusca();
        carregarVagas();

        tabelaVagas.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabelaVagas.setPlaceholder(
                new Label("Nenhuma vaga cadastrada.")
        );

        tabelaVagas.getSelectionModel()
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

        colTitulo.setCellValueFactory(
                new PropertyValueFactory<>("titulo")
        );

        colEmpresa.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue()
                                .getEmpresa()
                                .getRazaoSocial()
                )
        );

        colBolsa.setCellValueFactory(
                new PropertyValueFactory<>("bolsa")
        );

        colCargaHoraria.setCellValueFactory(
                new PropertyValueFactory<>("cargaHoraria")
        );
    }

    private void carregarEmpresas() {

        try {

            List<Empresa> empresas =
                    empresaService.listarTodos();

            comboEmpresa.setItems(
                    FXCollections.observableArrayList(empresas)
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao carregar empresas",
                    e.getMessage()
            );
        }
    }

    private void carregarVagas() {

        try {

            listaVagas.setAll(
                    vagaService.listarTodos()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao carregar vagas",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void salvarVaga() {

        try {

            Vaga vaga = criarVagaDosCampos();

            vagaService.salvar(vaga);

            mostrarInformacao(
                    "Sucesso",
                    "Vaga cadastrada com sucesso!"
            );

            limparCampos();
            carregarVagas();

        } catch (IllegalArgumentException e) {

            mostrarErro(
                    "Dados inválidos",
                    e.getMessage()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao cadastrar vaga",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void atualizarVaga() {

        if (vagaSelecionada == null) {

            mostrarErro(
                    "Nenhuma vaga selecionada",
                    "Selecione uma vaga na tabela."
            );

            return;
        }

        try {

            Vaga dados = criarVagaDosCampos();

            vagaSelecionada.setTitulo(
                    dados.getTitulo()
            );

            vagaSelecionada.setDescricao(
                    dados.getDescricao()
            );

            vagaSelecionada.setBolsa(
                    dados.getBolsa()
            );

            vagaSelecionada.setCargaHoraria(
                    dados.getCargaHoraria()
            );

            vagaSelecionada.setEmpresa(
                    dados.getEmpresa()
            );

            vagaService.atualizar(
                    vagaSelecionada
            );

            mostrarInformacao(
                    "Sucesso",
                    "Vaga atualizada com sucesso!"
            );

            limparCampos();
            carregarVagas();

        } catch (IllegalArgumentException e) {

            mostrarErro(
                    "Dados inválidos",
                    e.getMessage()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao atualizar vaga",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void excluirVaga() {

        if (vagaSelecionada == null) {

            mostrarErro(
                    "Nenhuma vaga selecionada",
                    "Selecione uma vaga na tabela."
            );

            return;
        }

        Alert confirmacao =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle("StageManager");
        confirmacao.setHeaderText("Excluir vaga");

        confirmacao.setContentText(
                "Deseja realmente excluir "
                        + vagaSelecionada.getTitulo()
                        + "?"
        );

        confirmacao.showAndWait()
                .ifPresent(resposta -> {

                    if (resposta == ButtonType.OK) {

                        try {

                            vagaService.excluir(
                                    vagaSelecionada.getId()
                            );

                            mostrarInformacao(
                                    "Sucesso",
                                    "Vaga excluída com sucesso!"
                            );

                            limparCampos();
                            carregarVagas();

                        } catch (BusinessException e) {

                            mostrarErro(
                                    "Não foi possível excluir",
                                    e.getMessage()
                            );

                        } catch (SQLException e) {

                            mostrarErro(
                                    "Erro ao excluir vaga",
                                    e.getMessage()
                            );
                        }
                    }
                });
    }

    private Vaga criarVagaDosCampos() {

        BigDecimal bolsa;

        try {
            bolsa = new BigDecimal(
                    campoBolsa.getText()
                            .replace(",", ".")
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Bolsa deve ser um valor numérico."
            );
        }

        int cargaHoraria;

        try {
            cargaHoraria = Integer.parseInt(
                    campoCargaHoraria.getText()
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Carga horária deve ser um número inteiro."
            );
        }

        Vaga vaga = new Vaga();

        vaga.setTitulo(
                campoTitulo.getText()
        );

        vaga.setDescricao(
                campoDescricao.getText()
        );

        vaga.setBolsa(
                bolsa
        );

        vaga.setCargaHoraria(
                cargaHoraria
        );

        vaga.setEmpresa(
                comboEmpresa.getValue()
        );

        return vaga;
    }

    private void preencherCampos(Vaga vaga) {

        vagaSelecionada = vaga;

        campoTitulo.setText(
                vaga.getTitulo()
        );

        campoDescricao.setText(
                vaga.getDescricao()
        );

        campoBolsa.setText(
                vaga.getBolsa().toString()
        );

        campoCargaHoraria.setText(
                String.valueOf(
                        vaga.getCargaHoraria()
                )
        );

        for (Empresa empresa : comboEmpresa.getItems()) {

            if (empresa.getId()
                    .equals(vaga.getEmpresa().getId())) {

                comboEmpresa.setValue(empresa);
                break;
            }
        }
    }

    @FXML
    private void limparCampos() {

        campoTitulo.clear();
        campoDescricao.clear();
        campoBolsa.clear();
        campoCargaHoraria.clear();

        comboEmpresa.getSelectionModel()
                .clearSelection();

        vagaSelecionada = null;

        tabelaVagas.getSelectionModel()
                .clearSelection();

        campoTitulo.requestFocus();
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

        FilteredList<Vaga> vagasFiltradas =
                new FilteredList<>(
                        listaVagas,
                        vaga -> true
                );

        campoBusca.textProperty().addListener(
                (observable, valorAntigo, valorNovo) -> {

                    vagasFiltradas.setPredicate(vaga -> {

                        if (valorNovo == null ||
                                valorNovo.isBlank()) {
                            return true;
                        }

                        String busca =
                                valorNovo.toLowerCase().trim();

                        boolean titulo =
                                vaga.getTitulo() != null &&
                                        vaga.getTitulo()
                                                .toLowerCase()
                                                .contains(busca);

                        boolean descricao =
                                vaga.getDescricao() != null &&
                                        vaga.getDescricao()
                                                .toLowerCase()
                                                .contains(busca);

                        boolean empresa =
                                vaga.getEmpresa() != null &&
                                        vaga.getEmpresa().getRazaoSocial() != null &&
                                        vaga.getEmpresa()
                                                .getRazaoSocial()
                                                .toLowerCase()
                                                .contains(busca);

                        return titulo || descricao || empresa;
                    });
                }
        );

        tabelaVagas.setItems(vagasFiltradas);
    }
}