package br.com.guilherme.stagemanager.dao;

import br.com.guilherme.stagemanager.model.*;
import br.com.guilherme.stagemanager.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AvaliacaoDAO {

    public Avaliacao salvar(Avaliacao avaliacao) throws SQLException {

        String sql = """
                INSERT INTO avaliacao
                (estagio_id, nota, observacao, data_avaliacao)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(
                    1,
                    avaliacao.getEstagio().getId()
            );

            statement.setBigDecimal(
                    2,
                    avaliacao.getNota()
            );

            statement.setString(
                    3,
                    avaliacao.getObservacao()
            );

            statement.setDate(
                    4,
                    java.sql.Date.valueOf(
                            avaliacao.getDataAvaliacao()
                    )
            );

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    avaliacao.setId(
                            resultSet.getLong("id")
                    );
                }
            }

            return avaliacao;
        }
    }

    public List<Avaliacao> listarTodos() throws SQLException {

        String sql = """
                SELECT
                    av.id AS avaliacao_id,
                    av.nota,
                    av.observacao,
                    av.data_avaliacao,

                    es.id AS estagio_id,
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

                FROM avaliacao av

                INNER JOIN estagio es
                    ON av.estagio_id = es.id

                INNER JOIN aluno a
                    ON es.aluno_id = a.id

                INNER JOIN vaga v
                    ON es.vaga_id = v.id

                INNER JOIN empresa e
                    ON v.empresa_id = e.id

                ORDER BY av.data_avaliacao DESC
                """;

        List<Avaliacao> avaliacoes = new ArrayList<>();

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
                        resultSet.getLong("estagio_id"),
                        aluno,
                        vaga,
                        resultSet.getDate("data_inicio").toLocalDate(),
                        resultSet.getDate("data_fim") != null
                                ? resultSet.getDate("data_fim").toLocalDate()
                                : null,
                        resultSet.getString("status")
                );

                Avaliacao avaliacao = new Avaliacao(
                        resultSet.getLong("avaliacao_id"),
                        estagio,
                        resultSet.getBigDecimal("nota"),
                        resultSet.getString("observacao"),
                        resultSet.getDate("data_avaliacao").toLocalDate()
                );

                avaliacoes.add(avaliacao);
            }
        }

        return avaliacoes;
    }

    public void atualizar(Avaliacao avaliacao) throws SQLException {

        String sql = """
                UPDATE avaliacao
                SET estagio_id = ?,
                    nota = ?,
                    observacao = ?,
                    data_avaliacao = ?
                WHERE id = ?
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(
                    1,
                    avaliacao.getEstagio().getId()
            );

            statement.setBigDecimal(
                    2,
                    avaliacao.getNota()
            );

            statement.setString(
                    3,
                    avaliacao.getObservacao()
            );

            statement.setDate(
                    4,
                    java.sql.Date.valueOf(
                            avaliacao.getDataAvaliacao()
                    )
            );

            statement.setLong(
                    5,
                    avaliacao.getId()
            );

            statement.executeUpdate();
        }
    }

    public void excluir(Long id) throws SQLException {

        String sql = """
                DELETE FROM avaliacao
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