package gastos.controlador;

import gastos.importacion.*;
import gastos.modelo.*;
import gastos.repositorio.*;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class Controlador {
    private static Controlador instancia;
    private final RepositorioGastos gastos;
    private final RepositorioCategorias categorias;
    
    private final GestorAlertas gestorAlertas = new GestorAlertas(new RepositorioAlertasMemoria());
    private final GestorCuentas gestorCuentas;

    private Controlador() {
        ConexionBD bd = new ConexionBD();
        this.categorias = new RepositorioCategoriasJDBC(bd);
        this.gastos = new RepositorioGastosJDBC(bd);
        this.gestorCuentas = new GestorCuentas(new RepositorioCuentasJDBC(bd), this::asegurarCategoria);
    }

    public Controlador(RepositorioGastos gastos, RepositorioCategorias categorias) {
        this.gastos = gastos;
        this.categorias = categorias;
        this.gestorCuentas = new GestorCuentas(new RepositorioCuentasMemoria(), this::asegurarCategoria);
    }

    public static Controlador getInstancia() {
        if (instancia == null) instancia = new Controlador();
        return instancia;
    }

    private Categoria asegurarCategoria(Categoria categoria) {
        if (categoria == null) throw new IllegalArgumentException("La categoría es obligatoria");
        Optional<Categoria> existente = categorias.buscarPorNombre(categoria.getNombre());
        if (existente.isPresent()) return existente.get();
        categorias.guardar(categoria);
        return categoria;
    }

    public Gasto registrarGasto(double cantidad, LocalDate fecha, Categoria categoria) {
        Gasto gasto = new Gasto(cantidad, fecha, asegurarCategoria(categoria));
        gastos.guardar(gasto);
        gestorAlertas.comprobar(gastos.todos(), fecha);
        return gasto;
    }

    public void editarGasto(String id, double cantidad, LocalDate fecha, Categoria categoria) {
        Gasto gasto = gastos.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe ningún gasto con id: " + id));
        gasto.actualizar(cantidad, fecha, asegurarCategoria(categoria));
        gastos.guardar(gasto);
        
        gestorAlertas.comprobar(gastos.todos(), fecha);
    }

    public void borrarGasto(String id) { gastos.borrar(id); }

    public Optional<Gasto> buscarGasto(String id) { return gastos.buscarPorId(id); }

    public List<Gasto> getGastos() { return gastos.todos(); }

    public List<Gasto> filtrarGastos(FiltroGastos filtro) {
        if (filtro == null) return getGastos();
        return filtro.aplicar(gastos.todos());
    }

    public Categoria crearCategoria(String nombre) {
        Categoria nueva = new Categoria(nombre);
        if (categorias.buscarPorNombre(nueva.getNombre()).isPresent()) {
            throw new IllegalArgumentException("Ya existe una categoría con el nombre: " + nueva.getNombre());
        }
        categorias.guardar(nueva);
        return nueva;
    }

    public void renombrarCategoria(String nombreActual, String nuevoNombre) {
        Categoria actual = categorias.buscarPorNombre(nombreActual)
                .orElseThrow(() -> new IllegalArgumentException("No existe la categoría: " + nombreActual));
        if (actual.esPredefinida()) {
            throw new IllegalStateException("No se puede renombrar una categoría predefinida");
        }
        Categoria nueva = new Categoria(nuevoNombre);
        Optional<Categoria> colision = categorias.buscarPorNombre(nueva.getNombre());
        if (colision.isPresent() && !colision.get().getNombre().equalsIgnoreCase(actual.getNombre())) {
            throw new IllegalArgumentException("Ya existe una categoría con el nombre: " + nueva.getNombre());
        }
        categorias.renombrar(actual.getNombre(), nueva.getNombre());
        for (Gasto g : gastos.todos()) {
            if (g.getCategoria().equals(actual) && !g.getCategoria().getNombre().equals(nueva.getNombre())) {
                g.actualizar(g.getCantidad(), g.getFecha(), nueva);
                gastos.guardar(g);
            }
        }
    }

    public void borrarCategoria(String nombre) {
        Categoria actual = categorias.buscarPorNombre(nombre)
                .orElseThrow(() -> new IllegalArgumentException("No existe la categoría: " + nombre));
        if (actual.esPredefinida()) {
            throw new IllegalStateException("No se puede borrar una categoría predefinida");
        }
        boolean enUso = gastos.todos().stream().anyMatch(g -> g.getCategoria().equals(actual));
        if (enUso) {
            throw new IllegalStateException("No se puede borrar una categoría que tiene gastos asociados");
        }
        categorias.borrar(actual.getNombre());
    }

    public List<Categoria> getCategorias() { return categorias.todas(); }

    public Optional<Categoria> buscarCategoria(String nombre) { return categorias.buscarPorNombre(nombre); }
    
    public GestorAlertas getGestorAlertas() { return gestorAlertas;}

    //CUENTAS COMPARTIDAS E IMPORTACION

    public GestorCuentas getGestorCuentas() {
        return gestorCuentas;
    }

    //importa un fichero, los gastos personales van a gastos y los compartidos a sus cuentas
    public ResultadoImportacion importarGastos(Path fichero) {
        ResultadoImportacion resultado = FactoriaImportadores.getInstancia().crearImportador(fichero).importar(fichero);
        ConversorGastosImportados conversor =
                new ConversorGastosImportados(nombre -> asegurarCategoria(new Categoria(nombre)));

        // primero se convierte y se cargan las cuentas, si algo falla no se guarda ningun gasto personal
        List<Gasto> personales = conversor.gastosPersonales(resultado.gastos());
        gestorCuentas.importar(resultado.gastos(), conversor);

        personales.forEach(gastos::guardar);
        personales.stream()
                .map(Gasto::getFecha)
                .distinct()
                .forEach(fecha -> gestorAlertas.comprobar(gastos.todos(), fecha));
        return resultado;
    }
}
