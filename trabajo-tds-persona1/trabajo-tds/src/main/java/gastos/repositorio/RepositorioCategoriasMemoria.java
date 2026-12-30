package gastos.repositorio;

import gastos.modelo.Categoria;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class RepositorioCategoriasMemoria implements RepositorioCategorias {
    private final Map<String, Categoria> datos = new LinkedHashMap<>();

    public RepositorioCategoriasMemoria() {
        for (Categoria c : Categoria.PREDEFINIDAS) {
            guardar(c);
        }
    }

    @Override
    public void guardar(Categoria categoria) {
        Objects.requireNonNull(categoria, "La categoría es obligatoria");
        datos.putIfAbsent(clave(categoria.getNombre()), categoria);
    }

    @Override
    public void renombrar(String nombreActual, String nuevoNombre) {
        if (nombreActual == null || nombreActual.isBlank()) {
            return;
        }
        Categoria nueva = new Categoria(nuevoNombre);
        if (datos.remove(clave(nombreActual)) != null) {
            datos.put(clave(nueva.getNombre()), nueva);
        }
    }

    @Override
    public void borrar(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return;
        }
        datos.remove(clave(nombre));
    }

    @Override
    public Optional<Categoria> buscarPorNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(datos.get(clave(nombre)));
    }

    @Override
    public List<Categoria> todas() {
        return new ArrayList<>(datos.values());
    }

    private static String clave(String nombre) {
        return nombre.trim().toLowerCase();
    }
}
