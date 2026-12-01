package cl.duoc.audionorte.model;

public class Grabacion extends OrdenAudio {
    private final int cantidadPistas;
    private final int formatoGrabacion;


    public Grabacion(String codigo, String descripcion, int cantidadSesiones, String referenciaArtista, String estado, int cantidadPistas, int formatoGrabacion) {
        super(codigo, descripcion, cantidadSesiones, referenciaArtista, estado);

        this.cantidadPistas = cantidadPistas;
        this.formatoGrabacion = formatoGrabacion;
    }

    @Override
    public String getTipo() {
        return "";
    }

    @Override
    public double CalcularValorFinal() {
        return 0;
    }
}
