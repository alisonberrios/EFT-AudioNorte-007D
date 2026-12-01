package cl.duoc.audionorte.model;

public abstract class OrdenAudio {
    private final String codigo;
    private final String descripcion;
    private final int cantidadSesiones;
    private final String estado;
    private final String referenciaArtista;

    protected OrdenAudio(String codigo, String descripcion, int cantidadSesiones, String referenciaArtista, String estado) {

        this.codigo = codigo.trim();
        this.descripcion = descripcion.trim();
        this.cantidadSesiones = cantidadSesiones;
        this.referenciaArtista = referenciaArtista;
        this.estado = estado;


    }
    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getCantidadSesiones() {return cantidadSesiones;}

    public String getEstado() {return estado;}

    public String getReferenciaArtista() {return referenciaArtista;}

    public abstract String getTipo();

    public abstract double CalcularValorFinal();


    @Override
    public String toString() {
        return "OrdenAudio" + "|" + codigo + "|" + descripcion;
    }

}
