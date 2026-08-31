package br.com.guilherme.stagemanager.dao;

import br.com.guilherme.stagemanager.model.Empresa;
import br.com.guilherme.stagemanager.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmpresaDAO {

    public Empresa salvar(Empresa empresa) throws SQLException {

        String sql = """
                INSERT INTO empresa
                (razao_social, cnpj, email, telefone, endereco)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, empresa.getRazaoSocial());
            statement.setString(2, empresa.getCnpj());
            statement.setString(3, empresa.getEmail());
            statement.setString(4, empresa.getTelefone());
            statement.setString(5, empresa.getEndereco());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    empresa.setId(resultSet.getLong("id"));
                }
            }

            return empresa;
        }
    }

    public List<Empresa> listarTodos() throws SQLException {

        String sql = """
                SELECT id, razao_social, cnpj, email, telefone, endereco
                FROM empresa
                ORDER BY razao_social
                """;

        List<Empresa> empresas = new ArrayList<>();

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {

                Empresa empresa = new Empresa(
                        resultSet.getLong("id"),
                        resultSet.getString("razao_social"),
                        resultSet.getString("cnpj"),
                        resultSet.getString("email"),
                        resultSet.getString("telefone"),
                        resultSet.getString("endereco")
                );

                empresas.add(empresa);
            }
        }

        return empresas;
    }

    public Empresa buscarPorId(Long id) throws SQLException {

        String sql = """
                SELECT id, razao_social, cnpj, email, telefone, endereco
                FROM empresa
                WHERE id = ?
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    return new Empresa(
                            resultSet.getLong("id"),
                            resultSet.getString("razao_social"),
                            resultSet.getString("cnpj"),
                            resultSet.getString("email"),
                            resultSet.getString("telefone"),
                            resultSet.getString("endereco")
                    );
                }
            }
        }

        return null;
    }

    public void atualizar(Empresa empresa) throws SQLException {

        String sql = """
                UPDATE empresa
                SET razao_social = ?,
                    cnpj = ?,
                    email = ?,
                    telefone = ?,
                    endereco = ?
                WHERE id = ?
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, empresa.getRazaoSocial());
            statement.setString(2, empresa.getCnpj());
            statement.setString(3, empresa.getEmail());
            statement.setString(4, empresa.getTelefone());
            statement.setString(5, empresa.getEndereco());
            statement.setLong(6, empresa.getId());

            statement.executeUpdate();
        }
    }

    public void excluir(Long id) throws SQLException {

        String sql = """
                DELETE FROM empresa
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