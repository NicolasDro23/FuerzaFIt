package cl.duoc.fuerzafit.repository;

import cl.duoc.fuerzafit.dao.PlanDAO;
import cl.duoc.fuerzafit.model.EstadoPlan;
import cl.duoc.fuerzafit.model.PlanEntrenamiento;

import java.util.List;

public class PlanRepository {

    private final PlanDAO planDAO;

    public PlanRepository(PlanDAO planDAO) {
        this.planDAO = planDAO;
    }

    public List<PlanEntrenamiento> listarTodos() {
        return planDAO.listarTodos();
    }

    public List<PlanEntrenamiento> buscarPorFiltro(String texto) {
        return planDAO.buscarPorFiltro(texto);
    }

    public PlanEntrenamiento buscarPorCodigo(String codigo) {
        return planDAO.buscarPorCodigo(codigo);
    }

    public void guardar(PlanEntrenamiento plan) {
        planDAO.insertar(plan);
    }

    public void actualizar(PlanEntrenamiento plan) {
        planDAO.actualizar(plan);
    }

    public void cambiarEstado(String codigo, EstadoPlan nuevoEstado) {
        planDAO.cambiarEstado(codigo, nuevoEstado);
    }

    public void eliminar(String codigo) {
        planDAO.eliminar(codigo);
    }

    public int contarPlanesPorSocio(int idSocio) {
        return planDAO.contarPlanesPorSocio(idSocio);
    }

    public int contarActivosPorTipo(String tipoPlan) {
        return planDAO.contarActivosPorTipo(tipoPlan);
    }

    public void insertar(PlanEntrenamiento plan) {
        planDAO.insertar(plan);
    }
}