package gastos.modelo;

import java.time.LocalDate;
import java.util.List;

public class Alerta {
    private final String id = java.util.UUID.randomUUID().toString();
    private final double limite;
    private final EstrategiaPeriodo periodo;
    private final Categoria categoria; // null = todas

    public Alerta(double limite, EstrategiaPeriodo periodo, Categoria categoria) {
        if (limite <= 0 || periodo == null) throw new IllegalArgumentException("Alerta no válida");
        this.limite = limite;
        this.periodo = periodo;
        this.categoria = categoria;
    }

    public boolean superada(List<Gasto> gastos, LocalDate fecha) {
        LocalDate ini = periodo.inicio(fecha), fin = periodo.fin(fecha);
        return gastos.stream()
                .filter(g -> !g.getFecha().isBefore(ini) && !g.getFecha().isAfter(fin))
                .filter(g -> categoria == null || categoria.equals(g.getCategoria()))
                .mapToDouble(Gasto::getCantidad)
                .sum() > limite;
    }
    public String getId() { return id; }
    public double getLimite() { return limite; }
    
    public LocalDate inicioPeriodo(LocalDate fecha) { return periodo.inicio(fecha); }
    public Categoria getCategoria() { return categoria; }

	@Override
	public String toString() {
		return "Límite " + periodo.nombre() + " de " + limite + " € en " + (categoria == null ? "todas las categorías" : categoria.getNombre());
	}
    
    
}
