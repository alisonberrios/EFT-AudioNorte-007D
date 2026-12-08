package cl.duoc.audionorte.dao;

import cl.duoc.audionorte.model.OrdenAudio;
import java.util.List;

public interface AudioDAO {
    List<OrdenAudio> obtenerTodos();
    void insertar(OrdenAudio audio);
    void actualizar(OrdenAudio audio);
    void eliminar(String codigo);
}
