package cl.duoc.fuerzafit.dao;

import cl.duoc.fuerzafit.model.Socio;
import java.util.List;

public interface SocioDAO {

    List<Socio> listarTodos();

    Socio buscarPorId(int idSocio);

    Socio buscarPorRut(String rut);

    void insertar(Socio socio);
}