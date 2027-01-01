package gastos.importacion;

import gastos.modelo.Categoria;
import gastos.modelo.CuentaCompartida;
import gastos.modelo.Gasto;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

//pasa los gastos importados a Gasto y CuentaCompartida
public class ConversorGastosImportados {
	//nombre con el que el csv del banco se refiere al usuario
    public static final String USUARIO = "Me";
    //nombre de categoria -> categoria
    private final Function<String, Categoria> resolverCategoria;

    public ConversorGastosImportados(Function<String, Categoria> resolverCategoria) {
        if (resolverCategoria == null)
            throw new IllegalArgumentException("Hace falta una forma de obtener las categorías");
        this.resolverCategoria = resolverCategoria;
    }

    //convierte los gastos de la cuenta personal en Gasto
    public List<Gasto> gastosPersonales(List<GastoImportado> importados) {
        return importados.stream()
                .filter(GastoImportado::esPersonal)
                .map(g -> new Gasto(g.cantidad(), g.fecha().toLocalDate(), resolverCategoria.apply(g.categoria())))
                .toList();
    }

    //gastos compartidos agrupados por el nombre de la cuenta, en el orden del fichero
    public Map<String, List<GastoImportado>> gastosPorCuenta(List<GastoImportado> importados) {
        return importados.stream()
                .filter(g -> !g.esPersonal())
                .collect(Collectors.groupingBy(GastoImportado::cuenta, LinkedHashMap::new, Collectors.toList()));
    }

    public List<CuentaCompartida> cargarEnCuentas(List<GastoImportado> importados, Function<String, Optional<CuentaCompartida>> cuentasExistentes) {
        Map<CuentaCompartida, List<GastoImportado>> destino = new LinkedHashMap<>();
        List<CuentaCompartida> nuevas = new ArrayList<>();
        gastosPorCuenta(importados).forEach((nombreCuenta, gastos) -> {
            Optional<CuentaCompartida> existente = cuentasExistentes.apply(nombreCuenta);
            CuentaCompartida cuenta;
            if (existente.isPresent()) {
                cuenta = existente.get();
            } else {
                cuenta = CuentaCompartida.equitativa(nombreCuenta, participantes(gastos));
                nuevas.add(cuenta);
            }
            comprobarPagadores(cuenta, gastos);
            destino.put(cuenta, gastos);
        });
        destino.forEach((cuenta, gastos) ->
                gastos.forEach(g -> cuenta.registrarGasto(g.cantidad(), g.fecha().toLocalDate(),
                        resolverCategoria.apply(g.categoria()), g.pagador())));
        return nuevas;
    }

    List<String> participantes(List<GastoImportado> gastosDeUnaCuenta) {
        List<String> nombres = new ArrayList<>();
        nombres.add(USUARIO);
        for (GastoImportado g : gastosDeUnaCuenta) {
            boolean yaEsta = nombres.stream().anyMatch(n -> n.equalsIgnoreCase(g.pagador()));
            if (!yaEsta)
                nombres.add(g.pagador());
        }
        return nombres;
    }

    //si la cuenta ya existia, todos los pagadores tienen que estar en ella
    private void comprobarPagadores(CuentaCompartida cuenta, List<GastoImportado> gastos) {
        List<String> desconocidos = gastos.stream()
                .map(GastoImportado::pagador)
                .filter(p -> cuenta.getParticipante(p).isEmpty())
                .distinct()
                .toList();
        if (!desconocidos.isEmpty())
            throw new ImportacionException("La cuenta '" + cuenta.getNombre()
                    + "' ya existe y no incluye a: " + desconocidos
                    + ". Los participantes de una cuenta no se pueden cambiar.");
    }
}
