package gastos.modelo;

import java.util.List;

public class Categoria {
    public static final List<Categoria> PREDEFINIDAS = List.of(
        new Categoria("Alimentación"),
        new Categoria("Transporte"),
        new Categoria("Entretenimiento"),
        new Categoria("Vivienda"),
        new Categoria("Salud"),
        new Categoria("Otros")
    );

    private final String nombre;
    public Categoria(String nombre) {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío");
        this.nombre = nombre.trim();
    }
    public String getNombre() { return nombre; }
    public boolean esPredefinida() { return PREDEFINIDAS.contains(this); }
    @Override public boolean equals(Object o) {
        return o instanceof Categoria && nombre.equalsIgnoreCase(((Categoria) o).nombre);
    }
    @Override public int hashCode() { return nombre.toLowerCase().hashCode(); }
    @Override public String toString() { return nombre; }
}
