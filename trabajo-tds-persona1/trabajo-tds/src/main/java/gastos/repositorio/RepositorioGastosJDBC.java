package gastos.repositorio;

import gastos.modelo.Categoria;
import gastos.modelo.Gasto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class RepositorioGastosJDBC implements RepositorioGastos {
    private final ConexionBD bd;

    public RepositorioGastosJDBC(ConexionBD bd) {
        this.bd = Objects.requireNonNull(bd, "La conexión es obligatoria");
    }

    @Override
    public void guardar(Gasto gasto) {
        Objects.requireNonNull(gasto, "El gasto es obligatorio");
        String sql = """
            INSERT INTO gasto (id, cantidad, fecha, categoria) VALUES (?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                cantidad = excluded.cantidad,
                fecha = excluded.fecha,
                categoria = excluded.categoria
            """;
        try (Connection con = bd.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, gasto.getId());
            ps.setDouble(2, gasto.getCantidad());
            ps.setString(3, gasto.getFecha().toString());
            ps.setString(4, gasto.getCategoria().getNombre());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Error guardando el gasto", e);
        }
    }

    @Override
    public void borrar(String id) {
        if (id == null || id.isBlank()) {
            return;
        }
        String sql = "DELETE FROM gasto WHERE id = ?";
        try (Connection con = bd.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Error borrando el gasto", e);
        }
    }

    @Override
    public Optional<Gasto> buscarPorId(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT id, cantidad, fecha, categoria FROM gasto WHERE id = ?";
        try (Connection con = bd.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error buscando el gasto", e);
        }
    }

    @Override
    public List<Gasto> todos() {
        List<Gasto> lista = new ArrayList<>();
        String sql = "SELECT id, cantidad, fecha, categoria FROM gasto WHERE cuenta_id IS NULL ORDER BY fecha DESC";        
        try (Connection con = bd.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException("Error listando los gastos", e);
        }
    }

    private Gasto mapear(ResultSet rs) throws SQLException {
        return new Gasto(
            rs.getString("id"),
            rs.getDouble("cantidad"),
            LocalDate.parse(rs.getString("fecha")),
            new Categoria(rs.getString("categoria"))
        );
    }
}
