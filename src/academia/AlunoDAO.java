package academia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AlunoDAO {

    public void incluir(Aluno aluno) throws SQLException {
        String sql = "INSERT INTO aluno (nome, idade, peso, altura, objetivo) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, aluno.getNome());
            ps.setInt(2, aluno.getIdade());
            ps.setFloat(3, aluno.getPeso());
            ps.setFloat(4, aluno.getAltura());
            ps.setString(5, aluno.getObjetivo());
            ps.executeUpdate();
        }
    }
}
