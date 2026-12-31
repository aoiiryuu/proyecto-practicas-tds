package gastos.controlador;

import java.time.LocalDate;
import java.util.List;

import gastos.modelo.*;
import gastos.repositorio.RepositorioAlertas;

public class GestorAlertas {
	private final RepositorioAlertas repo;
	
	public GestorAlertas (RepositorioAlertas repo) { this.repo = repo; }

	public void crearAlerta(double limite, EstrategiaPeriodo periodo, Categoria categoria) {
		repo.guardar(new Alerta(limite,periodo,categoria));
	}
	
	public void comprobar(List<Gasto> gastos, LocalDate fecha) {
		repo.alertas().stream()
			.filter(a -> a.superada(gastos, fecha))
			.filter(a -> !yaAvisada(a, a.inicioPeriodo(fecha)))
			.forEach(a -> repo.guardar(new Notificacion(a, a.inicioPeriodo(fecha), "Superado: " + a + " (periodo desde " + a.inicioPeriodo(fecha) + ")")));
	}

	private boolean yaAvisada(Alerta a, LocalDate inicioPeriodo) {
		return repo.notificaciones().stream()
				.anyMatch(n -> n.getAlerta().getId().equals(a.getId()) && n.getInicioPeriodo().equals(inicioPeriodo));
	}
	
	public List<Alerta> getAlertas() { return repo.alertas(); }
	public List<Notificacion> getHistorial() { return repo.notificaciones(); }
}
