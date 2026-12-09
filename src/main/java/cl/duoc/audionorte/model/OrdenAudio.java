package cl.duoc.audionorte.model;

public abstract class OrdenAudio implements Resumible {
    private final String codigo;
    private final String descripcion;
    private final int cantidadSesiones;
    private String estado;
    private final Artista artista;

    protected OrdenAudio(String codigo, String descripcion, int cantidadSesiones,
                         String estado, Artista artista) {
        if (codigo == null || !codigo.matches("AUD-\\d{4}")) {
            throw new IllegalArgumentException("El código debe tener formato AUD-0001.");
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }
        if (cantidadSesiones < 1 || cantidadSesiones > 100) {
            throw new IllegalArgumentException("La cantidad de sesiones debe estar entre 1 y 100.");
        }
        if (artista == null) {
            throw new IllegalArgumentException("Debe seleccionar un artista.");
        }
        validarEstado(estado);
        this.codigo = codigo.trim();
        this.descripcion = descripcion.trim();
        this.cantidadSesiones = cantidadSesiones;
        this.estado = estado;
        this.artista = artista;
    }

    private void validarEstado(String estado) {
        if (estado == null || !(estado.equals("Pendiente") || estado.equals("En proceso") || estado.equals("Finalizada"))) {
            throw new IllegalArgumentException("Estado no válido.");
        }
    }

    public void setEstado(String estado) {
        validarEstado(estado);
        this.estado = estado;
    }

    public String getCodigo() { return codigo; }
    public String getDescripcion() { return descripcion; }
    public int getCantidadSesiones() { return cantidadSesiones; }
    public String getEstado() { return estado; }
    public Artista getArtista() { return artista; }
    public String getReferenciaArtista() { return artista.getCodigo(); }

    public abstract String getTipo();
    public abstract double calcularValor();

    @Override
    public String toString() {
        return codigo + " | " + getTipo() + " | " + descripcion;
    }

}