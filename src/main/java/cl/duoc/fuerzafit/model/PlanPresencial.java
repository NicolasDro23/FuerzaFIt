package cl.duoc.fuerzafit.model;

import java.util.List;

public class PlanPresencial extends PlanEntrenamiento implements Renovable {

    public static final List<String> ZONAS_VALIDAS = List.of(
            "Sala musculación", "Zona funcional", "Pista"
    );

    private int sesionesSemanales;
    private String zonaAsignada;

    public PlanPresencial(String codigo, Socio socio, String nombrePlan, int duracionSemanas,
                          double precioBase, EstadoPlan estado,
                          int sesionesSemanales, String zonaAsignada) {
        super(codigo, socio, nombrePlan, duracionSemanas, precioBase, estado);
        setSesionesSemanales(sesionesSemanales);
        setZonaAsignada(zonaAsignada);
    }

    public int getSesionesSemanales() {
        return sesionesSemanales;
    }

    public void setSesionesSemanales(int sesionesSemanales) {
        if (sesionesSemanales < 1 || sesionesSemanales > 6) {
            throw new ValidacionException("Las sesiones semanales deben estar entre 1 y 6.");
        }
        this.sesionesSemanales = sesionesSemanales;
    }

    public String getZonaAsignada() {
        return zonaAsignada;
    }

    public void setZonaAsignada(String zonaAsignada) {
        if (zonaAsignada == null || !ZONAS_VALIDAS.contains(zonaAsignada)) {
            throw new ValidacionException("Zona asignada inválida. Opciones: Sala musculación, Zona funcional o Pista.");
        }
        this.zonaAsignada = zonaAsignada;
    }

    @Override
    public String getTipoPlan() {
        return "PRESENCIAL";
    }

    @Override
    public double calcularValorMensual() {
        int sesionesExtra = Math.max(0, sesionesSemanales - 2);
        return getPrecioBase() + (sesionesExtra * 4000.0);
    }

    @Override
    public String getDetalleEspecifico() {
        return sesionesSemanales + " ses/sem | " + zonaAsignada;
    }

    @Override
    public boolean puedeRenovarse() {
        return getEstado() != EstadoPlan.FINALIZADO && getDuracionSemanas() >= 4;
    }

    @Override
    public double calcularRecargoRenovacion() {
        return puedeRenovarse() ? getPrecioBase() * 0.05 : 0.0;
    }
}