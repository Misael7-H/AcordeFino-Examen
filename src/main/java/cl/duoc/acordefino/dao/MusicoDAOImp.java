package cl.duoc.acordefino.dao;

import cl.duoc.acordefino.conexion.ConexionBD;
import cl.duoc.acordefino.model.Musico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MusicoDAOImp implements MusicoDAO {

    @Override
    public List<Musico> obtenerTodos() throws PersistenciaException {
        List<Musico> musicos = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM musico ORDER BY nombre_completo";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                musicos.add(new Musico(resultado.getString("rut"),
                        resultado.getString("nombre_completo"),
                        resultado.getString("telefono")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo leer la lista de músicos: " + e.getMessage(), e);
        }
        return musicos;
    }

    @Override
    public void insertar(Musico musico) throws PersistenciaException {
        String sql = "INSERT INTO musico (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setString(1, musico.getRut());
            sentencia.setString(2, musico.getNombreCompleto());
            sentencia.setString(3, musico.getTelefono());

            if (sentencia.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo registrar al músico " + musico.getRut() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar al músico: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existe(String rut) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM musico WHERE rut = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setString(1, rut);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() && resultado.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar el músico: " + e.getMessage(), e);
        }
    }
}
