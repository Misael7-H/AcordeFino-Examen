package cl.duoc.acordefino.repository;

import cl.duoc.acordefino.dao.InstrumentoDAO;
import cl.duoc.acordefino.dao.MusicoDAO;
import cl.duoc.acordefino.dao.PersistenciaException;
import cl.duoc.acordefino.exception.ReglaNegocioException;
import cl.duoc.acordefino.model.Guitarra;
import cl.duoc.acordefino.model.Instrumento;
import cl.duoc.acordefino.model.Musico;
import cl.duoc.acordefino.model.Saxofon;
import cl.duoc.acordefino.model.Violin;

import java.util.List;
import java.util.Map;

/**
 * Centraliza las operaciones del negocio sobre instrumentos y músicos.
 * Es la única clase con la que interactúan los controladores: recibe los DAO por
 * constructor y aplica las reglas R1 (avance de estado), R2 (límite por músico)
 * y R3 (capacidad por tipo) antes de delegar en ellos.
 */
public class AcordeFinoRepository {

    public static final int MAX_INSTRUMENTOS_POR_MUSICO = 4;

    private static final Map<String, Integer> CAPACIDAD_POR_TIPO = Map.of(
            Guitarra.TIPO, 8,
            Violin.TIPO, 5,
            Saxofon.TIPO, 4);

    private final InstrumentoDAO instrumentoDAO;
    private final MusicoDAO musicoDAO;

    public AcordeFinoRepository(InstrumentoDAO instrumentoDAO, MusicoDAO musicoDAO) {
        this.instrumentoDAO = instrumentoDAO;
        this.musicoDAO = musicoDAO;
    }

    // ------------------------------------------------------------ consultas

    public List<Instrumento> listar() throws PersistenciaException {
        return instrumentoDAO.obtenerTodos();
    }

    public List<Musico> listarMusicos() throws PersistenciaException {
        return musicoDAO.obtenerTodos();
    }

    /** @return suma del costo estimado de todos los instrumentos de la lista. */
    public double sumarCostos(List<Instrumento> instrumentos) {
        double total = 0;
        for (Instrumento instrumento : instrumentos) {
            total += instrumento.calcularCosto(); // polimorfismo: cada tipo usa su regla
        }
        return total;
    }

    // ------------------------------------------------------------ operaciones

    /**
     * Registra un instrumento. Si el músico es nuevo, lo registra en ese momento.
     * Todas las reglas se verifican antes de escribir en la base de datos.
     */
    public void registrar(Instrumento nuevo, boolean musicoNuevo)
            throws ReglaNegocioException, PersistenciaException {

        if (instrumentoDAO.existeCodigo(nuevo.getCodigoOrden())) {
            throw new ReglaNegocioException("El código de orden " + nuevo.getCodigoOrden()
                    + " ya está registrado. Ingrese un código distinto.");
        }
        validarCapacidadDelTipo(nuevo.getTipo());
        if (musicoNuevo) {
            validarMusicoNoExiste(nuevo.getMusico());
        } else {
            validarLimiteDelMusico(nuevo.getMusico());
        }

        if (musicoNuevo) {
            musicoDAO.insertar(nuevo.getMusico());
        }
        instrumentoDAO.insertar(nuevo);
    }

    /** Guarda los cambios de un instrumento. No se puede editar si está en el último estado (R1). */
    public void actualizar(Instrumento modificado, boolean musicoNuevo)
            throws ReglaNegocioException, PersistenciaException {

        Instrumento actual = buscarPorId(modificado.getId());
        if (actual.getEstado().esUltimo()) {
            throw new ReglaNegocioException("La orden " + actual.getCodigoOrden()
                    + " está ENTREGADO y no puede editarse.");
        }
        boolean cambiaDeMusico = !actual.getMusico().equals(modificado.getMusico());
        if (musicoNuevo) {
            validarMusicoNoExiste(modificado.getMusico());
        } else if (cambiaDeMusico) {
            validarLimiteDelMusico(modificado.getMusico());
        }

        if (musicoNuevo) {
            musicoDAO.insertar(modificado.getMusico());
        }
        instrumentoDAO.actualizar(modificado);
    }

    /** Regla R1: el estado solo avanza al siguiente del orden definido. */
    public void avanzarEstado(Instrumento instrumento) throws ReglaNegocioException, PersistenciaException {
        instrumento.avanzarEstado();
        instrumentoDAO.actualizarEstado(instrumento.getId(), instrumento.getEstado());
    }

    /** Un instrumento ENTREGADO no puede eliminarse (R1). */
    public void eliminar(Instrumento instrumento) throws ReglaNegocioException, PersistenciaException {
        if (instrumento.getEstado().esUltimo()) {
            throw new ReglaNegocioException("La orden " + instrumento.getCodigoOrden()
                    + " está ENTREGADO y no puede eliminarse.");
        }
        instrumentoDAO.eliminar(instrumento.getId());
    }

    // ------------------------------------------------------------ reglas

    private Instrumento buscarPorId(int id) throws ReglaNegocioException, PersistenciaException {
        for (Instrumento instrumento : instrumentoDAO.obtenerTodos()) {
            if (instrumento.getId() == id) {
                return instrumento;
            }
        }
        throw new ReglaNegocioException("El instrumento ya no existe en la base de datos.");
    }

    /** R3: capacidad máxima por tipo, sin contar los ENTREGADO. */
    private void validarCapacidadDelTipo(String tipo) throws ReglaNegocioException, PersistenciaException {
        int capacidad = CAPACIDAD_POR_TIPO.get(tipo);
        if (instrumentoDAO.contarActivosPorTipo(tipo) >= capacidad) {
            throw new ReglaNegocioException("Capacidad máxima alcanzada: el taller admite como máximo "
                    + capacidad + " instrumentos de tipo " + tipo + " (sin contar los ENTREGADO).");
        }
    }

    /** R2: máximo de instrumentos simultáneos por músico (no se cuentan los ENTREGADO). */
    private void validarLimiteDelMusico(Musico musico) throws ReglaNegocioException, PersistenciaException {
        if (instrumentoDAO.contarActivosPorMusico(musico.getRut()) >= MAX_INSTRUMENTOS_POR_MUSICO) {
            throw new ReglaNegocioException("El músico " + musico.getNombreCompleto() + " ya tiene "
                    + MAX_INSTRUMENTOS_POR_MUSICO + " instrumentos en el taller, que es el máximo permitido.");
        }
    }

    private void validarMusicoNoExiste(Musico musico) throws ReglaNegocioException, PersistenciaException {
        if (musicoDAO.existe(musico.getRut())) {
            throw new ReglaNegocioException("Ya existe un músico con el RUT " + musico.getRut()
                    + ". Selecciónelo de la lista en lugar de registrarlo de nuevo.");
        }
    }
}
