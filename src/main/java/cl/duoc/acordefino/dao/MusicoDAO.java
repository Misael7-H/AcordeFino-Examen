package cl.duoc.acordefino.dao;

import cl.duoc.acordefino.model.Musico;

import java.util.List;

/**
 * Contrato de acceso a datos de los músicos.
 */
public interface MusicoDAO {

    List<Musico> obtenerTodos() throws PersistenciaException;

    void insertar(Musico musico) throws PersistenciaException;

    boolean existe(String rut) throws PersistenciaException;
}
