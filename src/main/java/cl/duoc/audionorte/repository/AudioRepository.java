package cl.duoc.audionorte.repository;

import cl.duoc.audionorte.dao.ArtistaDAO;
import cl.duoc.audionorte.dao.AudioDAO;
import cl.duoc.audionorte.dao.AudioNorteDAO;
import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.OrdenAudio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AudioRepository {

    private final AudioDAO audioDAO;
    private final ArtistaDAO artistaDAO;
    private final List<OrdenAudio> cacheOrdenes = new ArrayList<>();

    public AudioRepository() {
        this(new AudioNorteDAO(), new ArtistaDAO());
    }

    public AudioRepository(AudioDAO audioDAO, ArtistaDAO artistaDAO) {
        this.audioDAO = audioDAO;
        this.artistaDAO = artistaDAO;
    }

    public List<OrdenAudio> obtenerTodos() {
        List<OrdenAudio> lista = audioDAO.obtenerTodos();
        cacheOrdenes.clear();
        cacheOrdenes.addAll(lista);
        return Collections.unmodifiableList(cacheOrdenes);
    }

    public OrdenAudio buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        if (cacheOrdenes.isEmpty()) {
            obtenerTodos();
        }
        for (OrdenAudio orden : cacheOrdenes) {
            if (orden.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return orden;
            }
        }
        return null;
    }

    public void insertar(OrdenAudio orden) {
        audioDAO.insertar(orden);
        cacheOrdenes.add(orden);
    }

    public void actualizar(OrdenAudio orden) {
        audioDAO.actualizar(orden);
        for (int i = 0; i < cacheOrdenes.size(); i++) {
            if (cacheOrdenes.get(i).getCodigo().equalsIgnoreCase(orden.getCodigo())) {
                cacheOrdenes.set(i, orden);
                return;
            }
        }
        cacheOrdenes.add(orden);
    }

    public void eliminar(String codigo) {
        audioDAO.eliminar(codigo);
        cacheOrdenes.removeIf(o -> o.getCodigo().equalsIgnoreCase(codigo));
    }

    public List<Artista> obtenerArtistas() {
        return artistaDAO.obtenerTodos();
    }

    public void registrarArtista(Artista artista){
        artistaDAO.insertar(artista);
    }

    public Artista buscarArtista(String criterio) {
        if (criterio == null || criterio.isBlank()) {
            return null;
        }
        String texto = criterio.trim();
        Artista porCodigo = artistaDAO.buscarPorCodigo(texto.toUpperCase());
        if (porCodigo != null) {
            return porCodigo;
        }
        for (Artista a : artistaDAO.obtenerTodos()) {
            if (a.getCodigo().equalsIgnoreCase(texto)
                    || a.getNombre().equalsIgnoreCase(texto)
                    || a.toString().equalsIgnoreCase(texto)) {
                return a;
            }
        }
        return null;
    }

    public double calcularValorTotal() {
        double total = 0;
        for (OrdenAudio orden : cacheOrdenes) {
            total += orden.calcularValor();
        }
        return total;
    }
}
