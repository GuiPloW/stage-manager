package br.com.guilherme.stagemanager.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class MainController {

    @FXML
    private StackPane conteudoPrincipal;

    @FXML
    private void abrirInicio() {

        VBox inicio = new VBox(10);

        inicio.setStyle(
                "-fx-alignment: center;"
        );

        Label titulo = new Label("StageManager");

        titulo.setStyle(
                "-fx-font-size: 32px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitulo =
                new Label("Sistema de Gestão de Estágios");

        Label mensagem =
                new Label("Selecione uma opção no menu lateral.");

        inicio.getChildren().addAll(
                titulo,
                subtitulo,
                mensagem
        );

        conteudoPrincipal
                .getChildren()
                .setAll(inicio);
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
        mostrarEmDesenvolvimento("Avaliações");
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