package gastos.repositorio;

import gastos.modelo.*;
import java.util.*;

public class RepositorioAlertasMemoria implements RepositorioAlertas{
	private final List<Alerta> alertas = new ArrayList<>();
	private final List<Notificacion> notificaciones = new ArrayList<>();
	@Override
	public void guardar(Alerta a) {
		alertas.add(a);
	}
	@Override
	public void guardar(Notificacion noti) {
		notificaciones.add(noti);
	}
	@Override
	public List<Alerta> alertas() {
		return new ArrayList<>(alertas);
	}
	@Override
	public List<Notificacion> notificaciones() {
		return new ArrayList<>(notificaciones);
	}
}
