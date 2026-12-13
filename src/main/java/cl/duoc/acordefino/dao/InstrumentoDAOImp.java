package cl.duoc.acordefino.dao;

import cl.duoc.acordefino.conexion.ConexionBD;
import cl.duoc.acordefino.model.EstadoOrden;
import cl.duoc.acordefino.model.Guitarra;
import cl.duoc.acordefino.model.Instrumento;
import cl.duoc.acordefino.model.Musico;
import cl.duoc.acordefino.model.Saxofon;
import cl.duoc.acordefino.model.Violin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación con MySQL. Todas las sentencias son parametrizadas.
 * La tabla instrumento guarda los datos comunes; guitarra, violin y saxofon guardan los propios.
 */
public class InstrumentoDAOImp implements InstrumentoDAO {

    private static final String SQL_SELECT =
            "SELECT i.id_instrumento, i.codigo_orden, i.marca, i.modelo, i.anio_fabricacion, "
          + "       e.nombre AS estado, t.nombre AS tipo, "
          + "       m.rut, m.nombre_completo, m.telefono, "
          + "       g.tipo_guitarra, g.cantidad_cuerdas, "
          + "       v.tamano_fraccional, v.madera_tapa, "
          + "       s.afinacion, s.zapatillas "
          + "FROM instrumento i "
          + "JOIN estado_orden e ON e.id_estado = i.id_estado "
          + "JOIN tipo_instrumento t ON t.id_tipo = i.id_tipo "
          + "JOIN musico m ON m.rut = i.rut_musico "
          + "LEFT JOIN guitarra g ON g.id_instrumento = i.id_instrumento "
          + "LEFT JOIN violin v ON v.id_instrumento = i.id_instrumento "
          + "LEFT JOIN saxofon s ON s.id_instrumento = i.id_instrumento "
          + "ORDER BY i.id_instrumento";

