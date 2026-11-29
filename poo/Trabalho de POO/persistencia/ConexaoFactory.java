package persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Abre conexões JDBC usando configuração fornecida pelo ambiente. */
public final class ConexaoFactory {
    private static final String URL_PADRAO = "jdbc:postgresql://localhost:5432/escola_idiomas";

    private ConexaoFactory() {
    }

    public static Connection abrir() throws SQLException {
        String url = System.getenv().getOrDefault("ESCOLA_DB_URL", URL_PADRAO);
        String usuario = System.getenv("ESCOLA_DB_USER");
        String senha = System.getenv("ESCOLA_DB_PASSWORD");

        if (usuario == null || usuario.isBlank()) {
            throw new SQLException("Defina a variável de ambiente ESCOLA_DB_USER.");
        }
        if (senha == null) {
            throw new SQLException("Defina a variável de ambiente ESCOLA_DB_PASSWORD.");
        }

        return DriverManager.getConnection(url, usuario, senha);
    }
}
