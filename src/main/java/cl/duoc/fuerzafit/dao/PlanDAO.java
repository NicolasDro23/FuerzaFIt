package cl.duoc.fuerzafit.dao;

import cl.duoc.fuerzafit.model.EstadoPlan;
import cl.duoc.fuerzafit.model.PlanEntrenamiento;
import java.util.List;

public interface PlanDAO {

    List<PlanEntrenamiento> listarTodos();

    List<PlanEntrenamiento> buscarPorFiltro(String texto);

    PlanEntrenamiento buscarPorCodigo(String codigo);

    void insertar(PlanEntrenamiento plan);

    void actualizar(PlanEntrenamiento plan);

    void cambiarEstado(String codigo, EstadoPlan nuevoEstado);

    void eliminar(String codigo);

    int contarPlanesPorSocio(int idSocio);

    int contarActivosPorTipo(String tipoPlan);
}