    @Override
    public List<Instrumento> obtenerTodos() throws PersistenciaException {
        List<Instrumento> instrumentos = new ArrayList<>();

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(SQL_SELECT);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                instrumentos.add(mapear(resultado));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo leer la lista de instrumentos: " + e.getMessage(), e);
        }
        return instrumentos;
    }

    private Instrumento mapear(ResultSet rs) throws SQLException, PersistenciaException {
        int id = rs.getInt("id_instrumento");
        String codigo = rs.getString("codigo_orden");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio_fabricacion");
        EstadoOrden estado = EstadoOrden.desdeNombre(rs.getString("estado"));
        Musico musico = new Musico(rs.getString("rut"), rs.getString("nombre_completo"),
                rs.getString("telefono"));
        String tipo = rs.getString("tipo");

        if (Guitarra.TIPO.equals(tipo)) {
            return new Guitarra(id, codigo, marca, modelo, anio, estado, musico,
                    rs.getString("tipo_guitarra"), rs.getInt("cantidad_cuerdas"));
        } else if (Violin.TIPO.equals(tipo)) {
            return new Violin(id, codigo, marca, modelo, anio, estado, musico,
                    rs.getString("tamano_fraccional"), rs.getString("madera_tapa"));
        } else if (Saxofon.TIPO.equals(tipo)) {
            return new Saxofon(id, codigo, marca, modelo, anio, estado, musico,
                    rs.getString("afinacion"), rs.getInt("zapatillas"));
        }
        throw new PersistenciaException("Tipo de instrumento desconocido en la base de datos: " + tipo);
    }

    @Override
    public void insertar(Instrumento instrumento) throws PersistenciaException {
        String sql = "INSERT INTO instrumento "
                + "(codigo_orden, marca, modelo, anio_fabricacion, id_estado, rut_musico, id_tipo) "
                + "VALUES (?, ?, ?, ?, ?, ?, (SELECT id_tipo FROM tipo_instrumento WHERE nombre = ?))";

        Connection cnx = null;
        try {
            cnx = ConexionBD.getConnection();
            cnx.setAutoCommit(false);

            try (PreparedStatement sentencia = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                sentencia.setString(1, instrumento.getCodigoOrden());
                sentencia.setString(2, instrumento.getMarca());
                sentencia.setString(3, instrumento.getModelo());
                sentencia.setInt(4, instrumento.getAnioFabricacion());
                sentencia.setInt(5, instrumento.getEstado().getIdBd());
                sentencia.setString(6, instrumento.getMusico().getRut());
                sentencia.setString(7, instrumento.getTipo());
                verificarFilas(sentencia.executeUpdate(), "registrar el instrumento");

                try (ResultSet claves = sentencia.getGeneratedKeys()) {
                    if (!claves.next()) {
                        throw new PersistenciaException("No se obtuvo el identificador del instrumento.");
                    }
                    instrumento.setId(claves.getInt(1));
                }
            }
            escribirDetalle(cnx, instrumento, true);
            cnx.commit();
        } catch (SQLException | PersistenciaException e) {
            revertir(cnx);
            if (e instanceof PersistenciaException) {
                throw (PersistenciaException) e;
            }
            throw new PersistenciaException("No se pudo registrar el instrumento: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(cnx);
        }
    }

    @Override
    public void actualizar(Instrumento instrumento) throws PersistenciaException {
        String sql = "UPDATE instrumento SET marca = ?, modelo = ?, anio_fabricacion = ?, rut_musico = ? "
                + "WHERE id_instrumento = ?";

        Connection cnx = null;
        try {
            cnx = ConexionBD.getConnection();
            cnx.setAutoCommit(false);

            try (PreparedStatement sentencia = cnx.prepareStatement(sql)) {
                sentencia.setString(1, instrumento.getMarca());
                sentencia.setString(2, instrumento.getModelo());
                sentencia.setInt(3, instrumento.getAnioFabricacion());
                sentencia.setString(4, instrumento.getMusico().getRut());
                sentencia.setInt(5, instrumento.getId());
                verificarFilas(sentencia.executeUpdate(), "actualizar el instrumento");
            }
            escribirDetalle(cnx, instrumento, false);
            cnx.commit();
        } catch (SQLException | PersistenciaException e) {
            revertir(cnx);
            if (e instanceof PersistenciaException) {
                throw (PersistenciaException) e;
            }
            throw new PersistenciaException("No se pudo actualizar el instrumento: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(cnx);
        }
    }

    /** Inserta (nuevo = true) o actualiza (nuevo = false) los datos propios del tipo. */
    private void escribirDetalle(Connection cnx, Instrumento instrumento, boolean nuevo)
            throws SQLException, PersistenciaException {

        String sql;
        if (instrumento instanceof Guitarra) {
            sql = nuevo
                    ? "INSERT INTO guitarra (tipo_guitarra, cantidad_cuerdas, id_instrumento) VALUES (?, ?, ?)"
                    : "UPDATE guitarra SET tipo_guitarra = ?, cantidad_cuerdas = ? WHERE id_instrumento = ?";
        } else if (instrumento instanceof Violin) {
            sql = nuevo
                    ? "INSERT INTO violin (tamano_fraccional, madera_tapa, id_instrumento) VALUES (?, ?, ?)"
                    : "UPDATE violin SET tamano_fraccional = ?, madera_tapa = ? WHERE id_instrumento = ?";
        } else if (instrumento instanceof Saxofon) {
            sql = nuevo
                    ? "INSERT INTO saxofon (afinacion, zapatillas, id_instrumento) VALUES (?, ?, ?)"
                    : "UPDATE saxofon SET afinacion = ?, zapatillas = ? WHERE id_instrumento = ?";
        } else {
            throw new PersistenciaException("Tipo de instrumento no válido.");
        }

        try (PreparedStatement sentencia = cnx.prepareStatement(sql)) {
            if (instrumento instanceof Guitarra) {
                Guitarra g = (Guitarra) instrumento;
                sentencia.setString(1, g.getTipoGuitarra());
                sentencia.setInt(2, g.getCantidadCuerdas());
            } else if (instrumento instanceof Violin) {
                Violin v = (Violin) instrumento;
                sentencia.setString(1, v.getTamanoFraccional());
                sentencia.setString(2, v.getMaderaTapa());
            } else {
                Saxofon s = (Saxofon) instrumento;
                sentencia.setString(1, s.getAfinacion());
                sentencia.setInt(2, s.getZapatillasAReemplazar());
            }
            sentencia.setInt(3, instrumento.getId());
            verificarFilas(sentencia.executeUpdate(), "guardar los datos propios del instrumento");
        }
    }

    @Override
    public void actualizarEstado(int id, EstadoOrden nuevoEstado) throws PersistenciaException {
        String sql = "UPDATE instrumento SET id_estado = ? WHERE id_instrumento = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setInt(1, nuevoEstado.getIdBd());
            sentencia.setInt(2, id);
            verificarFilas(sentencia.executeUpdate(), "cambiar el estado");
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo cambiar el estado: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        // Las tablas guitarra, violin y saxofon se eliminan en cascada (ON DELETE CASCADE).
        String sql = "DELETE FROM instrumento WHERE id_instrumento = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setInt(1, id);
            verificarFilas(sentencia.executeUpdate(), "eliminar el instrumento");
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el instrumento: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigo(String codigoOrden) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM instrumento WHERE codigo_orden = ?";
        return contar(sql, codigoOrden, null) > 0;
    }

    @Override
    public int contarActivosPorMusico(String rut) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM instrumento WHERE rut_musico = ? AND id_estado <> ?";
        return contar(sql, rut, EstadoOrden.ENTREGADO.getIdBd());
    }

    @Override
    public int contarActivosPorTipo(String tipo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM instrumento i "
                + "JOIN tipo_instrumento t ON t.id_tipo = i.id_tipo "
                + "WHERE t.nombre = ? AND i.id_estado <> ?";
        return contar(sql, tipo, EstadoOrden.ENTREGADO.getIdBd());
    }

    private int contar(String sql, String texto, Integer idEstadoExcluido) throws PersistenciaException {
        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setString(1, texto);
            if (idEstadoExcluido != null) {
                sentencia.setInt(2, idEstadoExcluido);
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? resultado.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar la base de datos: " + e.getMessage(), e);
        }
    }

    /** Verifica las filas afectadas por una escritura. */
    private void verificarFilas(int filas, String operacion) throws PersistenciaException {
        if (filas != 1) {
            throw new PersistenciaException("No se pudo " + operacion
                    + ": el registro no existe o ya fue modificado.");
        }
    }

    private void revertir(Connection cnx) {
        if (cnx != null) {
            try {
                cnx.rollback();
            } catch (SQLException e) {
                // Si falla el rollback, la conexión se cierra y la base descarta la transacción.
            }
        }
    }
}
