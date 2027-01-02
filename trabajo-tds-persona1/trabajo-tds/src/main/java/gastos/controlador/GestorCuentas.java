package gastos.controlador;

import gastos.importacion.ConversorGastosImportados;
import gastos.importacion.GastoImportado;
import gastos.modelo.Categoria;
import gastos.modelo.CuentaCompartida;
import gastos.modelo.GastoCompartido;
import gastos.repositorio.RepositorioCuentas;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

//operaciones de las cuentas compartidas
public class GestorCuentas {

    private final RepositorioCuentas repo;

    //guarda la categoria si es nueva
    private final Function<Categoria, Categoria> asegurarCategoria;

    public GestorCuentas(RepositorioCuentas repo, Function<Categoria, Categoria> asegurarCategoria) {
        if (repo == null)
            throw new IllegalArgumentException("El repositorio es obligatorio");
        if (asegurarCategoria == null)
            throw new IllegalArgumentException("Hace falta una forma de guardar las categorías");
        this.repo = repo;
        this.asegurarCategoria = asegurarCategoria;
    }

    // CUENTAS

    public CuentaCompartida crearCuentaEquitativa(String nombre, List<String> participantes) {
        comprobarNombreLibre(nombre);
        CuentaCompartida cuenta = CuentaCompartida.equitativa(nombre, participantes);
        repo.guardar(cuenta);
        return cuenta;
    }

    public CuentaCompartida crearCuentaConPorcentajes(String nombre, Map<String, Double> porcentajes) {
        comprobarNombreLibre(nombre);
        CuentaCompartida cuenta = new CuentaCompartida(nombre, porcentajes);
        repo.guardar(cuenta);
        return cuenta;
    }

    public void borrarCuenta(String idCuenta) {
        repo.borrar(idCuenta);
    }

    public List<CuentaCompartida> getCuentas() {
        return repo.todas();
    }

    public Optional<CuentaCompartida> buscarCuenta(String idCuenta) {
        return repo.buscarPorId(idCuenta);
    }

    public Optional<CuentaCompartida> buscarCuentaPorNombre(String nombre) {
        return repo.buscarPorNombre(nombre);
    }

    // GASTOS

    public GastoCompartido registrarGasto(String idCuenta, double cantidad, LocalDate fecha,
                                          Categoria categoria, String pagador) {
        CuentaCompartida cuenta = cuentaObligatoria(idCuenta);
        GastoCompartido gasto = cuenta.registrarGasto(cantidad, fecha, asegurarCategoria.apply(categoria), pagador);
        repo.guardar(cuenta);
        return gasto;
    }

    public void editarGasto(String idCuenta, String idGasto, double cantidad, LocalDate fecha,
                            Categoria categoria, String pagador) {
        CuentaCompartida cuenta = cuentaObligatoria(idCuenta);
        GastoCompartido gasto = gastoObligatorio(cuenta, idGasto);
        cuenta.editarGasto(gasto, cantidad, fecha, asegurarCategoria.apply(categoria), pagador);
        repo.guardar(cuenta);
    }

    public void eliminarGasto(String idCuenta, String idGasto) {
        CuentaCompartida cuenta = cuentaObligatoria(idCuenta);
        cuenta.eliminarGasto(gastoObligatorio(cuenta, idGasto));
        repo.guardar(cuenta);
    }

    // IMPORTAR

    //mete los gastos importados en sus cuentas y las guarda
    public void importar(List<GastoImportado> importados, ConversorGastosImportados conversor) {
        // cuentas que ya existian, para guardarlas despues
        Map<String, CuentaCompartida> existentes = new LinkedHashMap<>();
        List<CuentaCompartida> nuevas = conversor.cargarEnCuentas(importados, nombre -> {
            Optional<CuentaCompartida> cuenta = repo.buscarPorNombre(nombre);
            cuenta.ifPresent(c -> existentes.put(nombre, c));
            return cuenta;
        });
        existentes.values().forEach(repo::guardar);
        nuevas.forEach(repo::guardar);
    }

    // AUXILIARES

    private void comprobarNombreLibre(String nombre) {
        if (nombre != null && repo.buscarPorNombre(nombre).isPresent())
            throw new IllegalArgumentException("Ya existe una cuenta con el nombre: " + nombre.trim());
    }

    private CuentaCompartida cuentaObligatoria(String idCuenta) {
        return repo.buscarPorId(idCuenta)
                .orElseThrow(() -> new IllegalArgumentException("No existe ninguna cuenta con id: " + idCuenta));
    }

    private GastoCompartido gastoObligatorio(CuentaCompartida cuenta, String idGasto) {
        return cuenta.buscarGasto(idGasto)
                .orElseThrow(() -> new IllegalArgumentException("No existe ese gasto en la cuenta " + cuenta.getNombre()));
    }
}
