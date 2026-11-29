package persistencia;

import dados.Aluno;
import dados.IdiomaInteresse;
import dados.NivelCurso;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO JDBC para alunos e seus idiomas de interesse. */
public class AlunoDAO {
    public void salvar(Aluno aluno) {
        String sql = "INSERT INTO aluno(cpf,nome,data_nascimento,endereco,telefone,email) VALUES(?,?,?,?,?,?) "
                + "ON CONFLICT(cpf) DO UPDATE SET nome=EXCLUDED.nome,data_nascimento=EXCLUDED.data_nascimento,"
                + "endereco=EXCLUDED.endereco,telefone=EXCLUDED.telefone,email=EXCLUDED.email";
        try (Connection c = ConexaoFactory.abrir()) {
            c.setAutoCommit(false);
            try (PreparedStatement p = c.prepareStatement(sql)) {
                p.setString(1, aluno.getCpf()); p.setString(2, aluno.getNome());
                p.setDate(3, Date.valueOf(aluno.getDataNascimento())); p.setString(4, aluno.getEndereco());
                p.setString(5, aluno.getTelefone()); p.setString(6, aluno.getEmail()); p.executeUpdate();
            }
            try (PreparedStatement p = c.prepareStatement("DELETE FROM aluno_interesse WHERE aluno_cpf=?")) {
                p.setString(1, aluno.getCpf()); p.executeUpdate();
            }
            try (PreparedStatement p = c.prepareStatement("INSERT INTO aluno_interesse(aluno_cpf,idioma,nivel_conhecimento) VALUES(?,?,?)")) {
                for (IdiomaInteresse interesse : aluno.getInteresses()) {
                    p.setString(1, aluno.getCpf()); p.setString(2, interesse.getIdioma());
                    p.setString(3, interesse.getNivelConhecimento().name()); p.addBatch();
                }
                p.executeBatch();
            }
            c.commit();
        } catch (SQLException e) { throw new DaoException("Não foi possível salvar o aluno.", e); }
    }

    public List<Aluno> listar() {
        String sql = "SELECT cpf,nome,data_nascimento,endereco,telefone,email FROM aluno ORDER BY nome";
        List<Aluno> alunos = new ArrayList<>();
        try (Connection c = ConexaoFactory.abrir(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Aluno a = new Aluno(r.getString("nome"), r.getString("cpf"), r.getDate("data_nascimento").toLocalDate(),
                        r.getString("endereco"), r.getString("telefone"), r.getString("email"));
                try (PreparedStatement pi = c.prepareStatement("SELECT idioma,nivel_conhecimento FROM aluno_interesse WHERE aluno_cpf=? ORDER BY idioma")) {
                    pi.setString(1, a.getCpf());
                    try (ResultSet ri = pi.executeQuery()) {
                        while (ri.next()) a.adicionarInteresse(new IdiomaInteresse(ri.getString(1), NivelCurso.valueOf(ri.getString(2))));
                    }
                }
                alunos.add(a);
            }
            return alunos;
        } catch (SQLException e) { throw new DaoException("Não foi possível carregar os alunos.", e); }
    }

    public void excluir(String cpf) {
        try (Connection c = ConexaoFactory.abrir(); PreparedStatement p = c.prepareStatement("DELETE FROM aluno WHERE cpf=?")) {
            p.setString(1, cpf); p.executeUpdate();
        } catch (SQLException e) { throw new DaoException("Não foi possível excluir o aluno; verifique se há registros vinculados.", e); }
    }
}
