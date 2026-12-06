package cl.duoc.respawntech.dao;

import cl.duoc.respawntech.model.Cliente;
import cl.duoc.respawntech.model.EquipoGamer;
import java.util.List;

public interface EquipoDAO {

    List<EquipoGamer> obtenerTodos(List<Cliente> clientes) throws PersistenciaException;

    String generarSiguienteCodigo(String prefijo) throws PersistenciaException;

    void insertar(EquipoGamer equipo) throws PersistenciaException;

    void actualizarEstado(String codigo, String nuevoEstado) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    int contarActivosPorTipo(String tipo) throws PersistenciaException;

}
