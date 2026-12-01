package cl.duoc.audionorte.model;

public class Mezcla extends OrdenAudio{

    private final String generoMezcla;
    private final String tipoEntrega;


    public Mezcla(String codigo, String descripcion, int cantidadSesiones, String referenciaArtista, String estado, String generoMezcla, String tipoEntrega) {
        super(codigo, descripcion, cantidadSesiones, referenciaArtista, estado);

        this.generoMezcla = generoMezcla;
        this.tipoEntrega = tipoEntrega;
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
