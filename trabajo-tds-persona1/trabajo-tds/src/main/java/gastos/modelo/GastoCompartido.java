package gastos.modelo;

import java.time.LocalDate;

public class GastoCompartido extends Gasto {

    private Participante pagador;

    public GastoCompartido(double cantidad, LocalDate fecha, Categoria categoria, Participante pagador) {
        super(cantidad, fecha, categoria);
        comprobarPagador(pagador);
        this.pagador = pagador;
    }

    public GastoCompartido(String id, double cantidad, LocalDate fecha, Categoria categoria, Participante pagador) {
        super(id, cantidad, fecha, categoria);
        comprobarPagador(pagador);
        this.pagador = pagador;
    }

    //Getter/Setter
    
    public Participante getPagador() { 
    	return pagador; 
    }

    void setPagador(Participante pagador) {
        comprobarPagador(pagador);
        this.pagador = pagador;
    }

    private static void comprobarPagador(Participante pagador) {
        if (pagador == null) {
            throw new IllegalArgumentException("El gasto compartido necesita un pagador");
        }
    }
}
