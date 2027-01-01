package gastos.modelo;

public class Participante {

    private final String nombre;
    private final double porcentaje;
    private double saldo = 0.0;

    Participante(String nombre, double porcentaje) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El participante debe tener un nombre");
        }
        if (porcentaje < 0 || !Double.isFinite(porcentaje)) {
            throw new IllegalArgumentException("El porcentaje no puede ser negativo");
        }
        this.nombre = nombre.trim();
        this.porcentaje = porcentaje;
    }
    
    //Getters
    
    public String getNombre() { 
    	return nombre; 
    }
    
    public double getPorcentaje() { 
    	return porcentaje; 
    }
    public double getSaldo() { 
    	return saldo; 
    }

    //devuelve true si al participante le deben dinero
    public boolean esAcreedor() { 
    	return saldo > CuentaCompartida.MARGEN; 
    }

    //devuelve true en caso de que el participante deba dinero
    public boolean esDeudor() { 
    	return saldo < -CuentaCompartida.MARGEN; 
    }

    void sumarSaldo(double importe) { 
    	saldo = CuentaCompartida.redondear(saldo + importe); 
    }
    
    void restarSaldo(double importe) { 
    	saldo = CuentaCompartida.redondear(saldo - importe);
    }

    @Override
    public String toString() { 
    	return String.format("%s (%.2f €)", 
    			nombre, 
    			saldo); 
    }
}
