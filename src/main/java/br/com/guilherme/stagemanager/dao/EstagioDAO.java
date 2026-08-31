package br.com.guilherme.stagemanager.dao;

import br.com.guilherme.stagemanager.model.Aluno;
import br.com.guilherme.stagemanager.model.Empresa;
import br.com.guilherme.stagemanager.model.Estagio;
import br.com.guilherme.stagemanager.model.Vaga;
import br.com.guilherme.stagemanager.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EstagioDAO {

    public Estagio salvar(Estagio estagio) throws SQLException {

        String sql = """
                INSERT INTO estagio
                (aluno_id, vaga_id, data_inicio, data_fim, status)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, estagio.getAluno().getId());
            statement.setLong(2, estagio.getVaga().getId());
            statement.setDate(
                    3,
                    java.sql.Date.valueOf(estagio.getDataInicio())
            );

            if (estagio.getDataFim() != null) {
                statement.setDate(
                        4,
                        java.sql.Date.valueOf(estagio.getDataFim())
                );
            } else {
                statement.setNull(
                        4,
                        java.sql.Types.DATE
                );
            }

            statement.setString(
                    5,
                    estagio.getStatus()
            );

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    estagio.setId(
                            resultSet.getLong("id")
                    );
                }
            }

            return estagio;
        }
    }

    public List<Estagio> listarTodos() throws SQLException {

        String sql = """
                SELECT
                    es.id,
                    es.data_inicio,
                    es.data_fim,
                    es.status,

                    a.id AS aluno_id,
                    a.nome AS aluno_nome,
                    a.cpf,
                    a.email AS aluno_email,
                    a.telefone AS aluno_telefone,
                    a.curso,
                    a.semestre,

                    v.id AS vaga_id,
                    v.titulo,
                    v.descricao,
                    v.bolsa,
                    v.carga_horaria,

                    e.id AS empresa_id,
                    e.razao_social,
                    e.cnpj,
                    e.email AS empresa_email,
                    e.telefone AS empresa_telefone,
                    e.endereco

                FROM estagio es

                INNER JOIN aluno a
                    ON es.aluno_id = a.id

                INNER JOIN vaga v
                    ON es.vaga_id = v.id

                INNER JOIN empresa e
                    ON v.empresa_id = e.id

                ORDER BY es.data_inicio DESC
                """;

        List<Estagio> estagios = new ArrayList<>();

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {

                Aluno aluno = new Aluno(
                        resultSet.getLong("aluno_id"),
                        resultSet.getString("aluno_nome"),
                        resultSet.getString("cpf"),
                        resultSet.getString("aluno_email"),
                        resultSet.getString("aluno_telefone"),
                        resultSet.getString("curso"),
                        resultSet.getInt("semestre")
                );

                Empresa empresa = new Empresa(
                        resultSet.getLong("empresa_id"),
                        resultSet.getString("razao_social"),
                        resultSet.getString("cnpj"),
                        resultSet.getString("empresa_email"),
                        resultSet.getString("empresa_telefone"),
                        resultSet.getString("endereco")
                );

                Vaga vaga = new Vaga(
                        resultSet.getLong("vaga_id"),
                        resultSet.getString("titulo"),
                        resultSet.getString("descricao"),
                        resultSet.getBigDecimal("bolsa"),
                        resultSet.getInt("carga_horaria"),
                        empresa
                );

                Estagio estagio = new Estagio(
                        resultSet.getLong("id"),
                        aluno,
                        vaga,
                        resultSet.getDate("data_inicio").toLocalDate(),
                        resultSet.getDate("data_fim") != null
                                ? resultSet.getDate("data_fim").toLocalDate()
                                : null,
                        resultSet.getString("status")
                );

                estagios.add(estagio);
            }
        }

        return estagios;
    }

    public void atualizar(Estagio estagio) throws SQLException {

        String sql = """
                UPDATE estagio
                SET aluno_id = ?,
                    vaga_id = ?,
                    data_inicio = ?,
                    data_fim = ?,
                    status = ?
                WHERE id = ?
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(
                    1,
                    estagio.getAluno().getId()
            );

            statement.setLong(
                    2,
                    estagio.getVaga().getId()
            );

            statement.setDate(
                    3,
                    java.sql.Date.valueOf(estagio.getDataInicio())
            );

            if (estagio.getDataFim() != null) {

                statement.setDate(
                        4,
                        java.sql.Date.valueOf(estagio.getDataFim())
                );

            } else {

                statement.setNull(
                        4,
                        java.sql.Types.DATE
                );
            }

            statement.setString(
                    5,
                    estagio.getStatus()
            );

            statement.setLong(
                    6,
                    estagio.getId()
            );

            statement.executeUpdate();
        }
    }

    public void excluir(Long id) throws SQLException {

        String sql = """
                DELETE FROM estagio
                WHERE id = ?
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            statement.executeUpdate();
        }
    }
}