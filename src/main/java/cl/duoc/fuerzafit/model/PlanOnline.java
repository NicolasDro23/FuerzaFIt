package cl.duoc.fuerzafit.model;

import java.util.List;

public class PlanOnline extends PlanEntrenamiento {

    public static final List<String> MODALIDADES_VALIDAS = List.of(
            "App móvil", "Planilla compartida", "Videollamada"
    );

    private int horasSeguimiento;
    private String modalidadControl;

    public PlanOnline(String codigo, Socio socio, String nombrePlan, int duracionSemanas,
                      double precioBase, EstadoPlan estado,
                      int horasSeguimiento, String modalidadControl) {
        super(codigo, socio, nombrePlan, duracionSemanas, precioBase, estado);
        setHorasSeguimiento(horasSeguimiento);
        setModalidadControl(modalidadControl);
    }

    public int getHorasSeguimiento() {
        return horasSeguimiento;
    }

    public void setHorasSeguimiento(int horasSeguimiento) {
        if (horasSeguimiento < 1 || horasSeguimiento > 40) {
            throw new ValidacionException("Las horas de seguimiento mensual deben estar entre 1 y 40.");
        }
        this.horasSeguimiento = horasSeguimiento;
    }

    public String getModalidadControl() {
        return modalidadControl;
    }

    public void setModalidadControl(String modalidadControl) {
        if (modalidadControl == null || !MODALIDADES_VALIDAS.contains(modalidadControl)) {
            throw new ValidacionException("Modalidad inválida. Opciones: App móvil, Planilla compartida o Videollamada.");
        }
        this.modalidadControl = modalidadControl;
    }

    @Override
    public String getTipoPlan() {
        return "ONLINE";
    }

    @Override
    public double calcularValorMensual() {
        if (horasSeguimiento >= 5) {
            return getPrecioBase() * 0.85;
        }
        return getPrecioBase();
    }

    @Override
    public String getDetalleEspecifico() {
        return horasSeguimiento + " hrs/mes | " + modalidadControl;
    }
}