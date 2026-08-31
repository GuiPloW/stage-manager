package br.com.guilherme.stagemanager.dao;

import br.com.guilherme.stagemanager.util.ConnectionFactory;
import br.com.guilherme.stagemanager.model.EstagioResumo;

import java.util.ArrayList;
import java.util.List;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAO {

    private int contar(String tabela) throws SQLException {

        String sql = "SELECT COUNT(*) AS total FROM " + tabela;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            if (resultSet.next()) {
                return resultSet.getInt("total");
            }

            return 0;
        }
    }

    public int contarAlunos() throws SQLException {
        return contar("aluno");
    }

    public int contarEmpresas() throws SQLException {
        return contar("empresa");
    }

    public int contarVagasDisponiveis() throws SQLException {

        String sql = """
                SELECT COUNT(*) AS total
                FROM vaga v
                WHERE NOT EXISTS (
                    SELECT 1
                    FROM estagio e
                    WHERE e.vaga_id = v.id
                    AND e.status = 'ATIVO'
                )
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            if (resultSet.next()) {
                return resultSet.getInt("total");
            }

            return 0;
        }
    }

    public int contarEstagiosAtivos() throws SQLException {

        String sql = """
                SELECT COUNT(*) AS total
                FROM estagio
                WHERE status = 'ATIVO'
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            if (resultSet.next()) {
                return resultSet.getInt("total");
            }

            return 0;
        }
    }

    public double calcularMediaAvaliacoes() throws SQLException {

        String sql = """
                SELECT COALESCE(AVG(nota), 0) AS media
                FROM avaliacao
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            if (resultSet.next()) {
                return resultSet.getDouble("media");
            }

            return 0;
        }
    }

    public List<EstagioResumo> listarEstagiosRecentes() throws SQLException {

        String sql = """
            SELECT
                a.nome AS aluno,
                e.razao_social AS empresa,
                v.titulo AS vaga,
                es.status
            FROM estagio es
            INNER JOIN aluno a
                ON es.aluno_id = a.id
            INNER JOIN vaga v
                ON es.vaga_id = v.id
            INNER JOIN empresa e
                ON v.empresa_id = e.id
            ORDER BY es.data_inicio DESC
            LIMIT 5
            """;

        List<EstagioResumo> estagios = new ArrayList<>();

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {

                estagios.add(
                        new EstagioResumo(
                                resultSet.getString("aluno"),
                                resultSet.getString("empresa"),
                                resultSet.getString("vaga"),
                                resultSet.getString("status")
                        )
                );
            }
        }

        return estagios;
    }
}