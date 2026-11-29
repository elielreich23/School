package persistencia;

import dados.Curso;
import dados.Modulo;
import dados.NivelCurso;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** DAO JDBC para cursos, módulos e pré-requisitos. */
public class CursoDAO {
    public void salvar(Curso curso) {
        String sqlCurso = "INSERT INTO curso(codigo,idioma,nivel,carga_horaria_total,descricao_conteudo,materiais_necessarios) VALUES(?,?,?,?,?,?) "
                + "ON CONFLICT(codigo) DO UPDATE SET idioma=EXCLUDED.idioma,nivel=EXCLUDED.nivel,"
                + "carga_horaria_total=EXCLUDED.carga_horaria_total,descricao_conteudo=EXCLUDED.descricao_conteudo,"
                + "materiais_necessarios=EXCLUDED.materiais_necessarios";
        try (Connection c = ConexaoFactory.abrir()) {
            c.setAutoCommit(false);
            try (PreparedStatement p = c.prepareStatement(sqlCurso)) {
                p.setString(1, curso.getCodigo()); p.setString(2, curso.getIdioma()); p.setString(3, curso.getNivel().name());
                p.setInt(4, curso.getCargaHorariaTotal()); p.setString(5, curso.getDescricaoConteudo());
                p.setString(6, curso.getMateriaisNecessarios()); p.executeUpdate();
            }
            Map<Integer, Long> ids = new HashMap<>();
            String sqlModulo = "INSERT INTO modulo(curso_codigo,numero,nome,carga_horaria,horario_aprendizagem) VALUES(?,?,?,?,?) "
                    + "ON CONFLICT(curso_codigo,numero) DO UPDATE SET nome=EXCLUDED.nome,carga_horaria=EXCLUDED.carga_horaria,"
                    + "horario_aprendizagem=EXCLUDED.horario_aprendizagem RETURNING id";
            try (PreparedStatement p = c.prepareStatement(sqlModulo)) {
                for (Modulo m : curso.getModulos()) {
                    p.setString(1, curso.getCodigo()); p.setInt(2, m.getNumero()); p.setString(3, m.getNome());
                    p.setInt(4, m.getCargaHoraria()); p.setString(5, m.getHorarioAprendizagem());
                    try (ResultSet r = p.executeQuery()) { r.next(); ids.put(m.getNumero(), r.getLong(1)); }
                }
            }
            try (PreparedStatement delete = c.prepareStatement("DELETE FROM modulo_prerequisito WHERE modulo_id=?");
                 PreparedStatement insert = c.prepareStatement("INSERT INTO modulo_prerequisito(modulo_id,prerequisito_id) VALUES(?,?) ON CONFLICT DO NOTHING")) {
                for (Modulo m : curso.getModulos()) {
                    Long id = ids.get(m.getNumero());
                    delete.setLong(1, id); delete.executeUpdate();
                    for (Modulo pre : m.getPreRequisitos()) {
                        Long preId = ids.get(pre.getNumero());
                        if (preId == null) throw new SQLException("Pré-requisito não pertence ao curso: módulo " + pre.getNumero());
                        insert.setLong(1, id); insert.setLong(2, preId); insert.addBatch();
                    }
                }
                insert.executeBatch();
            }
            c.commit();
        } catch (SQLException e) { throw new DaoException("Não foi possível salvar o curso e seus módulos.", e); }
    }

    public List<Curso> listar() {
        List<Curso> cursos = new ArrayList<>();
        Map<String, Map<Integer, Modulo>> modulos = new HashMap<>();
        Map<Long, Modulo> porId = new HashMap<>();
        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement p = c.prepareStatement("SELECT codigo,idioma,nivel,carga_horaria_total,descricao_conteudo,materiais_necessarios FROM curso ORDER BY codigo");
             ResultSet r = p.executeQuery()) {
            while (r.next()) cursos.add(new Curso(r.getString("codigo"), r.getString("idioma"), NivelCurso.valueOf(r.getString("nivel")),
                    r.getInt("carga_horaria_total"), r.getString("descricao_conteudo"), r.getString("materiais_necessarios")));
            try (PreparedStatement pm = c.prepareStatement("SELECT id,curso_codigo,numero,nome,carga_horaria,horario_aprendizagem FROM modulo ORDER BY curso_codigo,numero"); ResultSet rm = pm.executeQuery()) {
                while (rm.next()) {
                    Modulo m = new Modulo(rm.getInt("numero"), rm.getString("nome"), rm.getInt("carga_horaria"), rm.getString("horario_aprendizagem"));
                    modulos.computeIfAbsent(rm.getString("curso_codigo"), k -> new HashMap<>()).put(m.getNumero(), m);
                    porId.put(rm.getLong("id"), m);
                }
            }
            try (PreparedStatement pr = c.prepareStatement("SELECT modulo_id,prerequisito_id FROM modulo_prerequisito"); ResultSet rr = pr.executeQuery()) {
                while (rr.next()) {
                    Modulo m = porId.get(rr.getLong(1)), pre = porId.get(rr.getLong(2));
                    if (m != null && pre != null) m.adicionarPreRequisito(pre);
                }
            }
            for (Curso curso : cursos) {
                Map<Integer, Modulo> doCurso = modulos.get(curso.getCodigo());
                if (doCurso != null) doCurso.values().stream().sorted(java.util.Comparator.comparingInt(Modulo::getNumero)).forEach(curso::adicionarModulo);
            }
            return cursos;
        } catch (SQLException e) { throw new DaoException("Não foi possível carregar os cursos.", e); }
    }

    public void excluir(String codigo) {
        try (Connection c = ConexaoFactory.abrir(); PreparedStatement p = c.prepareStatement("DELETE FROM curso WHERE codigo=?")) {
            p.setString(1, codigo); p.executeUpdate();
        } catch (SQLException e) { throw new DaoException("Não foi possível excluir o curso; verifique se há turmas vinculadas.", e); }
    }
}
