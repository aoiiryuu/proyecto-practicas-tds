package gastos.repositorio;

import gastos.modelo.Categoria;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class RepositorioCategoriasJDBC implements RepositorioCategorias {
    private final ConexionBD bd;

    public RepositorioCategoriasJDBC(ConexionBD bd) {
        this.bd = Objects.requireNonNull(bd, "La conexión es obligatoria");
        for (Categoria c : Categoria.PREDEFINIDAS) {
            guardar(c);
        }
    }

    @Override
    public void guardar(Categoria categoria) {
        Objects.requireNonNull(categoria, "La categoría es obligatoria");
        String sql = "INSERT OR IGNORE INTO categoria (nombre) VALUES (?)";
        try (Connection con = bd.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, categoria.getNombre());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Error guardando la categoría", e);
        }
    }

    @Override
    public void renombrar(String nombreActual, String nuevoNombre) {
        if (nombreActual == null || nombreActual.isBlank()) {
            throw new IllegalArgumentException("El nombre actual no puede estar vacío");
        }
        String nuevoTrim = new Categoria(nuevoNombre).getNombre();

        try (Connection con = bd.getConexion()) {
            con.setAutoCommit(false);
            try {
                String nombreExacto = buscarNombreExacto(con, nombreActual.trim());
                if (nombreExacto == null || nombreExacto.equals(nuevoTrim)) {
                    con.commit();
                    return;
                }
                ejecutarUpdate(con, "INSERT INTO categoria (nombre) VALUES (?)", nuevoTrim);
                ejecutarUpdate(con, "UPDATE gasto SET categoria = ? WHERE categoria = ?", nuevoTrim, nombreExacto);
                ejecutarUpdate(con, "UPDATE alerta SET categoria = ? WHERE categoria = ?", nuevoTrim, nombreExacto);
                ejecutarUpdate(con, "DELETE FROM categoria WHERE nombre = ?", nombreExacto);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error renombrando la categoría", e);
        }
    }

    @Override
    public void borrar(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return;
        }
        String sql = "DELETE FROM categoria WHERE LOWER(nombre) = LOWER(?)";
        try (Connection con = bd.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre.trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Error borrando la categoría", e);
        }
    }

    @Override
    public Optional<Categoria> buscarPorNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT nombre FROM categoria WHERE LOWER(nombre) = LOWER(?)";
        try (Connection con = bd.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Categoria(rs.getString("nombre")));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error buscando la categoría", e);
        }
    }

    @Override
    public List<Categoria> todas() {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT nombre FROM categoria ORDER BY nombre";
        try (Connection con = bd.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Categoria(rs.getString("nombre")));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException("Error listando las categorías", e);
        }
    }

    private String buscarNombreExacto(Connection con, String nombre) throws SQLException {
        String sql = "SELECT nombre FROM categoria WHERE LOWER(nombre) = LOWER(?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("nombre") : null;
            }
        }
    }

    private void ejecutarUpdate(Connection con, String sql, String... params) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            ps.executeUpdate();
        }
    }
}
