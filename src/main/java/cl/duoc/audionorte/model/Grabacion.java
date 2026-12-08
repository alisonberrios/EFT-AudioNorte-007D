package cl.duoc.audionorte.model;

public class Grabacion extends OrdenAudio {
    private final int cantidadPistas;
    private final String formatoGrabacion;

    public Grabacion(String codigo, String descripcion, int cantidadSesiones, String estado,
                     Artista artista, int cantidadPistas, String formatoGrabacion) {
        super(codigo, descripcion, cantidadSesiones, estado, artista);
        if (cantidadPistas < 1 || cantidadPistas > 500) {
            throw new IllegalArgumentException("La cantidad de pistas debe estar entre 1 y 500.");
        }
        if (formatoGrabacion == null || !(formatoGrabacion.equals("mono") || formatoGrabacion.equals("estereo"))) {
            throw new IllegalArgumentException("El formato debe ser mono o estereo.");
        }
        this.cantidadPistas = cantidadPistas;
        this.formatoGrabacion = formatoGrabacion;
    }

    public int getCantidadPistas() { return cantidadPistas; }
    public String getFormatoGrabacion() { return formatoGrabacion; }

    @Override
    public String getTipo() { return "Grabacion"; }

    @Override
    public double calcularValor() {
        double tarifa = formatoGrabacion.equals("mono") ? 50 : 150;
        return getCantidadSesiones() * cantidadPistas * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " - Grabacion: " + getDescripcion() + ", " + cantidadPistas
                + " pistas, formato " + formatoGrabacion + ". Valor: $" + (long) calcularValor();
    }
}
