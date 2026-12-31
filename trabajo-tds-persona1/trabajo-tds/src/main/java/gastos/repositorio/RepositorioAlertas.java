package gastos.repositorio;

import java.util.List;

import gastos.modelo.Alerta;
import gastos.modelo.Notificacion;

public interface RepositorioAlertas {
	void guardar(Alerta alerta);
	void guardar(Notificacion notificacion);
	List<Alerta> alertas();
	List<Notificacion> notificaciones();
}
