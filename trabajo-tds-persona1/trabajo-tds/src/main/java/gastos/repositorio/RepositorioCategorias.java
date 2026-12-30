package gastos.repositorio;

import gastos.modelo.Categoria;
import java.util.List;
import java.util.Optional;

public interface RepositorioCategorias {
    void guardar(Categoria categoria);
    void renombrar(String nombreActual, String nuevoNombre);
    void borrar(String nombre);
    Optional<Categoria> buscarPorNombre(String nombre);
    List<Categoria> todas();
}
