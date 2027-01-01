package gastos.importacion;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//lee cualquier csv y devuelve cada linea como un mapa columna -> valor, no sabe nada de gastos
public class LectorCSV {
    private final char separador;

    public LectorCSV(char separador) {
        this.separador = separador;
    }

    public LectorCSV() {
        this(',');
    }

    //una fila del fichero con su numero de linea y sus valores por columna
    public record Fila(int numeroLinea, Map<String, String> valores) {
        public String get(String columna) {
            String valor = valores.get(columna);
            if (valor == null)
                return "";
            return valor.trim();
        }
    }

    //devuelve los nombres de las columnas
    public List<String> leerCabecera(Path fichero) throws IOException {
        List<String> lineas = leerLineas(fichero);
        if (lineas.isEmpty()) 
            return List.of();
        return separar(lineas.get(0)).stream().map(String::trim).toList();
    }

    //lee el fichero usando la primera linea como cabecera, las lineas vacias se saltan
    public List<Fila> leer(Path fichero) throws IOException {
        List<String> lineas = leerLineas(fichero);
        if (lineas.isEmpty()) 
            return List.of();

        List<String> cabecera = separar(lineas.get(0)).stream().map(String::trim).toList();
        List<Fila> filas = new ArrayList<>();
        for (int i = 1; i < lineas.size(); i++) {
            String linea = lineas.get(i);
            if (linea.isBlank()) 
                continue;
            List<String> valores = separar(linea);
            Map<String, String> fila = new LinkedHashMap<>();
            for (int c = 0; c < cabecera.size(); c++) {
                String nombreColumna = cabecera.get(c);
                String valor = null;
                if (c < valores.size()) 
                    valor = valores.get(c);
                fila.put(nombreColumna, valor);
            }
            filas.add(new Fila(i + 1, fila));
        }
        return filas;
    }

    private List<String> leerLineas(Path fichero) throws IOException {
        List<String> lineas = Files.readAllLines(fichero, StandardCharsets.UTF_8);
        //si el fichero se ha guardado con excel, empieza con un caracter invisible q debemos quitar para q la primera columna se lea correctamente
        if (!lineas.isEmpty() && lineas.get(0).startsWith("\uFEFF"))  
            lineas.set(0, lineas.get(0).substring(1));
        return lineas;
    }

    //separa una linea por el separador 
    private List<String> separar(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean entreComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == '"') {
                if (entreComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    actual.append('"');
                    i++;
                } else {
                    entreComillas = !entreComillas;
                }
            } else if (c == separador && !entreComillas) {
                campos.add(actual.toString());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }
        campos.add(actual.toString());
        return campos;
    }
}
