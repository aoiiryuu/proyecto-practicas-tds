package gastos.repositorio;

import gastos.modelo.Categoria;
import gastos.modelo.CuentaCompartida;
import gastos.modelo.GastoCompartido;
import gastos.modelo.Participante;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

//guarda las cuentas en las tablas cuenta, participante y gasto
public class RepositorioCuentasJDBC implements RepositorioCuentas {

    private final ConexionBD bd;

    public RepositorioCuentasJDBC(ConexionBD bd) {
        if (bd == null)
            throw new IllegalArgumentException("La conexión es obligatoria");
        this.bd = bd;
    }

    // GUARDAR

    @Override
    public void guardar(CuentaCompartida cuenta) {
        if (cuenta == null)
            throw new IllegalArgumentException("La cuenta es obligatoria");
        try (Connection con = bd.getConexion()) {
            con.setAutoCommit(false);                 // se guarda todo o nada
            try {
                guardarCuenta(con, cuenta);
                guardarParticipantes(con, cuenta);
                borrarGastosQueYaNoEstan(con, cuenta);
                for (GastoCompartido gasto : cuenta.getGastos())
                    guardarGasto(con, cuenta, gasto);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error guardando la cuenta " + cuenta.getNombre(), e);
        }
    }

    private void guardarCuenta(Connection con, CuentaCompartida cuenta) throws SQLException {
        String sql = """
            INSERT INTO cuenta (id, nombre) VALUES (?, ?)
            ON CONFLICT(id) DO UPDATE SET nombre = excluded.nombre
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cuenta.getId());
            ps.setString(2, cuenta.getNombre());
            ps.executeUpdate();
        }
    }

    //de los participantes solo cambia el saldo
    private void guardarParticipantes(Connection con, CuentaCompartida cuenta) throws SQLException {
        String sql = """
            INSERT INTO participante (cuenta_id, nombre, porcentaje, saldo) VALUES (?, ?, ?, ?)
            ON CONFLICT(cuenta_id, nombre) DO UPDATE SET saldo = excluded.saldo
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Participante p : cuenta.getParticipantes()) {
                ps.setString(1, cuenta.getId());
                ps.setString(2, p.getNombre());
                ps.setDouble(3, p.getPorcentaje());
                ps.setDouble(4, p.getSaldo());
                ps.executeUpdate();
            }
        }
    }

    //borra los gastos que se han quitado de la cuenta
    private void borrarGastosQueYaNoEstan(Connection con, CuentaCompartida cuenta) throws SQLException {
        List<String> idsActuales = cuenta.getGastos().stream().map(GastoCompartido::getId).toList();
        List<String> idsGuardados = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement("SELECT id FROM gasto WHERE cuenta_id = ?")) {
            ps.setString(1, cuenta.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    idsGuardados.add(rs.getString("id"));
            }
        }
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM gasto WHERE id = ?")) {
            for (String id : idsGuardados) {
                if (!idsActuales.contains(id)) {
                    ps.setString(1, id);
                    ps.executeUpdate();
                }
            }
        }
    }

    private void guardarGasto(Connection con, CuentaCompartida cuenta, GastoCompartido gasto) throws SQLException {
        String sql = """
            INSERT INTO gasto (id, cantidad, fecha, categoria, cuenta_id, pagador) VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                cantidad = excluded.cantidad,
                fecha = excluded.fecha,
                categoria = excluded.categoria,
                pagador = excluded.pagador
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, gasto.getId());
            ps.setDouble(2, gasto.getCantidad());
            ps.setString(3, gasto.getFecha().toString());
            ps.setString(4, gasto.getCategoria().getNombre());
            ps.setString(5, cuenta.getId());
            ps.setString(6, gasto.getPagador().getNombre());
            ps.executeUpdate();
        }
    }

    // BORRAR

    @Override
    public void borrar(String id) {
        if (id == null || id.isBlank())
            return;
        try (Connection con = bd.getConexion()) {
            con.setAutoCommit(false);
            try {
                // primero gastos y participantes, luego la cuenta
                ejecutarUpdate(con, "DELETE FROM gasto WHERE cuenta_id = ?", id);
                ejecutarUpdate(con, "DELETE FROM participante WHERE cuenta_id = ?", id);
                ejecutarUpdate(con, "DELETE FROM cuenta WHERE id = ?", id);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error borrando la cuenta", e);
        }
    }

    // CONSULTAS

    @Override
    public Optional<CuentaCompartida> buscarPorId(String id) {
        if (id == null || id.isBlank())
            return Optional.empty();
        return buscarUna("SELECT id, nombre FROM cuenta WHERE id = ?", id);
    }

    @Override
    public Optional<CuentaCompartida> buscarPorNombre(String nombre) {
        if (nombre == null || nombre.isBlank())
            return Optional.empty();
        return buscarUna("SELECT id, nombre FROM cuenta WHERE LOWER(nombre) = LOWER(?)", nombre.trim());
    }

    @Override
    public List<CuentaCompartida> todas() {
        List<CuentaCompartida> lista = new ArrayList<>();
        String sql = "SELECT id, nombre FROM cuenta ORDER BY nombre";
        try (Connection con = bd.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                lista.add(cargarCuenta(con, rs.getString("id"), rs.getString("nombre")));
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException("Error listando las cuentas", e);
        }
    }

    private Optional<CuentaCompartida> buscarUna(String sql, String parametro) {
        try (Connection con = bd.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return Optional.of(cargarCuenta(con, rs.getString("id"), rs.getString("nombre")));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error buscando la cuenta", e);
        }
    }

    //carga la cuenta y recalcula los saldos con sus gastos
    private CuentaCompartida cargarCuenta(Connection con, String id, String nombre) throws SQLException {
        // rowid = orden en que se crearon
        Map<String, Double> porcentajes = new LinkedHashMap<>();
        String sqlParticipantes = "SELECT nombre, porcentaje FROM participante WHERE cuenta_id = ? ORDER BY rowid";
        try (PreparedStatement ps = con.prepareStatement(sqlParticipantes)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    porcentajes.put(rs.getString("nombre"), rs.getDouble("porcentaje"));
            }
        }
        CuentaCompartida cuenta = new CuentaCompartida(id, nombre, porcentajes);

        String sqlGastos = """
            SELECT id, cantidad, fecha, categoria, pagador FROM gasto
            WHERE cuenta_id = ? ORDER BY fecha, rowid
            """;
        try (PreparedStatement ps = con.prepareStatement(sqlGastos)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Participante pagador = cuenta.getParticipante(rs.getString("pagador"))
                            .orElseThrow(() -> new SQLException("Pagador desconocido en la cuenta " + nombre));
                    GastoCompartido gasto = new GastoCompartido(
                            rs.getString("id"),
                            rs.getDouble("cantidad"),
                            LocalDate.parse(rs.getString("fecha")),
                            new Categoria(rs.getString("categoria")),
                            pagador);
                    cuenta.registrarGasto(gasto);       // recalcula los saldos
                }
            }
        }
        return cuenta;
    }

    private void ejecutarUpdate(Connection con, String sql, String parametro) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, parametro);
            ps.executeUpdate();
        }
    }
}
