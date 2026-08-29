package br.com.guilherme.stagemanager.dao;

import br.com.guilherme.stagemanager.model.Aluno;
import br.com.guilherme.stagemanager.util.ConnectionFactory;

import java.util.ArrayList;
import java.util.List;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AlunoDAO {

    public Aluno salvar(Aluno aluno) throws SQLException {

        String sql = """
                INSERT INTO aluno
                (nome, cpf, email, telefone, curso, semestre)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, aluno.getNome());
            statement.setString(2, aluno.getCpf());
            statement.setString(3, aluno.getEmail());
            statement.setString(4, aluno.getTelefone());
            statement.setString(5, aluno.getCurso());
            statement.setInt(6, aluno.getSemestre());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    aluno.setId(resultSet.getLong("id"));
                }
            }

            return aluno;
        }
    }

    public List<Aluno> listarTodos() throws SQLException {

        String sql = """
            SELECT id, nome, cpf, email, telefone, curso, semestre
            FROM aluno
            ORDER BY nome
            """;

        List<Aluno> alunos = new ArrayList<>();

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {

                Aluno aluno = new Aluno(
                        resultSet.getLong("id"),
                        resultSet.getString("nome"),
                        resultSet.getString("cpf"),
                        resultSet.getString("email"),
                        resultSet.getString("telefone"),
                        resultSet.getString("curso"),
                        resultSet.getInt("semestre")
                );

                alunos.add(aluno);
            }
        }

        return alunos;
    }

    public Aluno buscarPorId(Long id) throws SQLException {

        String sql = """
            SELECT id, nome, cpf, email, telefone, curso, semestre
            FROM aluno
            WHERE id = ?
            """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return new Aluno(
                            resultSet.getLong("id"),
                            resultSet.getString("nome"),
                            resultSet.getString("cpf"),
                            resultSet.getString("email"),
                            resultSet.getString("telefone"),
                            resultSet.getString("curso"),
                            resultSet.getInt("semestre")
                    );
                }
            }
        }

        return null;
    }

    public void atualizar(Aluno aluno) throws SQLException {

        String sql = """
            UPDATE aluno
            SET nome = ?,
                cpf = ?,
                email = ?,
                telefone = ?,
                curso = ?,
                semestre = ?
            WHERE id = ?
            """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, aluno.getNome());
            statement.setString(2, aluno.getCpf());
            statement.setString(3, aluno.getEmail());
            statement.setString(4, aluno.getTelefone());
            statement.setString(5, aluno.getCurso());
            statement.setInt(6, aluno.getSemestre());
            statement.setLong(7, aluno.getId());

            statement.executeUpdate();
        }
    }

    public void excluir(Long id) throws SQLException {

        String sql = """
            DELETE FROM aluno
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