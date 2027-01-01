package gastos.importacion;

import java.nio.file.Path;

public interface Importador {
	//lee el fich y devuelve los gastos que contiene, las lineas mal escritas van a la lista de errores
    ResultadoImportacion importar(Path fichero);
}
