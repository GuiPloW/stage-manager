package br.com.guilherme.stagemanager.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class MainController {

    @FXML
    private StackPane conteudoPrincipal;

    @FXML
    private void abrirInicio() {
        carregarTela("/view/dashboard-view.fxml");
    }

    @FXML
    public void initialize() {
        abrirInicio();
    }

    @FXML
    private void abrirAlunos() {
        carregarTela("/view/aluno-view.fxml");
    }

    @FXML
    private void abrirEmpresas() {
        carregarTela("/view/empresa-view.fxml");
    }

    @FXML
    private void abrirVagas() {
        carregarTela("/view/vaga-view.fxml");
    }

    @FXML
    private void abrirEstagios() {
        carregarTela("/view/estagio-view.fxml");
    }

    @FXML
    private void abrirAvaliacoes() {
        carregarTela("/view/avaliacao-view.fxml");
    }

    private void carregarTela(String caminho) {

        try {

            FXMLLoader loader =
                    new FXMLLoader(
                            getClass().getResource(caminho)
                    );

            Parent tela = loader.load();

            conteudoPrincipal
                    .getChildren()
                    .setAll(tela);

        } catch (IOException e) {

            Alert alert =
                    new Alert(Alert.AlertType.ERROR);

            alert.setTitle("StageManager");
            alert.setHeaderText(
                    "Erro ao carregar tela"
            );

            alert.setContentText(
                    e.getMessage()
            );

            alert.showAndWait();
        }
    }

    private void mostrarEmDesenvolvimento(
            String modulo
    ) {

        Alert alert =
                new Alert(
                        Alert.AlertType.INFORMATION
                );

        alert.setTitle("StageManager");
        alert.setHeaderText(modulo);

        alert.setContentText(
                "Este módulo será implementado em breve."
        );

        alert.showAndWait();
    }
}