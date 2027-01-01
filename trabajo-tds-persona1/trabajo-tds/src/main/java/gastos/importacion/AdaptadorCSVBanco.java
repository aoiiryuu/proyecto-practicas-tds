package gastos.importacion;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

//usa el LectorCSV y traduce cada fila del csv del banco a GastoImportado
public class AdaptadorCSVBanco implements Importador {
    static final List<String> COLUMNAS = List.of("Date", "Account", "Category", "Subcategory", "Note", "Payer", "Amount", "Currency");
    //usamos las fechas en formato americano mes/dia/año hora:minuto
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("M/d/yyyy H:mm");
    private final LectorCSV lector;     //adaptado
    public AdaptadorCSVBanco() {
        this.lector = new LectorCSV(',');
    }

    @Override
    public ResultadoImportacion importar(Path fichero) {
        if (fichero == null || !Files.isRegularFile(fichero))
            throw new ImportacionException("No se encuentra el fichero " + fichero);
        try {
            comprobarCabecera(lector.leerCabecera(fichero));

            List<GastoImportado> gastos = new ArrayList<>();
            List<String> errores = new ArrayList<>();
            for (LectorCSV.Fila fila : lector.leer(fichero)) {
                try {
                    gastos.add(convertir(fila));
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    errores.add("Línea " + fila.numeroLinea() + ": " + e.getMessage());
                }
            }
            return new ResultadoImportacion(gastos, errores);
        } catch (IOException e) {
            throw new ImportacionException("No se pudo leer el fichero " + fichero.getFileName(), e);
        }
    }

    //comprueba que el fichero tiene todas las columnas del banco
    private void comprobarCabecera(List<String> cabecera) {
        List<String> faltan = COLUMNAS.stream()
                .filter(c -> !cabecera.contains(c))
                .toList();
        if (!faltan.isEmpty())
            throw new ImportacionException("El fichero no tiene el formato del banco. Faltan columnas: " + faltan);
    }

    //pasa una fila del csv a GastoImportado
    private GastoImportado convertir(LectorCSV.Fila fila) {
        LocalDateTime fecha = LocalDateTime.parse(fila.get("Date"), FORMATO_FECHA);
        double cantidad = leerCantidad(fila.get("Amount"));

        String categoria = fila.get("Subcategory");
        if (categoria.isEmpty())
            throw new IllegalArgumentException("falta la categoría (Subcategory)");
        String pagador = fila.get("Payer");
        if (pagador.isEmpty())
            throw new IllegalArgumentException("falta quién pagó (Payer)");
        String cuenta = fila.get("Account");
        if (cuenta.isEmpty())
            cuenta = GastoImportado.CUENTA_PERSONAL;
        String moneda = fila.get("Currency");
        if (moneda.isEmpty())
            moneda = "EUR";
        return new GastoImportado(fecha, cuenta, categoria, fila.get("Note"), pagador, cantidad, moneda);
    }

    private double leerCantidad(String texto) {
        double cantidad;
        try {
            cantidad = Double.parseDouble(texto.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("cantidad no válida '" + texto + "'");
        }
        if (!Double.isFinite(cantidad) || cantidad <= 0)
            throw new IllegalArgumentException("la cantidad debe ser mayor que 0 (" + texto + ")");
        return cantidad;
    }
}
