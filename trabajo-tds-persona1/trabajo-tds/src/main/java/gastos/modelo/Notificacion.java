package gastos.modelo;

import java.time.LocalDate;

public class Notificacion {
    private final Alerta alerta;
    private final LocalDate inicioPeriodo;
    private final String mensaje;
    private boolean leida;

    public Notificacion(Alerta alerta, LocalDate inicioPeriodo, String mensaje) {
        this.alerta = alerta;
        this.inicioPeriodo = inicioPeriodo;
        this.mensaje = mensaje;
    }
    public Alerta getAlerta() { return alerta; }
    public LocalDate getInicioPeriodo() { return inicioPeriodo; }
    public String getMensaje() { return mensaje; }
    public boolean isLeida() { return leida; }
    public void marcarLeida() { leida = true; }
}
