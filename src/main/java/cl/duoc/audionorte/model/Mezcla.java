package cl.duoc.audionorte.model;

public class Mezcla extends OrdenAudio {
    private final String generoMezcla;
    private final String tipoEntrega;

    public Mezcla(String codigo, String descripcion, int cantidadSesiones, String estado,
                  Artista artista, String generoMezcla, String tipoEntrega) {
        super(codigo, descripcion, cantidadSesiones, estado, artista);
        if (generoMezcla == null || !(generoMezcla.equals("voz") || generoMezcla.equals("instrumental"))) {
            throw new IllegalArgumentException("El género debe ser voz o instrumental.");
        }
        if (tipoEntrega == null || !(tipoEntrega.equals("digital") || tipoEntrega.equals("masterizada"))) {
            throw new IllegalArgumentException("La entrega debe ser digital o masterizada.");
        }
        this.generoMezcla = generoMezcla;
        this.tipoEntrega = tipoEntrega;
    }

    public String getGeneroMezcla() { return generoMezcla; }
    public String getTipoEntrega() { return tipoEntrega; }

    @Override
    public String getTipo() { return "Mezcla"; }

    @Override
    public double calcularValor() {
        double tarifaGenero = generoMezcla.equals("voz") ? 2000 : 3500;
        double recargoEntrega = tipoEntrega.equals("masterizada") ? 500 : 0;
        return getCantidadSesiones() * (tarifaGenero + recargoEntrega);
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " - Mezcla: " + getDescripcion() + ", género " + generoMezcla
                + ", entrega " + tipoEntrega + ". Valor: $" + (long) calcularValor();
    }
}
