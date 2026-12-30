package gastos.vista;

import gastos.controlador.Controlador;
import gastos.modelo.Categoria;
import gastos.modelo.FiltroGastos;
import gastos.modelo.Gasto;
import java.io.PrintStream;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.Scanner;

public class Cli {
    private final Controlador controlador;
    private final Scanner entrada;
    private final PrintStream salida;

    public Cli() {
        this(Controlador.getInstancia(), new Scanner(System.in), System.out);
    }

    public Cli(Controlador controlador, Scanner entrada, PrintStream salida) {
        this.controlador = controlador;
        this.entrada = entrada;
        this.salida = salida;
    }

    public static void main(String[] args) {
        new Cli().ejecutar();
    }

    public void ejecutar() {
        boolean salir = false;
        while (!salir && entrada.hasNextLine()) {
            mostrarMenuPrincipal();
            String opcion = leerLinea("Opción: ");
            try {
                switch (opcion) {
                    case "1" -> listarGastos(controlador.getGastos());
                    case "2" -> anadirGasto();
                    case "3" -> editarGasto();
                    case "4" -> borrarGasto();
                    case "5" -> filtrarGastos();
                    case "6" -> gestionarCategorias();
                    case "0" -> salir = true;
                    default -> salida.println("Opción no válida.");
                }
            } catch (IllegalArgumentException | IllegalStateException | DateTimeException e) {
                salida.println("Error: " + e.getMessage());
            }
        }
    }

    private void mostrarMenuPrincipal() {
        salida.println();
        salida.println("=== GESTIÓN DE GASTOS ===");
        salida.println("1. Listar gastos");
        salida.println("2. Añadir gasto");
        salida.println("3. Editar gasto");
        salida.println("4. Borrar gasto");
        salida.println("5. Filtrar gastos");
        salida.println("6. Gestionar categorías");
        salida.println("0. Salir");
    }

    public void listarGastos(List<Gasto> lista) {
        if (lista.isEmpty()) {
            salida.println("No hay gastos para mostrar.");
            return;
        }
        double total = 0;
        for (int i = 0; i < lista.size(); i++) {
            Gasto g = lista.get(i);
            total += g.getCantidad();
            salida.printf("%d. %s | %s | %.2f €%n",
                    i + 1, g.getFecha(), g.getCategoria().getNombre(), g.getCantidad());
        }
        salida.printf("Total de gastos: %d | Importe total: %.2f €%n", lista.size(), total);
    }

    private void anadirGasto() {
        double cantidad = leerCantidad("Cantidad (€): ", null);
        LocalDate fecha = leerFecha("Fecha (AAAA-MM-DD, Enter = hoy): ", LocalDate.now());
        Categoria categoria = leerCategoria(null);
        Gasto creado = controlador.registrarGasto(cantidad, fecha, categoria);
        salida.printf("Gasto añadido: %s | %s | %.2f €%n",
                creado.getFecha(), creado.getCategoria().getNombre(), creado.getCantidad());
    }

    private void editarGasto() {
        List<Gasto> lista = controlador.getGastos();
        if (lista.isEmpty()) {
            salida.println("No hay gastos registrados.");
            return;
        }
        listarGastos(lista);
        Gasto actual = lista.get(leerIndice("Número de gasto a editar: ", lista.size()) - 1);

        double cantidad = leerCantidad(
                String.format("Cantidad (%.2f, Enter = mantener): ", actual.getCantidad()),
                actual.getCantidad());
        LocalDate fecha = leerFecha(
                "Fecha (" + actual.getFecha() + ", Enter = mantener): ",
                actual.getFecha());
        Categoria categoria = leerCategoria(actual.getCategoria());

        controlador.editarGasto(actual.getId(), cantidad, fecha, categoria);
        salida.println("Gasto actualizado.");
    }

    private void borrarGasto() {
        List<Gasto> lista = controlador.getGastos();
        if (lista.isEmpty()) {
            salida.println("No hay gastos registrados.");
            return;
        }
        listarGastos(lista);
        Gasto objetivo = lista.get(leerIndice("Número de gasto a borrar: ", lista.size()) - 1);
        String confirmacion = leerLinea("¿Seguro que quieres borrarlo? (s/n): ");
        if (confirmacion.equalsIgnoreCase("s")) {
            controlador.borrarGasto(objetivo.getId());
            salida.println("Gasto borrado.");
        } else {
            salida.println("Operación cancelada.");
        }
    }

    private void filtrarGastos() {
        FiltroGastos filtro = new FiltroGastos();

        String mesesTexto = leerLinea("Meses (1-12 separados por comas, Enter = todos): ");
        if (!mesesTexto.isEmpty()) {
            for (String parte : mesesTexto.split(",")) {
                String limpio = parte.trim();
                if (!limpio.isEmpty()) {
                    int numMes = parsearEntero(limpio, "Mes no válido: " + limpio);
                    filtro.porMes(Month.of(numMes));
                }
            }
        }

        LocalDate desde = leerFecha("Fecha desde (AAAA-MM-DD, Enter = sin límite): ", null);
        if (desde != null) {
            filtro.desde(desde);
        }

        LocalDate hasta = leerFecha("Fecha hasta (AAAA-MM-DD, Enter = sin límite): ", null);
        if (hasta != null) {
            filtro.hasta(hasta);
        }

        String catsTexto = leerLinea("Categorías (separadas por comas, Enter = todas): ");
        if (!catsTexto.isEmpty()) {
            for (String parte : catsTexto.split(",")) {
                String limpio = parte.trim();
                if (!limpio.isEmpty()) {
                    filtro.porCategoria(new Categoria(limpio));
                }
            }
        }

        listarGastos(controlador.filtrarGastos(filtro));
    }

