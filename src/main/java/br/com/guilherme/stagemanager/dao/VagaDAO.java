package br.com.guilherme.stagemanager.dao;

import br.com.guilherme.stagemanager.model.Empresa;
import br.com.guilherme.stagemanager.model.Vaga;
import br.com.guilherme.stagemanager.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VagaDAO {

    public Vaga salvar(Vaga vaga) throws SQLException {

        String sql = """
                INSERT INTO vaga
                (titulo, descricao, bolsa, carga_horaria, empresa_id)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, vaga.getTitulo());
            statement.setString(2, vaga.getDescricao());
            statement.setBigDecimal(3, vaga.getBolsa());
            statement.setInt(4, vaga.getCargaHoraria());
            statement.setLong(5, vaga.getEmpresa().getId());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    vaga.setId(resultSet.getLong("id"));
                }
            }

            return vaga;
        }
    }

    public List<Vaga> listarTodos() throws SQLException {

        String sql = """
                SELECT
                    v.id,
                    v.titulo,
                    v.descricao,
                    v.bolsa,
                    v.carga_horaria,

                    e.id AS empresa_id,
                    e.razao_social,
                    e.cnpj,
                    e.email,
                    e.telefone,
                    e.endereco

                FROM vaga v
                INNER JOIN empresa e
                    ON v.empresa_id = e.id

                ORDER BY v.titulo
                """;

        List<Vaga> vagas = new ArrayList<>();

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {

                Empresa empresa = new Empresa(
                        resultSet.getLong("empresa_id"),
                        resultSet.getString("razao_social"),
                        resultSet.getString("cnpj"),
                        resultSet.getString("email"),
                        resultSet.getString("telefone"),
                        resultSet.getString("endereco")
                );

                Vaga vaga = new Vaga(
                        resultSet.getLong("id"),
                        resultSet.getString("titulo"),
                        resultSet.getString("descricao"),
                        resultSet.getBigDecimal("bolsa"),
                        resultSet.getInt("carga_horaria"),
                        empresa
                );

                vagas.add(vaga);
            }
        }

        return vagas;
    }

    public void atualizar(Vaga vaga) throws SQLException {

        String sql = """
                UPDATE vaga
                SET titulo = ?,
                    descricao = ?,
                    bolsa = ?,
                    carga_horaria = ?,
                    empresa_id = ?
                WHERE id = ?
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, vaga.getTitulo());
            statement.setString(2, vaga.getDescricao());
            statement.setBigDecimal(3, vaga.getBolsa());
            statement.setInt(4, vaga.getCargaHoraria());
            statement.setLong(5, vaga.getEmpresa().getId());
            statement.setLong(6, vaga.getId());

            statement.executeUpdate();
        }
    }

    public void excluir(Long id) throws SQLException {

        String sql = """
                DELETE FROM vaga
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