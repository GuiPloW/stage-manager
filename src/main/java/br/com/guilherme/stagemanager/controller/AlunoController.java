package br.com.guilherme.stagemanager.controller;

import br.com.guilherme.stagemanager.exception.BusinessException;
import br.com.guilherme.stagemanager.model.Aluno;
import br.com.guilherme.stagemanager.service.AlunoService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.List;

public class AlunoController {

    @FXML
    private TextField campoNome;

    @FXML
    private TextField campoCpf;

    @FXML
    private TextField campoEmail;

    @FXML
    private TextField campoTelefone;

    @FXML
    private TextField campoCurso;

    @FXML
    private TextField campoSemestre;

    @FXML
    private TableView<Aluno> tabelaAlunos;

    @FXML
    private TableColumn<Aluno, Long> colId;

    @FXML
    private TableColumn<Aluno, String> colNome;

    @FXML
    private TableColumn<Aluno, String> colCpf;

    @FXML
    private TableColumn<Aluno, String> colCurso;

    @FXML
    private TableColumn<Aluno, Integer> colSemestre;

    @FXML
    private TextField campoBusca;

    private final ObservableList<Aluno> listaAlunos =
            FXCollections.observableArrayList();

    private final AlunoService alunoService = new AlunoService();

    private Aluno alunoSelecionado;

    @FXML
    public void initialize() {

        configurarTabela();

        configurarBusca();

        carregarAlunos();

        tabelaAlunos.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabelaAlunos.setPlaceholder(
                new Label("Nenhum aluno cadastrado.")
        );

        tabelaAlunos.getSelectionModel()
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

        colNome.setCellValueFactory(
                new PropertyValueFactory<>("nome")
        );

        colCpf.setCellValueFactory(
                new PropertyValueFactory<>("cpf")
        );

        colCurso.setCellValueFactory(
                new PropertyValueFactory<>("curso")
        );

        colSemestre.setCellValueFactory(
                new PropertyValueFactory<>("semestre")
        );
    }

    private void carregarAlunos() {

        try {

            listaAlunos.setAll(
                    alunoService.listarTodos()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao carregar alunos",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void salvarAluno() {

        try {

            Aluno aluno = new Aluno();

            aluno.setNome(campoNome.getText());
            aluno.setCpf(campoCpf.getText());
            aluno.setEmail(campoEmail.getText());
            aluno.setTelefone(campoTelefone.getText());
            aluno.setCurso(campoCurso.getText());

            try {
                aluno.setSemestre(
                        Integer.parseInt(campoSemestre.getText())
                );
            } catch (BusinessException e) {

                mostrarErro(
                        "Não foi possível cadastrar",
                        e.getMessage()
                );


                return;
            }

            alunoService.salvar(aluno);

            mostrarInformacao(
                    "Sucesso",
                    "Aluno cadastrado com sucesso!"
            );

            limparCampos();
            carregarAlunos();

        } catch (IllegalArgumentException e) {

            mostrarErro(
                    "Dados inválidos",
                    e.getMessage()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao cadastrar aluno",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void atualizarAluno() {

        if (alunoSelecionado == null) {

            mostrarErro(
                    "Nenhum aluno selecionado",
                    "Selecione um aluno na tabela."
            );

            return;
        }

        try {

            alunoSelecionado.setNome(campoNome.getText());
            alunoSelecionado.setCpf(campoCpf.getText());
            alunoSelecionado.setEmail(campoEmail.getText());
            alunoSelecionado.setTelefone(campoTelefone.getText());
            alunoSelecionado.setCurso(campoCurso.getText());

            try {

                alunoSelecionado.setSemestre(
                        Integer.parseInt(campoSemestre.getText())
                );

            } catch (NumberFormatException e) {

                mostrarErro(
                        "Dados inválidos",
                        "O semestre deve ser um número inteiro."
                );

                return;
            }

            alunoService.atualizar(alunoSelecionado);

            mostrarInformacao(
                    "Sucesso",
                    "Aluno atualizado com sucesso!"
            );

            limparCampos();
            carregarAlunos();

        } catch (IllegalArgumentException e) {

            mostrarErro(
                    "Dados inválidos",
                    e.getMessage()
            );

        } catch (SQLException e) {

            mostrarErro(
                    "Erro ao atualizar aluno",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void excluirAluno() {

        if (alunoSelecionado == null) {

            mostrarErro(
                    "Nenhum aluno selecionado",
                    "Selecione um aluno na tabela."
            );

            return;
        }

        Alert confirmacao =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle("StageManager");
        confirmacao.setHeaderText("Excluir aluno");

        confirmacao.setContentText(
                "Deseja realmente excluir "
                        + alunoSelecionado.getNome()
                        + "?"
        );

        confirmacao.showAndWait().ifPresent(resposta -> {

            if (resposta == ButtonType.OK) {

                try {

                    alunoService.excluir(
                            alunoSelecionado.getId()
                    );

                    mostrarInformacao(
                            "Sucesso",
                            "Aluno excluído com sucesso!"
                    );

                    limparCampos();
                    carregarAlunos();

                } catch (BusinessException e) {

                    mostrarErro(
                            "Não foi possível excluir",
                            e.getMessage()
                    );

                } catch (SQLException e) {

                    mostrarErro(
                            "Erro ao excluir aluno",
                            e.getMessage()
                    );
                }
            }
        });
    }

    private void preencherCampos(Aluno aluno) {

        alunoSelecionado = aluno;

        campoNome.setText(aluno.getNome());
        campoCpf.setText(aluno.getCpf());
        campoEmail.setText(aluno.getEmail());
        campoTelefone.setText(aluno.getTelefone());
        campoCurso.setText(aluno.getCurso());

        campoSemestre.setText(
                String.valueOf(aluno.getSemestre())
        );
    }

    @FXML
    private void limparCampos() {

        campoNome.clear();
        campoCpf.clear();
        campoEmail.clear();
        campoTelefone.clear();
        campoCurso.clear();
        campoSemestre.clear();

        alunoSelecionado = null;

        tabelaAlunos
                .getSelectionModel()
                .clearSelection();

        campoNome.requestFocus();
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

        FilteredList<Aluno> alunosFiltrados =
                new FilteredList<>(listaAlunos, aluno -> true);

        campoBusca.textProperty().addListener(
                (observable, valorAntigo, valorNovo) -> {

                    alunosFiltrados.setPredicate(aluno -> {

                        if (valorNovo == null ||
                                valorNovo.isBlank()) {
                            return true;
                        }

                        String busca =
                                valorNovo.toLowerCase().trim();

                        boolean nome =
                                aluno.getNome() != null &&
                                        aluno.getNome()
                                                .toLowerCase()
                                                .contains(busca);

                        boolean cpf =
                                aluno.getCpf() != null &&
                                        aluno.getCpf()
                                                .toLowerCase()
                                                .contains(busca);

                        boolean curso =
                                aluno.getCurso() != null &&
                                        aluno.getCurso()
                                                .toLowerCase()
                                                .contains(busca);

                        return nome || cpf || curso;
                    });
                }
        );

        tabelaAlunos.setItems(alunosFiltrados);
    }
}