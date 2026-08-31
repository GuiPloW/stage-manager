package br.com.guilherme.stagemanager.controller;

import br.com.guilherme.stagemanager.model.Aluno;
import br.com.guilherme.stagemanager.model.Estagio;
import br.com.guilherme.stagemanager.model.Vaga;
import br.com.guilherme.stagemanager.service.AlunoService;
import br.com.guilherme.stagemanager.service.EstagioService;
import br.com.guilherme.stagemanager.service.VagaService;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import br.com.guilherme.stagemanager.exception.BusinessException;

import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class EstagioController {

    @FXML
    private ComboBox<Aluno> comboAluno;

    @FXML
    private ComboBox<Vaga> comboVaga;

    @FXML
    private DatePicker campoDataInicio;

    @FXML
    private DatePicker campoDataFim;

    @FXML
    private ComboBox<String> comboStatus;

    @FXML
    private TableView<Estagio> tabelaEstagios;

    @FXML
    private TableColumn<Estagio, Long> colId;

    @FXML
    private TableColumn<Estagio, String> colAluno;

    @FXML
    private TableColumn<Estagio, String> colVaga;

    @FXML
    private TableColumn<Estagio, String> colEmpresa;

    @FXML
    private TableColumn<Estagio, LocalDate> colDataInicio;

    @FXML
    private TableColumn<Estagio, LocalDate> colDataFim;

    @FXML
    private TableColumn<Estagio, String> colStatus;

    @FXML
    private TextField campoBusca;

    private final ObservableList<Estagio> listaEstagios =
            FXCollections.observableArrayList();

    private final EstagioService estagioService = new EstagioService();
    private final AlunoService alunoService = new AlunoService();
    private final VagaService vagaService = new VagaService();

    private Estagio estagioSelecionado;

    @FXML
    public void initialize() {

        configurarTabela();
        carregarStatus();
        carregarAlunos();
        carregarVagas();

        configurarBusca();
        carregarEstagios();

        tabelaEstagios.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabelaEstagios.setPlaceholder(
                new Label("Nenhum estágio cadastrado.")
        );

        tabelaEstagios.getSelectionModel()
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

        colAluno.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue()
                                .getAluno()
                                .getNome()
                )
        );

        colVaga.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue()
                                .getVaga()
                                .getTitulo()
                )
        );

        colEmpresa.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue()
                                .getVaga()
                                .getEmpresa()
                                .getRazaoSocial()
                )
        );

        colDataInicio.setCellValueFactory(
                cellData -> new SimpleObjectProperty<>(
                        cellData.getValue().getDataInicio()
                )
        );

        colDataFim.setCellValueFactory(
                cellData -> new SimpleObjectProperty<>(
                        cellData.getValue().getDataFim()
                )
        );

        colStatus.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        colStatus.setCellFactory(column -> new TableCell<Estagio, String>() {

            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);

                getStyleClass().removeAll(
                        "status-ativo",
                        "status-finalizado",
                        "status-cancelado"
                );

                if (empty || status == null) {
                    setText(null);
                    return;
                }

                setText(status);

                switch (status) {

                    case "ATIVO" ->
                            getStyleClass().add("status-ativo");

                    case "FINALIZADO" ->
                            getStyleClass().add("status-finalizado");

                    case "CANCELADO" ->
                            getStyleClass().add("status-cancelado");
                }
            }
        });
    }

    private void carregarStatus() {

        comboStatus.setItems(
                FXCollections.observableArrayList(
                        "ATIVO",
                        "FINALIZADO",
                        "CANCELADO"
                )
        );
    }

    private void carregarAlunos() {

        try {

            List<Aluno> alunos =
                    alunoService.listarTodos();

            comboAluno.setItems(
                    FXCollections.observableArrayList(alunos)
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao carregar alunos",
                    e.getMessage()
            );
        }
    }

    private void carregarVagas() {

        try {

            List<Vaga> vagas =
                    vagaService.listarTodos();

            comboVaga.setItems(
                    FXCollections.observableArrayList(vagas)
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao carregar vagas",
                    e.getMessage()
            );
        }
    }

    private void carregarEstagios() {

        try {

            listaEstagios.setAll(
                    estagioService.listarTodos()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao carregar estágios",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void salvarEstagio() {

        try {

            Estagio estagio = criarEstagioDosCampos();

            estagioService.salvar(estagio);

            mostrarInformacao(
                    "Sucesso",
                    "Estágio cadastrado com sucesso!"
            );

            limparCampos();
            carregarEstagios();

        } catch (IllegalArgumentException e) {

            mostrarErro(
                    "Dados inválidos",
                    e.getMessage()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao cadastrar estágio",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void atualizarEstagio() {

        if (estagioSelecionado == null) {

            mostrarErro(
                    "Nenhum estágio selecionado",
                    "Selecione um estágio na tabela."
            );

            return;
        }

        try {

            Estagio dados = criarEstagioDosCampos();

            estagioSelecionado.setAluno(
                    dados.getAluno()
            );

            estagioSelecionado.setVaga(
                    dados.getVaga()
            );

            estagioSelecionado.setDataInicio(
                    dados.getDataInicio()
            );

            estagioSelecionado.setDataFim(
                    dados.getDataFim()
            );

            estagioSelecionado.setStatus(
                    dados.getStatus()
            );

            estagioService.atualizar(
                    estagioSelecionado
            );

            mostrarInformacao(
                    "Sucesso",
                    "Estágio atualizado com sucesso!"
            );

            limparCampos();
            carregarEstagios();

        } catch (IllegalArgumentException e) {

            mostrarErro(
                    "Dados inválidos",
                    e.getMessage()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao atualizar estágio",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void excluirEstagio() {

        if (estagioSelecionado == null) {

            mostrarErro(
                    "Nenhum estágio selecionado",
                    "Selecione um estágio na tabela."
            );

            return;
        }

        Alert confirmacao =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle("StageManager");
        confirmacao.setHeaderText("Excluir estágio");

        confirmacao.setContentText(
                "Deseja realmente excluir o estágio de "
                        + estagioSelecionado.getAluno().getNome()
                        + "?"
        );

        confirmacao.showAndWait()
                .ifPresent(resposta -> {

                    if (resposta == ButtonType.OK) {

                        try {

                            estagioService.excluir(
                                    estagioSelecionado.getId()
                            );

                            mostrarInformacao(
                                    "Sucesso",
                                    "Estágio excluído com sucesso!"
                            );

                            limparCampos();
                            carregarEstagios();

                        } catch (BusinessException e) {

                            mostrarErro(
                                    "Não foi possível excluir",
                                    e.getMessage()
                            );

                        } catch (SQLException e) {

                            mostrarErro(
                                    "Erro ao excluir estágio",
                                    e.getMessage()
                            );
                        }
                    }
                });
    }

    private Estagio criarEstagioDosCampos() {

        Estagio estagio = new Estagio();

        estagio.setAluno(
                comboAluno.getValue()
        );

        estagio.setVaga(
                comboVaga.getValue()
        );

        estagio.setDataInicio(
                campoDataInicio.getValue()
        );

        estagio.setDataFim(
                campoDataFim.getValue()
        );

        estagio.setStatus(
                comboStatus.getValue()
        );

        return estagio;
    }

    private void preencherCampos(Estagio estagio) {

        estagioSelecionado = estagio;

        for (Aluno aluno : comboAluno.getItems()) {

            if (aluno.getId()
                    .equals(estagio.getAluno().getId())) {

                comboAluno.setValue(aluno);
                break;
            }
        }

        for (Vaga vaga : comboVaga.getItems()) {

            if (vaga.getId()
                    .equals(estagio.getVaga().getId())) {

                comboVaga.setValue(vaga);
                break;
            }
        }

        campoDataInicio.setValue(
                estagio.getDataInicio()
        );

        campoDataFim.setValue(
                estagio.getDataFim()
        );

        comboStatus.setValue(
                estagio.getStatus()
        );
    }

    @FXML
    private void limparCampos() {

        comboAluno.getSelectionModel()
                .clearSelection();

        comboVaga.getSelectionModel()
                .clearSelection();

        campoDataInicio.setValue(null);
        campoDataFim.setValue(null);

        comboStatus.getSelectionModel()
                .clearSelection();

        estagioSelecionado = null;

        tabelaEstagios.getSelectionModel()
                .clearSelection();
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

        FilteredList<Estagio> estagiosFiltrados =
                new FilteredList<>(
                        listaEstagios,
                        estagio -> true
                );

        campoBusca.textProperty().addListener(
                (observable, valorAntigo, valorNovo) -> {

                    estagiosFiltrados.setPredicate(estagio -> {

                        if (valorNovo == null ||
                                valorNovo.isBlank()) {
                            return true;
                        }

                        String busca =
                                valorNovo.toLowerCase().trim();

                        boolean aluno =
                                estagio.getAluno() != null &&
                                        estagio.getAluno().getNome() != null &&
                                        estagio.getAluno()
                                                .getNome()
                                                .toLowerCase()
                                                .contains(busca);

                        boolean vaga =
                                estagio.getVaga() != null &&
                                        estagio.getVaga().getTitulo() != null &&
                                        estagio.getVaga()
                                                .getTitulo()
                                                .toLowerCase()
                                                .contains(busca);

                        boolean empresa =
                                estagio.getVaga() != null &&
                                        estagio.getVaga().getEmpresa() != null &&
                                        estagio.getVaga()
                                                .getEmpresa()
                                                .getRazaoSocial() != null &&
                                        estagio.getVaga()
                                                .getEmpresa()
                                                .getRazaoSocial()
                                                .toLowerCase()
                                                .contains(busca);

                        boolean status =
                                estagio.getStatus() != null &&
                                        estagio.getStatus()
                                                .toLowerCase()
                                                .contains(busca);

                        return aluno ||
                                vaga ||
                                empresa ||
                                status;
                    });
                }
        );

        tabelaEstagios.setItems(
                estagiosFiltrados
        );
    }
}