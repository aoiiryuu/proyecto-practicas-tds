package gastos.importacion;

import java.util.List;

//gastos que se han podido leer y errores de las lineas que no
public record ResultadoImportacion(List<GastoImportado> gastos, List<String> errores) {
	public ResultadoImportacion {
        gastos = List.copyOf(gastos);//copias inmutables
        errores = List.copyOf(errores);
    }

    public boolean tieneErrores() {
        return !errores.isEmpty();
    }

    //texto que se le muestra al usuario al terminar de importar
    public String resumen() {
        String texto = "Se han importado " + gastos.size() + " gastos.";
        if (tieneErrores())
            texto += " " + errores.size() + " líneas no se pudieron importar:\n" + String.join("\n", errores);
        return texto;
    }
}
