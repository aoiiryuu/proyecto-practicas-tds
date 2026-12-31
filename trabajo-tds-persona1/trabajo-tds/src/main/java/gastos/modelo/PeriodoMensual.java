package gastos.modelo;

import java.time.LocalDate;

public class PeriodoMensual implements EstrategiaPeriodo{

	@Override
	public LocalDate inicio(LocalDate fecha) {
		return fecha.withDayOfMonth(1);
	}

	@Override
	public LocalDate fin(LocalDate fecha) {
		return fecha.withDayOfMonth(fecha.lengthOfMonth());
	}

	@Override
	public String nombre() {
		return "mensual";
	}

}
