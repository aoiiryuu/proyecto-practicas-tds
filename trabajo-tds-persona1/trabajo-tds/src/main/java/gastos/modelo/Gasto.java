package gastos.modelo;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class Gasto {
    private final String id;
    private double cantidad;
    private LocalDate fecha;
    private Categoria categoria;

    public Gasto(double cantidad, LocalDate fecha, Categoria categoria) {
        this(UUID.randomUUID().toString(), cantidad, fecha, categoria);
    }
    public Gasto(String id, double cantidad, LocalDate fecha, Categoria categoria) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("El id no puede estar vacío");
        this.id = id;
        actualizar(cantidad, fecha, categoria);
    }
    public void actualizar(double cantidad, LocalDate fecha, Categoria categoria) {
        if (cantidad <= 0 || !Double.isFinite(cantidad)) throw new IllegalArgumentException("La cantidad debe ser positiva");
        this.cantidad = cantidad;
        this.fecha = Objects.requireNonNull(fecha, "La fecha es obligatoria");
        this.categoria = Objects.requireNonNull(categoria, "La categoría es obligatoria");
    }
    public String getId() { return id; }
    public double getCantidad() { return cantidad; }
    public LocalDate getFecha() { return fecha; }
    public Categoria getCategoria() { return categoria; }
    @Override public boolean equals(Object o) {
        return o instanceof Gasto g && id.equals(g.id);
    }
    @Override public int hashCode() { return id.hashCode(); }
}
