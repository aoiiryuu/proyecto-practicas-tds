package gastos.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class CuentaCompartida {

    //si dos cantidades difieren por 0.005 las consideramos iguales
    public static final double MARGEN = 0.005;

    //margen usado a la hora de comprobar si la suma de 2 porcentajes da 100%
    private static final double MARGEN_PORCENTAJE = 0.001;

    private final String id;
    private final String nombre;
    private final List<Participante> participantes;
    private final List<GastoCompartido> gastos = new ArrayList<>();

    public CuentaCompartida(String nombre, Map<String, Double> porcentajes) {
        this(UUID.randomUUID().toString(), nombre, porcentajes);
    }

    public CuentaCompartida(String id, String nombre, Map<String, Double> porcentajes) {
        if (id == null || id.isBlank()) 
        	throw new IllegalArgumentException("La cuenta debe tener id");
        if (nombre == null || nombre.isBlank()) 
        	throw new IllegalArgumentException("La cuenta necesita tener un nombre");
        if (porcentajes == null || porcentajes.size() < 2) {
            throw new IllegalArgumentException("Una cuenta compartida necesita al menos dos participantes");
        }
        long distintos = porcentajes.keySet().stream()
                .map(n -> n == null ? "" : n.trim().toLowerCase())
                .distinct()
                .count();
        if (distintos != porcentajes.size()) {
            throw new IllegalArgumentException("No puede haber dos participantes con el mismo nombre");
        }
        if (porcentajes.values().stream().anyMatch(p -> p == null)) {
            throw new IllegalArgumentException("Falta el porcentaje de algun participante");
        }
        
        double suma = porcentajes.values().stream()
                .mapToDouble(Double::doubleValue)
                .sum();
        if ( Math.abs(suma - 100) > MARGEN_PORCENTAJE) {
            throw new IllegalArgumentException("Los porcentajes deben sumar 100 (ahora suman " + suma + ")");
        }

        this.id = id;
        this.nombre = nombre.trim();
        this.participantes = porcentajes.entrySet().stream()
                .map(e -> new Participante(e.getKey(), e.getValue()))
                .toList();            // lista inmutable
    }

    //crea una cuenta con reparto equitativo
    public static CuentaCompartida equitativa(String nombre, List<String> nombres) {
        if (nombres == null || nombres.isEmpty()) {
            throw new IllegalArgumentException("Hay que indicar los participantes");
        }
        double porcentaje = 100.0 / nombres.size();
        Map<String, Double> porcentajes = new LinkedHashMap<>();
        nombres.forEach(n -> porcentajes.put(n, porcentaje));
        if (porcentajes.size() != nombres.size()) {   // el mapa tiene un nombre repetido
            throw new IllegalArgumentException("No puede haber dos participantes con el mismo nombre");
        }
        return new CuentaCompartida(nombre, porcentajes);
    }

    //redondea una cantidad a centimos
    public static double redondear(double cantidad) {
        return Math.round(cantidad * 100) / 100.0;
    }

    // REPARTO
    
    //calcula cuanto le toca pagar a cada participante de un gasto
    public Map<Participante, Double> repartir(double cantidad, Participante pagador) {
        comprobarParticipante(pagador);
        Map<Participante, Double> partes = new LinkedHashMap<>();
        participantes.stream()
                .filter(p -> p != pagador)
                .forEach(p -> partes.put(p, redondear(cantidad * p.getPorcentaje() / 100)));
        double resto = partes.values().stream().mapToDouble(Double::doubleValue).sum();
        partes.put(pagador, redondear(cantidad - resto));
        return partes;
    }

    //aplica y elimina gastos dependiendo del signo
    
    private void aplicar(GastoCompartido gasto, int signo) {
        double cantidad = gasto.getCantidad();
        gasto.getPagador().sumarSaldo(cantidad * signo);
        repartir(cantidad, gasto.getPagador())
                .forEach((participante, parte) -> participante.restarSaldo(parte * signo));
    }

    // GASTOS

    //crear gasto
    public GastoCompartido registrarGasto(double cantidad, LocalDate fecha, Categoria categoria, String nombrePagador) {
        GastoCompartido gasto = new GastoCompartido(cantidad, fecha, categoria, participanteObligatorio(nombrePagador));
        registrarGasto(gasto);
        return gasto;
    }

    //registra un gasto y actualiza los saldos
    public void registrarGasto(GastoCompartido gasto) {
        if (gasto == null) 
        	throw new IllegalArgumentException("El gasto es obligatorio");
        comprobarParticipante(gasto.getPagador());
        if (gastos.contains(gasto)) 
        	throw new IllegalArgumentException("El gasto ya está en la cuenta");
        aplicar(gasto, +1);
        gastos.add(gasto);
    }

    //quitar un gasto y actualizar saldos
    public void eliminarGasto(GastoCompartido gasto) {
        if (!gastos.contains(gasto)) 
        	throw new IllegalArgumentException("El gasto no pertenece a la cuenta");
        aplicar(gasto, -1);
        gastos.remove(gasto);
    }

    //editar un gasto de la cuenta, recalculado saldos
    public void editarGasto(GastoCompartido gasto, double cantidad, LocalDate fecha, Categoria categoria, String nombrePagador) {
        if (!gastos.contains(gasto)) 
        	throw new IllegalArgumentException("El gasto no pertenece a la cuenta");
        Participante nuevoPagador = participanteObligatorio(nombrePagador);
        aplicar(gasto, -1);                              // quitar gasto antiguo
        try {
            gasto.actualizar(cantidad, fecha, categoria);  //valida
        } catch (RuntimeException e) {
            aplicar(gasto, +1);                          // si los datos no son validos se deja como estaba
            throw e;
        }
        gasto.setPagador(nuevoPagador);
        aplicar(gasto, +1);                              // aplicar el gasto nuevo
    }


    public Optional<Participante> getParticipante(String nombrePersona) {
        if (nombrePersona == null) 
        	return Optional.empty();
        return participantes.stream()
                .filter(p -> p.getNombre().equalsIgnoreCase(nombrePersona.trim()))
                .findFirst();
    }

    public Optional<GastoCompartido> buscarGasto(String idGasto) {
        return gastos.stream().filter(g -> g.getId().equals(idGasto)).findFirst();
    }

    public double getSaldo(String nombrePersona) {
        return participanteObligatorio(nombrePersona).getSaldo();
    }

    // saldo de cada participante en el orden en que se crearon
    public Map<String, Double> getSaldos() {
        return participantes.stream()
                .collect(Collectors.toMap(Participante::getNombre, Participante::getSaldo,
                        (a, b) -> a, LinkedHashMap::new));
    }

    public double getTotalGastado() {
        return redondear(gastos.stream().mapToDouble(Gasto::getCantidad).sum());
    }

    // devulve true si todos los participantes tienen el mismo porcentje
    public boolean esEquitativa() {
        double primero = participantes.get(0).getPorcentaje();
        return participantes.stream().allMatch(p -> Math.abs(p.getPorcentaje() - primero) < MARGEN_PORCENTAJE);
    }

    // gastos ordenados por fecha del mas reciente al mas antiguo
    public List<GastoCompartido> getGastosOrdenados() {
        return gastos.stream()
                .sorted((a, b) -> b.getFecha().compareTo(a.getFecha()))
                .toList();
    }

    public List<GastoCompartido> getGastos() { 
    	return Collections.unmodifiableList(gastos); 
    }
    
    public List<Participante> getParticipantes() { 
    	return participantes; 
    }
    
    public String getNombre() { 
    	return nombre; 
    }
    
    public String getId() { 
    	return id; 
    }

    @Override
    public String toString() { 
    	return nombre; 
    }

    private Participante participanteObligatorio(String nombrePersona) {
        return getParticipante(nombrePersona).orElseThrow(() ->
                new IllegalArgumentException("'" + nombrePersona + "' no pertenece a la cuenta " + nombre));
    }

    private void comprobarParticipante(Participante participante) {
        if (participante == null || participantes.stream().noneMatch(p -> p == participante)) {
            throw new IllegalArgumentException("El pagador no pertenece a la cuenta " + nombre);
        }
    }
}
