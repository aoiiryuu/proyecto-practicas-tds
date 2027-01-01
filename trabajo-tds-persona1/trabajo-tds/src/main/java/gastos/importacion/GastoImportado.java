package gastos.importacion;

import java.time.LocalDateTime;

//gasto leido de un fichero antes de convertirlo a Gasto
public record GastoImportado(LocalDateTime fecha, String cuenta, String categoria, String descripcion, String pagador, double cantidad, String moneda) {
	public static final String CUENTA_PERSONAL = "Personal";
	//devuelve true si el gasto es de la cuenta personal
    public boolean esPersonal() {
        return cuenta == null || cuenta.isBlank() || cuenta.equalsIgnoreCase(CUENTA_PERSONAL);
    }
}
