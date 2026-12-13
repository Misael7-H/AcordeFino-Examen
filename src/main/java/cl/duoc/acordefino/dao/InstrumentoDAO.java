package cl.duoc.acordefino.dao;

import cl.duoc.acordefino.model.EstadoOrden;
import cl.duoc.acordefino.model.Instrumento;

import java.util.List;

/**
 * Contrato de acceso a datos de los instrumentos.
 */
public interface InstrumentoDAO {

    /** @return todos los instrumentos, cada uno como objeto de su tipo, con su músico. */
    List<Instrumento> obtenerTodos() throws PersistenciaException;

    /** Guarda el instrumento y sus datos propios. Asigna el id generado al objeto. */
    void insertar(Instrumento instrumento) throws PersistenciaException;

    /** Modifica los datos del instrumento con el mismo id (el código de orden no cambia). */
    void actualizar(Instrumento instrumento) throws PersistenciaException;

    void actualizarEstado(int id, EstadoOrden nuevoEstado) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

    boolean existeCodigo(String codigoOrden) throws PersistenciaException;

    /** @return instrumentos del músico que aún no están ENTREGADO. */
    int contarActivosPorMusico(String rut) throws PersistenciaException;

    /** @return instrumentos del tipo que aún no están ENTREGADO. */
    int contarActivosPorTipo(String tipo) throws PersistenciaException;
}
