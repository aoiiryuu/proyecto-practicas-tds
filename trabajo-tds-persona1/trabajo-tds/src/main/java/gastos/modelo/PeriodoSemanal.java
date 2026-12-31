package gastos.modelo;

import java.time.DayOfWeek;
import java.time.LocalDate;

public class PeriodoSemanal implements EstrategiaPeriodo {
    @Override public LocalDate inicio(LocalDate f) { return f.with(DayOfWeek.MONDAY); }
    @Override public LocalDate fin(LocalDate f) { return f.with(DayOfWeek.SUNDAY); }
	@Override
	public String nombre() {
		return "semanal";
	}
}