    private void gestionarCategorias() {
        boolean volver = false;
        while (!volver && entrada.hasNextLine()) {
            salida.println();
            salida.println("--- GESTIÓN DE CATEGORÍAS ---");
            salida.println("1. Listar categorías");
            salida.println("2. Crear categoría");
            salida.println("3. Renombrar categoría");
            salida.println("4. Borrar categoría");
            salida.println("0. Volver");
            String opcion = leerLinea("Opción: ");
            try {
                switch (opcion) {
                    case "1" -> listarCategorias(controlador.getCategorias());
                    case "2" -> {
                        String nombre = leerLinea("Nombre de la nueva categoría: ");
                        Categoria creada = controlador.crearCategoria(nombre);
                        salida.println("Categoría creada: " + creada.getNombre());
                    }
                    case "3" -> {
                        List<Categoria> lista = controlador.getCategorias();
                        listarCategorias(lista);
                        String actual = leerNombreCategoria(lista, "Categoría a renombrar (nombre o número): ");
                        String nuevo = leerLinea("Nuevo nombre: ");
                        controlador.renombrarCategoria(actual, nuevo);
                        salida.println("Categoría renombrada.");
                    }
                    case "4" -> {
                        List<Categoria> lista = controlador.getCategorias();
                        listarCategorias(lista);
                        String nombre = leerNombreCategoria(lista, "Categoría a borrar (nombre o número): ");
                        controlador.borrarCategoria(nombre);
                        salida.println("Categoría borrada.");
                    }
                    case "0" -> volver = true;
                    default -> salida.println("Opción no válida.");
                }
            } catch (IllegalArgumentException | IllegalStateException | DateTimeException e) {
                salida.println("Error: " + e.getMessage());
            }
        }
    }

    private void listarCategorias(List<Categoria> categorias) {
        if (categorias.isEmpty()) {
            salida.println("No hay categorías.");
            return;
        }
        for (int i = 0; i < categorias.size(); i++) {
            Categoria c = categorias.get(i);
            String sufijo = c.esPredefinida() ? " (predefinida)" : "";
            salida.printf("%d. %s%s%n", i + 1, c.getNombre(), sufijo);
        }
    }

    private String leerNombreCategoria(List<Categoria> categorias, String prompt) {
        String texto = leerLinea(prompt);
        if (esEntero(texto)) {
            int indice = Integer.parseInt(texto);
            if (indice >= 1 && indice <= categorias.size()) {
                return categorias.get(indice - 1).getNombre();
            }
            throw new IllegalArgumentException("Número de categoría no válido: " + indice);
        }
        return texto;
    }

    private Categoria leerCategoria(Categoria actual) {
        List<Categoria> categorias = controlador.getCategorias();
        listarCategorias(categorias);
        String prompt = actual == null
                ? "Categoría (número o nombre): "
                : "Categoría (" + actual.getNombre() + ", Enter = mantener): ";
        String texto = leerLinea(prompt);
        if (texto.isEmpty()) {
            if (actual != null) return actual;
            throw new IllegalArgumentException("La categoría es obligatoria");
        }
        if (esEntero(texto)) {
            int indice = Integer.parseInt(texto);
            if (indice < 1 || indice > categorias.size()) {
                throw new IllegalArgumentException("Número de categoría no válido: " + indice);
            }
            return categorias.get(indice - 1);
        }
        return controlador.buscarCategoria(texto).orElseGet(() -> new Categoria(texto));
    }

    private double leerCantidad(String prompt, Double porDefecto) {
        String texto = leerLinea(prompt);
        if (texto.isEmpty() && porDefecto != null) {
            return porDefecto;
        }
        try {
            return Double.parseDouble(texto.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cantidad no válida: " + texto);
        }
    }

    private LocalDate leerFecha(String prompt, LocalDate porDefecto) {
        String texto = leerLinea(prompt);
        if (texto.isEmpty()) {
            return porDefecto;
        }
        return LocalDate.parse(texto);
    }

    private int leerIndice(String prompt, int max) {
        String texto = leerLinea(prompt);
        int indice = parsearEntero(texto, "Número no válido: " + texto);
        if (indice < 1 || indice > max) {
            throw new IllegalArgumentException("El número debe estar entre 1 y " + max);
        }
        return indice;
    }

    private int parsearEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private boolean esEntero(String texto) {
        try {
            Integer.parseInt(texto);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private String leerLinea(String prompt) {
        salida.print(prompt);
        return entrada.hasNextLine() ? entrada.nextLine().trim() : "";
    }
}
