package cl.duoc.audionorte.dao;

import cl.duoc.audionorte.conexion.ConexionBD;
import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.Grabacion;
import cl.duoc.audionorte.model.Mezcla;
import cl.duoc.audionorte.model.OrdenAudio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AudioNorteDAO implements AudioDAO {

    @Override
    public List<OrdenAudio> obtenerTodos() {
        List<OrdenAudio> lista = new ArrayList<>();
        String sql = "SELECT oa.codigo, oa.descripcion, oa.cantidad_sesiones, oa.estado, oa.tipo, " +
                "a.codigo_artista, a.nombre, a.correo, g.pistas, g.formato, m.genero, m.entrega " +
                "FROM orden_audio oa JOIN artista a ON oa.codigo_artista = a.codigo_artista " +
                "LEFT JOIN grabacion g ON oa.codigo = g.codigo " +
                "LEFT JOIN mezcla m ON oa.codigo = m.codigo ORDER BY oa.codigo";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet rs = sentencia.executeQuery()) {
            while (rs.next()) {
                Artista artista = new Artista(rs.getString("codigo_artista"),
                        rs.getString("nombre"), rs.getString("correo"));
                String tipo = rs.getString("tipo");
                if (tipo.equals("Grabacion")) {
                    lista.add(new Grabacion(rs.getString("codigo"), rs.getString("descripcion"),
                            rs.getInt("cantidad_sesiones"), rs.getString("estado"), artista,
                            rs.getInt("pistas"), rs.getString("formato")));
                } else if (tipo.equals("Mezcla")) {
                    lista.add(new Mezcla(rs.getString("codigo"), rs.getString("descripcion"),
                            rs.getInt("cantidad_sesiones"), rs.getString("estado"), artista,
                            rs.getString("genero"), rs.getString("entrega")));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener las solicitudes desde MySQL.", e);
        }
    }

    @Override
    public void insertar(OrdenAudio audio) {
        String sqlOrden = "INSERT INTO orden_audio (codigo, descripcion, cantidad_sesiones, estado, tipo, codigo_artista) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlGrabacion = "INSERT INTO grabacion (codigo, pistas, formato) VALUES (?, ?, ?)";
        String sqlMezcla = "INSERT INTO mezcla (codigo, genero, entrega) VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                verificarLimiteArtista(conexion, audio.getArtista().getCodigo(), null);
                try (PreparedStatement ps = conexion.prepareStatement(sqlOrden)) {
                    ps.setString(1, audio.getCodigo());
                    ps.setString(2, audio.getDescripcion());
                    ps.setInt(3, audio.getCantidadSesiones());
                    ps.setString(4, audio.getEstado());
                    ps.setString(5, audio.getTipo());
                    ps.setString(6, audio.getArtista().getCodigo());
                    ps.executeUpdate();
                }
                if (audio instanceof Grabacion g) {
                    try (PreparedStatement ps = conexion.prepareStatement(sqlGrabacion)) {
                        ps.setString(1, g.getCodigo());
                        ps.setInt(2, g.getCantidadPistas());
                        ps.setString(3, g.getFormatoGrabacion());
                        ps.executeUpdate();
                    }
                } else if (audio instanceof Mezcla m) {
                    try (PreparedStatement ps = conexion.prepareStatement(sqlMezcla)) {
                        ps.setString(1, m.getCodigo());
                        ps.setString(2, m.getGeneroMezcla());
                        ps.setString(3, m.getTipoEntrega());
                        ps.executeUpdate();
                    }
                } else {
                    throw new IllegalArgumentException("Tipo de solicitud no compatible.");
                }
                conexion.commit();
            } catch (Exception e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la solicitud. Verifique que el código no esté duplicado.", e);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new PersistenciaException("No fue posible completar el registro.", e);
        }
    }

    @Override
    public void actualizar(OrdenAudio audio) {
        String sqlOrden = "UPDATE orden_audio SET descripcion = ?, cantidad_sesiones = ?, estado = ?, codigo_artista = ? WHERE codigo = ?";
        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                verificarLimiteArtista(conexion, audio.getArtista().getCodigo(), audio.getCodigo());
                try (PreparedStatement ps = conexion.prepareStatement(sqlOrden)) {
                    ps.setString(1, audio.getDescripcion());
                    ps.setInt(2, audio.getCantidadSesiones());
                    ps.setString(3, audio.getEstado());
                    ps.setString(4, audio.getArtista().getCodigo());
                    ps.setString(5, audio.getCodigo());
                    if (ps.executeUpdate() == 0) {
                        throw new PersistenciaException("No existe una solicitud con ese código.");
                    }
                }
                if (audio instanceof Grabacion g) {
                    try (PreparedStatement ps = conexion.prepareStatement("UPDATE grabacion SET pistas = ?, formato = ? WHERE codigo = ?")) {
                        ps.setInt(1, g.getCantidadPistas());
                        ps.setString(2, g.getFormatoGrabacion());
                        ps.setString(3, g.getCodigo());
                        ps.executeUpdate();
                    }
                } else if (audio instanceof Mezcla m) {
                    try (PreparedStatement ps = conexion.prepareStatement("UPDATE mezcla SET genero = ?, entrega = ? WHERE codigo = ?")) {
                        ps.setString(1, m.getGeneroMezcla());
                        ps.setString(2, m.getTipoEntrega());
                        ps.setString(3, m.getCodigo());
                        ps.executeUpdate();
                    }
                }
                conexion.commit();
            } catch (Exception e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la solicitud.", e);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new PersistenciaException("No fue posible completar la actualización.", e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sql = "DELETE FROM orden_audio WHERE codigo = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe una solicitud con ese código.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la solicitud.", e);
        }
    }

    private void verificarLimiteArtista(Connection conexion, String codigoArtista, String codigoExcluir)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM orden_audio WHERE codigo_artista = ?";
        if (codigoExcluir != null) sql += " AND codigo <> ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigoArtista);
            if (codigoExcluir != null) ps.setString(2, codigoExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) >= 5) {
                    throw new IllegalArgumentException("El artista ya tiene el máximo de cinco solicitudes.");
                }
            }
        }
    }
}
