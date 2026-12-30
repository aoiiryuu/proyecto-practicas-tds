package gastos.repositorio;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {
    public static final String URL_DEFECTO = "jdbc:sqlite:gastos.db";

    private final String url;

    public ConexionBD() {
        this(URL_DEFECTO);
    }

    public ConexionBD(String url) {
        this.url = url;
        inicializarEsquema();
    }

    public Connection getConexion() throws SQLException {
        Connection con = DriverManager.getConnection(url);
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            con.close();
            throw e;
        }
        return con;
    }

    private void inicializarEsquema() {
        String sql;
        try (InputStream in = ConexionBD.class.getResourceAsStream("/gastos/esquema.sql")) {
            if (in == null) {
                throw new IllegalStateException("No se encontró el recurso /gastos/esquema.sql");
            }
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Error leyendo /gastos/esquema.sql", e);
        }

        try (Connection con = getConexion(); Statement st = con.createStatement()) {
            for (String sentencia : sql.split(";")) {
                String limpia = sentencia.trim();
                if (!limpia.isEmpty()) {
                    st.execute(limpia);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error inicializando el esquema de la base de datos", e);
        }
    }
}
