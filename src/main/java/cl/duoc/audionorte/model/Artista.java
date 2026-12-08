package cl.duoc.audionorte.model;

public class Artista {
    private final String codigo;
    private final String nombre;
    private final String correo;

    public Artista(String codigo, String nombre, String correo) {
        if (codigo == null || !codigo.matches("ENT-\\d{4}")) {
            throw new IllegalArgumentException("El código del artista debe tener formato ENT-0001.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del artista es obligatorio.");
        }
        if (correo == null || !correo.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("El correo del artista no tiene un formato válido.");
        }
        this.codigo = codigo.trim();
        this.nombre = nombre.trim();
        this.correo = correo.trim();
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }

    @Override
    public String toString() { return nombre + " (" + codigo + ")"; }
}
