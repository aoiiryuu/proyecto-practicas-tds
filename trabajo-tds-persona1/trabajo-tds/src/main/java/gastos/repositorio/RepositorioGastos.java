package gastos.repositorio;

import gastos.modelo.Gasto;
import java.util.List;
import java.util.Optional;

public interface RepositorioGastos {
    void guardar(Gasto gasto);
    void borrar(String id);
    Optional<Gasto> buscarPorId(String id);
    List<Gasto> todos();
}
