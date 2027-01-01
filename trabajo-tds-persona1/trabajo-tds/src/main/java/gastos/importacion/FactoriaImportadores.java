package gastos.importacion;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

//la factoria decide que adaptador crear segun el formato, nadie mas hace new de los adaptadores
public class FactoriaImportadores {
    public static final String FORMATO_CSV_BANCO = "csv";
    private static FactoriaImportadores instancia;
    private final Map<String, Supplier<Importador>> importadores = new LinkedHashMap<>();

    private FactoriaImportadores() {
        importadores.put(FORMATO_CSV_BANCO, AdaptadorCSVBanco::new);
    }

    public static FactoriaImportadores getInstancia() {
        if (instancia == null)
            instancia = new FactoriaImportadores();
        return instancia;
    }

    //metodo factoria: crea el importador del formato que se le pasa
    public Importador crearImportador(String formato) {
        if (formato == null)
            throw new ImportacionException("Hay que indicar el formato del fichero");
        Supplier<Importador> creador = importadores.get(formato.toLowerCase());
        if (creador == null)
            throw new ImportacionException("Formato no soportado: " + formato
                    + ". Formatos disponibles: " + getFormatosDisponibles());
        return creador.get();
    }

    //elige el importador segun la extension del fichero
    public Importador crearImportador(Path fichero) {
        String nombre = fichero.getFileName().toString();
        int punto = nombre.lastIndexOf('.');
        if (punto < 0)
            throw new ImportacionException("El fichero " + nombre + " no tiene extensión");
        return crearImportador(nombre.substring(punto + 1));
    }

    public Set<String> getFormatosDisponibles() {
        return Set.copyOf(importadores.keySet());
    }
}
