package cl.duoc.audionorte.dao;

import cl.duoc.audionorte.conexion.ConexionBD;
import cl.duoc.audionorte.model.Artista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ArtistaDAO {
    public List<Artista> obtenerTodos() {
        List<Artista> artistas = new ArrayList<>();
        String sql = "SELECT codigo_artista, nombre, correo FROM artista ORDER BY nombre";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                artistas.add(new Artista(rs.getString("codigo_artista"),
                        rs.getString("nombre"), rs.getString("correo")));
            }
            return artistas;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los artistas.", e);
        }
    }

    public Artista buscarPorCodigo(String codigo) {
        String sql = "SELECT codigo_artista, nombre, correo FROM artista WHERE codigo_artista = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Artista(rs.getString("codigo_artista"),
                            rs.getString("nombre"), rs.getString("correo"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible buscar el artista.", e);
        }
    }

    public void insertar(Artista artista) {
        String sql = "INSERT INTO artista (codigo_artista, nombre, correo) VALUES (?, ?, ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, artista.getCodigo());
            ps.setString(2, artista.getNombre());
            ps.setString(3, artista.getCorreo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el artista. Revise que el código y correo no estén repetidos.", e);
        }
    }
}