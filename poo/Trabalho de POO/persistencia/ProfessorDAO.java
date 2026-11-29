package persistencia;

import dados.IdiomaProfissional;
import dados.NivelCurso;
import dados.Professor;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO JDBC para professores e qualificações por idioma. */
public class ProfessorDAO {
    public void salvar(Professor professor) {
        String sql = "INSERT INTO professor(cpf,nome,telefone,email,data_contratacao,formacao_academica) VALUES(?,?,?,?,?,?) "
                + "ON CONFLICT(cpf) DO UPDATE SET nome=EXCLUDED.nome,telefone=EXCLUDED.telefone,email=EXCLUDED.email,"
                + "data_contratacao=EXCLUDED.data_contratacao,formacao_academica=EXCLUDED.formacao_academica";
        try (Connection c = ConexaoFactory.abrir()) {
            c.setAutoCommit(false);
            try (PreparedStatement p = c.prepareStatement(sql)) {
                p.setString(1, professor.getCpf()); p.setString(2, professor.getNome()); p.setString(3, professor.getTelefone());
                p.setString(4, professor.getEmail()); p.setDate(5, Date.valueOf(professor.getDataContratacao()));
                p.setString(6, professor.getFormacaoAcademica()); p.executeUpdate();
            }
            try (PreparedStatement p = c.prepareStatement("DELETE FROM professor_qualificacao WHERE professor_cpf=?")) {
                p.setString(1, professor.getCpf()); p.executeUpdate();
            }
            try (PreparedStatement p = c.prepareStatement("INSERT INTO professor_qualificacao(professor_cpf,idioma,nivel_proficiencia) VALUES(?,?,?)")) {
                for (IdiomaProfissional q : professor.getQualificacoes()) {
                    p.setString(1, professor.getCpf()); p.setString(2, q.getIdioma());
                    p.setString(3, q.getNivelProficiencia().name()); p.addBatch();
                }
                p.executeBatch();
            }
            c.commit();
        } catch (SQLException e) { throw new DaoException("Não foi possível salvar o professor.", e); }
    }

    public List<Professor> listar() {
        List<Professor> professores = new ArrayList<>();
        String sql = "SELECT cpf,nome,telefone,email,data_contratacao,formacao_academica FROM professor ORDER BY nome";
        try (Connection c = ConexaoFactory.abrir(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Professor professor = new Professor(r.getString("nome"), r.getString("cpf"), r.getString("telefone"),
                        r.getString("email"), r.getDate("data_contratacao").toLocalDate(), r.getString("formacao_academica"));
                try (PreparedStatement pq = c.prepareStatement("SELECT idioma,nivel_proficiencia FROM professor_qualificacao WHERE professor_cpf=? ORDER BY idioma")) {
                    pq.setString(1, professor.getCpf());
                    try (ResultSet rq = pq.executeQuery()) {
                        while (rq.next()) professor.adicionarQualificacao(new IdiomaProfissional(rq.getString(1), NivelCurso.valueOf(rq.getString(2))));
                    }
                }
                professores.add(professor);
            }
            return professores;
        } catch (SQLException e) { throw new DaoException("Não foi possível carregar os professores.", e); }
    }

    public void excluir(String cpf) {
        try (Connection c = ConexaoFactory.abrir(); PreparedStatement p = c.prepareStatement("DELETE FROM professor WHERE cpf=?")) {
            p.setString(1, cpf); p.executeUpdate();
        } catch (SQLException e) { throw new DaoException("Não foi possível excluir o professor; verifique se há registros vinculados.", e); }
    }
}
