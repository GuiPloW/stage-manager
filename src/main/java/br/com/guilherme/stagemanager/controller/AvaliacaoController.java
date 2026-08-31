package br.com.guilherme.stagemanager.controller;

import br.com.guilherme.stagemanager.model.Avaliacao;
import br.com.guilherme.stagemanager.model.Estagio;
import br.com.guilherme.stagemanager.service.AvaliacaoService;
import br.com.guilherme.stagemanager.service.EstagioService;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AvaliacaoController {

    @FXML
    private ComboBox<Estagio> comboEstagio;

    @FXML
    private TextField campoNota;

    @FXML
    private DatePicker campoDataAvaliacao;

    @FXML
    private TextArea campoObservacao;

    @FXML
    private TableView<Avaliacao> tabelaAvaliacoes;

    @FXML
    private TableColumn<Avaliacao, Long> colId;

    @FXML
    private TableColumn<Avaliacao, String> colAluno;

    @FXML
    private TableColumn<Avaliacao, String> colVaga;

    @FXML
    private TableColumn<Avaliacao, String> colEmpresa;

    @FXML
    private TableColumn<Avaliacao, BigDecimal> colNota;

    @FXML
    private TableColumn<Avaliacao, LocalDate> colData;

    @FXML
    private TextField campoBusca;

    private final ObservableList<Avaliacao> listaAvaliacoes =
            FXCollections.observableArrayList();

    private final AvaliacaoService avaliacaoService =
            new AvaliacaoService();

    private final EstagioService estagioService =
            new EstagioService();

    private Avaliacao avaliacaoSelecionada;

    @FXML
    public void initialize() {

        configurarTabela();
        carregarEstagios();

        configurarBusca();
        carregarAvaliacoes();

        tabelaAvaliacoes.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabelaAvaliacoes.setPlaceholder(
                new Label("Nenhuma avaliação cadastrada.")
        );

        tabelaAvaliacoes.getSelectionModel()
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
                                .getEstagio()
                                .getAluno()
                                .getNome()
                )
        );

        colVaga.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue()
                                .getEstagio()
                                .getVaga()
                                .getTitulo()
                )
        );

        colEmpresa.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue()
                                .getEstagio()
                                .getVaga()
                                .getEmpresa()
                                .getRazaoSocial()
                )
        );

        colNota.setCellValueFactory(
                new PropertyValueFactory<>("nota")
        );

        colData.setCellValueFactory(
                cellData -> new SimpleObjectProperty<>(
                        cellData.getValue()
                                .getDataAvaliacao()
                )
        );
    }

    private void carregarEstagios() {

        try {

            List<Estagio> estagios =
                    estagioService.listarTodos();

            comboEstagio.setItems(
                    FXCollections.observableArrayList(estagios)
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao carregar estágios",
                    e.getMessage()
            );
        }
    }

    private void carregarAvaliacoes() {

        try {

            listaAvaliacoes.setAll(
                    avaliacaoService.listarTodos()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao carregar avaliações",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void salvarAvaliacao() {

        try {

            Avaliacao avaliacao =
                    criarAvaliacaoDosCampos();

            avaliacaoService.salvar(avaliacao);

            mostrarInformacao(
                    "Sucesso",
                    "Avaliação cadastrada com sucesso!"
            );

            limparCampos();
            carregarAvaliacoes();

        } catch (IllegalArgumentException e) {

            mostrarErro(
                    "Dados inválidos",
                    e.getMessage()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao cadastrar avaliação",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void atualizarAvaliacao() {

        if (avaliacaoSelecionada == null) {

            mostrarErro(
                    "Nenhuma avaliação selecionada",
                    "Selecione uma avaliação na tabela."
            );

            return;
        }

        try {

            Avaliacao dados =
                    criarAvaliacaoDosCampos();

            avaliacaoSelecionada.setEstagio(
                    dados.getEstagio()
            );

            avaliacaoSelecionada.setNota(
                    dados.getNota()
            );

            avaliacaoSelecionada.setObservacao(
                    dados.getObservacao()
            );

            avaliacaoSelecionada.setDataAvaliacao(
                    dados.getDataAvaliacao()
            );

            avaliacaoService.atualizar(
                    avaliacaoSelecionada
            );

            mostrarInformacao(
                    "Sucesso",
                    "Avaliação atualizada com sucesso!"
            );

            limparCampos();
            carregarAvaliacoes();

        } catch (IllegalArgumentException e) {

            mostrarErro(
                    "Dados inválidos",
                    e.getMessage()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao atualizar avaliação",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void excluirAvaliacao() {

        if (avaliacaoSelecionada == null) {

            mostrarErro(
                    "Nenhuma avaliação selecionada",
                    "Selecione uma avaliação na tabela."
            );

            return;
        }

        Alert confirmacao =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle("StageManager");
        confirmacao.setHeaderText("Excluir avaliação");

        confirmacao.setContentText(
                "Deseja realmente excluir a avaliação de "
                        + avaliacaoSelecionada
                        .getEstagio()
                        .getAluno()
                        .getNome()
                        + "?"
        );

        confirmacao.showAndWait()
                .ifPresent(resposta -> {

                    if (resposta == ButtonType.OK) {

                        try {

                            avaliacaoService.excluir(
                                    avaliacaoSelecionada.getId()
                            );

                            mostrarInformacao(
                                    "Sucesso",
                                    "Avaliação excluída com sucesso!"
                            );

                            limparCampos();
                            carregarAvaliacoes();

                        } catch (SQLException e) {

                            mostrarErro(
                                    "Erro ao excluir avaliação",
                                    e.getMessage()
                            );
                        }
                    }
                });
    }

    private Avaliacao criarAvaliacaoDosCampos() {

        BigDecimal nota;

        try {

            nota = new BigDecimal(
                    campoNota.getText()
                            .replace(",", ".")
            );

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Nota deve ser um valor numérico."
            );
        }

        Avaliacao avaliacao = new Avaliacao();

        avaliacao.setEstagio(
                comboEstagio.getValue()
        );

        avaliacao.setNota(
                nota
        );

        avaliacao.setObservacao(
                campoObservacao.getText()
        );

        avaliacao.setDataAvaliacao(
                campoDataAvaliacao.getValue()
        );

        return avaliacao;
    }

    private void preencherCampos(
            Avaliacao avaliacao
    ) {

        avaliacaoSelecionada = avaliacao;

        for (Estagio estagio : comboEstagio.getItems()) {

            if (estagio.getId()
                    .equals(
                            avaliacao
                                    .getEstagio()
                                    .getId()
                    )) {

                comboEstagio.setValue(estagio);
                break;
            }
        }

        campoNota.setText(
                avaliacao.getNota().toString()
        );

        campoObservacao.setText(
                avaliacao.getObservacao()
        );

        campoDataAvaliacao.setValue(
                avaliacao.getDataAvaliacao()
        );
    }

    @FXML
    private void limparCampos() {

        comboEstagio.getSelectionModel()
                .clearSelection();

        campoNota.clear();
        campoObservacao.clear();
        campoDataAvaliacao.setValue(null);

        avaliacaoSelecionada = null;

        tabelaAvaliacoes
                .getSelectionModel()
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

        FilteredList<Avaliacao> avaliacoesFiltradas =
                new FilteredList<>(
                        listaAvaliacoes,
                        avaliacao -> true
                );

        campoBusca.textProperty().addListener(
                (observable, valorAntigo, valorNovo) -> {

                    avaliacoesFiltradas.setPredicate(avaliacao -> {

                        if (valorNovo == null ||
                                valorNovo.isBlank()) {
                            return true;
                        }

                        String busca =
                                valorNovo.toLowerCase().trim();

                        boolean aluno =
                                avaliacao.getEstagio() != null &&
                                        avaliacao.getEstagio().getAluno() != null &&
                                        avaliacao.getEstagio()
                                                .getAluno()
                                                .getNome() != null &&
                                        avaliacao.getEstagio()
                                                .getAluno()
                                                .getNome()
                                                .toLowerCase()
                                                .contains(busca);

                        boolean vaga =
                                avaliacao.getEstagio() != null &&
                                        avaliacao.getEstagio().getVaga() != null &&
                                        avaliacao.getEstagio()
                                                .getVaga()
                                                .getTitulo() != null &&
                                        avaliacao.getEstagio()
                                                .getVaga()
                                                .getTitulo()
                                                .toLowerCase()
                                                .contains(busca);

                        boolean empresa =
                                avaliacao.getEstagio() != null &&
                                        avaliacao.getEstagio().getVaga() != null &&
                                        avaliacao.getEstagio()
                                                .getVaga()
                                                .getEmpresa() != null &&
                                        avaliacao.getEstagio()
                                                .getVaga()
                                                .getEmpresa()
                                                .getRazaoSocial() != null &&
                                        avaliacao.getEstagio()
                                                .getVaga()
                                                .getEmpresa()
                                                .getRazaoSocial()
                                                .toLowerCase()
                                                .contains(busca);

                        boolean nota =
                                avaliacao.getNota() != null &&
                                        avaliacao.getNota()
                                                .toString()
                                                .contains(busca);

                        return aluno ||
                                vaga ||
                                empresa ||
                                nota;
                    });
                }
        );

        tabelaAvaliacoes.setItems(
                avaliacoesFiltradas
        );
    }
}