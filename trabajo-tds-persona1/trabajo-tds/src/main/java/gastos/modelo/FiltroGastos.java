package gastos.modelo;

import java.time.LocalDate;
import java.time.Month;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

public class FiltroGastos {
    private final Set<Month> meses = EnumSet.noneOf(Month.class);
    private LocalDate fechaDesde;
    private LocalDate fechaHasta;
    private final Set<Categoria> categorias = new HashSet<>();

    public FiltroGastos porMes(Month mes) {
        if (mes != null) meses.add(mes);
        return this;
    }

    public FiltroGastos porMeses(Collection<Month> meses) {
        if (meses != null) {
            meses.stream().filter(Objects::nonNull).forEach(this.meses::add);
        }
        return this;
    }

    public FiltroGastos desde(LocalDate fechaDesde) {
        if (fechaDesde != null && fechaHasta != null && fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la de fin");
        }
        this.fechaDesde = fechaDesde;
        return this;
    }

    public FiltroGastos hasta(LocalDate fechaHasta) {
        if (fechaDesde != null && fechaHasta != null && fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la de fin");
        }
        this.fechaHasta = fechaHasta;
        return this;
    }

    public FiltroGastos porCategoria(Categoria categoria) {
        if (categoria != null) categorias.add(categoria);
        return this;
    }

    public FiltroGastos porCategorias(Collection<Categoria> categorias) {
        if (categorias != null) {
            categorias.stream().filter(Objects::nonNull).forEach(this.categorias::add);
        }
        return this;
    }

    public Predicate<Gasto> aPredicado() {
        Predicate<Gasto> predicado = g -> true;
        if (!meses.isEmpty()) {
            predicado = predicado.and(g -> meses.contains(g.getFecha().getMonth()));
        }
        if (fechaDesde != null) {
            predicado = predicado.and(g -> !g.getFecha().isBefore(fechaDesde));
        }
        if (fechaHasta != null) {
            predicado = predicado.and(g -> !g.getFecha().isAfter(fechaHasta));
        }
        if (!categorias.isEmpty()) {
            predicado = predicado.and(g -> categorias.contains(g.getCategoria()));
        }
        return predicado;
    }

    public List<Gasto> aplicar(List<Gasto> gastos) {
        Objects.requireNonNull(gastos);
        return gastos.stream().filter(aPredicado()).toList();
    }
}
