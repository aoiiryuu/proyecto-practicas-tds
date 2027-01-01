package gastos.repositorio;

import gastos.modelo.CuentaCompartida;
import java.util.List;
import java.util.Optional;

//el controlador solo conoce esta interfaz, la implementacion se elige al crear el controlador
public interface RepositorioCuentas {
    //guarda la cuenta entera: la cuenta, sus participantes con su saldo y sus gastos
    void guardar(CuentaCompartida cuenta);
    //borra la cuenta con sus participantes y sus gastos
    void borrar(String id);

    Optional<CuentaCompartida> buscarPorId(String id);

    Optional<CuentaCompartida> buscarPorNombre(String nombre);

    List<CuentaCompartida> todas();
}
