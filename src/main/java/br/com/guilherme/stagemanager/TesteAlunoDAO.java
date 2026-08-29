package br.com.guilherme.stagemanager;

import br.com.guilherme.stagemanager.dao.AlunoDAO;
import br.com.guilherme.stagemanager.model.Aluno;

import java.sql.SQLException;

public class TesteAlunoDAO {

    public static void main(String[] args) {

        AlunoDAO alunoDAO = new AlunoDAO();

        try {

            // Buscar
            Aluno aluno = alunoDAO.buscarPorId(1L);

            if (aluno == null) {
                System.out.println("Aluno não encontrado.");
                return;
            }

            System.out.println("Aluno encontrado:");
            System.out.println(aluno.getNome());

            // Atualizar
            aluno.setNome("Aluno Teste Atualizado");
            aluno.setSemestre(5);

            alunoDAO.atualizar(aluno);

            System.out.println("Aluno atualizado com sucesso.");

            // Buscar novamente
            Aluno atualizado = alunoDAO.buscarPorId(1L);

            System.out.println(
                    atualizado.getNome()
                            + " | "
                            + atualizado.getSemestre()
                            + "º semestre"
            );

        } catch (SQLException e) {

            System.err.println("Erro:");
            System.err.println(e.getMessage());
        }
    }
}