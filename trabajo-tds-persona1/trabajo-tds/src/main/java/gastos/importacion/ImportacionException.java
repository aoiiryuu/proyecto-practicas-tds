package gastos.importacion;

//error que impide importar el fichero entero
public class ImportacionException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public ImportacionException(String mensaje) {
        super(mensaje);
    }

    public ImportacionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
