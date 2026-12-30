package gastos.repositorio;

import gastos.modelo.Gasto;
import java.util.*;

public class RepositorioGastosMemoria implements RepositorioGastos {
    private final Map<String, Gasto> datos = new LinkedHashMap<>();
    @Override public void guardar(Gasto g) { datos.put(g.getId(), g); }
    @Override public void borrar(String id) { datos.remove(id); }
    @Override public Optional<Gasto> buscarPorId(String id) { return Optional.ofNullable(datos.get(id)); }
    @Override public List<Gasto> todos() { return new ArrayList<>(datos.values()); }
}
