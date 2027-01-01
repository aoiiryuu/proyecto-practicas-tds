package gastos.repositorio;

import gastos.modelo.CuentaCompartida;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

//version sin base de datos, para pruebas
public class RepositorioCuentasMemoria implements RepositorioCuentas {

    private final Map<String, CuentaCompartida> datos = new LinkedHashMap<>();

    @Override
    public void guardar(CuentaCompartida cuenta) {
        if (cuenta == null)
            throw new IllegalArgumentException("La cuenta es obligatoria");
        datos.put(cuenta.getId(), cuenta);
    }

    @Override
    public void borrar(String id) {
        datos.remove(id);
    }

    @Override
    public Optional<CuentaCompartida> buscarPorId(String id) {
        return Optional.ofNullable(datos.get(id));
    }

    @Override
    public Optional<CuentaCompartida> buscarPorNombre(String nombre) {
        if (nombre == null)
            return Optional.empty();
        return datos.values().stream()
                .filter(c -> c.getNombre().equalsIgnoreCase(nombre.trim()))
                .findFirst();
    }

    @Override
    public List<CuentaCompartida> todas() {
        return new ArrayList<>(datos.values());
    }
}
