package cl.duoc.fuerzafit.model;

public class PlanMixto extends PlanEntrenamiento implements Renovable {

    private int diasPresenciales;
    private int porcentajeRemoto;

    public PlanMixto(String codigo, Socio socio, String nombrePlan, int duracionSemanas,
                     double precioBase, EstadoPlan estado,
                     int diasPresenciales, int porcentajeRemoto) {
        super(codigo, socio, nombrePlan, duracionSemanas, precioBase, estado);
        setDiasPresenciales(diasPresenciales);
        setPorcentajeRemoto(porcentajeRemoto);
    }

    public int getDiasPresenciales() {
        return diasPresenciales;
    }

    public void setDiasPresenciales(int diasPresenciales) {
        if (diasPresenciales < 1 || diasPresenciales > 4) {
            throw new ValidacionException("Los días presenciales por semana deben estar entre 1 y 4.");
        }
        this.diasPresenciales = diasPresenciales;
    }

    public int getPorcentajeRemoto() {
        return porcentajeRemoto;
    }

    public void setPorcentajeRemoto(int porcentajeRemoto) {
        if (porcentajeRemoto < 10 || porcentajeRemoto > 80) {
            throw new ValidacionException("El porcentaje remoto debe estar entre 10 y 80.");
        }
        this.porcentajeRemoto = porcentajeRemoto;
    }

    @Override
    public String getTipoPlan() {
        return "MIXTO";
    }

    @Override
    public double calcularValorMensual() {
        return getPrecioBase() + (diasPresenciales * 2500.0) + (porcentajeRemoto * 100.0);
    }

    @Override
    public String getDetalleEspecifico() {
        return diasPresenciales + " días pres. | " + porcentajeRemoto + "% remoto";
    }

    @Override
    public boolean puedeRenovarse() {
        return getEstado() != EstadoPlan.FINALIZADO && getDuracionSemanas() >= 4;
    }

    @Override
    public double calcularRecargoRenovacion() {
        return puedeRenovarse() ? getPrecioBase() * 0.03 : 0.0;
    }
}