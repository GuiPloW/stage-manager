package br.com.guilherme.stagemanager.controller;

import br.com.guilherme.stagemanager.dao.DashboardDAO;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

import br.com.guilherme.stagemanager.model.EstagioResumo;
import javafx.collections.FXCollections;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

public class DashboardController {

    @FXML
    private Label totalAlunos;

    @FXML
    private Label totalEmpresas;

    @FXML
    private Label vagasDisponiveis;

    @FXML
    private Label estagiosAtivos;

    @FXML
    private Label mediaAvaliacoes;

    @FXML
    private TableView<EstagioResumo> tabelaEstagiosRecentes;

    @FXML
    private TableColumn<EstagioResumo, String> colAluno;

    @FXML
    private TableColumn<EstagioResumo, String> colEmpresa;

    @FXML
    private TableColumn<EstagioResumo, String> colVaga;

    @FXML
    private TableColumn<EstagioResumo, String> colStatus;

    private final DashboardDAO dashboardDAO =
            new DashboardDAO();

    @FXML
    public void initialize() {

        tabelaEstagiosRecentes.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        configurarTabela();
        carregarIndicadores();
        carregarEstagiosRecentes();
    }

    private void carregarIndicadores() {

        try {

            totalAlunos.setText(
                    String.valueOf(dashboardDAO.contarAlunos())
            );

            totalEmpresas.setText(
                    String.valueOf(dashboardDAO.contarEmpresas())
            );

            vagasDisponiveis.setText(
                    String.valueOf(
                            dashboardDAO.contarVagasDisponiveis()
                    )
            );

            estagiosAtivos.setText(
                    String.valueOf(
                            dashboardDAO.contarEstagiosAtivos()
                    )
            );

            mediaAvaliacoes.setText(
                    String.format(
                            "%.1f",
                            dashboardDAO.calcularMediaAvaliacoes()
                    )
            );

        } catch (SQLException e) {

            Alert alert =
                    new Alert(Alert.AlertType.ERROR);

            alert.setTitle("StageManager");
            alert.setHeaderText(
                    "Erro ao carregar dashboard"
            );

            alert.setContentText(
                    e.getMessage()
            );

            alert.showAndWait();
        }
    }

    private void configurarTabela() {

        colAluno.setCellValueFactory(
                new PropertyValueFactory<>("aluno")
        );

        colEmpresa.setCellValueFactory(
                new PropertyValueFactory<>("empresa")
        );

        colVaga.setCellValueFactory(
                new PropertyValueFactory<>("vaga")
        );

        colStatus.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );
    }

    private void carregarEstagiosRecentes() {

        try {

            tabelaEstagiosRecentes.setItems(
                    FXCollections.observableArrayList(
                            dashboardDAO.listarEstagiosRecentes()
                    )
            );

        } catch (SQLException e) {

            Alert alert = new Alert(
                    Alert.AlertType.ERROR
            );

            alert.setTitle("StageManager");
            alert.setHeaderText(
                    "Erro ao carregar estágios recentes"
            );

            alert.setContentText(
                    e.getMessage()
            );

            alert.showAndWait();
        }
    }
}