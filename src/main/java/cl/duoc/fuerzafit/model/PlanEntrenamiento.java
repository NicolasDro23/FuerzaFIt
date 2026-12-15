package cl.duoc.fuerzafit.model;

public abstract class PlanEntrenamiento {

    private String codigo;
    private Socio socio;
    private String nombrePlan;
    private int duracionSemanas;
    private double precioBase;
    private EstadoPlan estado;

    protected PlanEntrenamiento(String codigo, Socio socio, String nombrePlan,
                                int duracionSemanas, double precioBase, EstadoPlan estado) {
        setCodigo(codigo);
        setSocio(socio);
        setNombrePlan(nombrePlan);
        setDuracionSemanas(duracionSemanas);
        setPrecioBase(precioBase);
        this.estado = (estado != null) ? estado : EstadoPlan.CREADO;
    }

    public abstract String getTipoPlan();

    public abstract double calcularValorMensual();

    public abstract String getDetalleEspecifico();

    public String getCodigo() {
        return codigo;
    }

    public final void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("^[A-Z]{3}-\\d{3}$")) {
            throw new ValidacionException("El código debe tener el formato AAA-123 (3 letras mayúsculas, guion y 3 dígitos).");
        }
        this.codigo = codigo;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        if (socio == null) {
            throw new ValidacionException("Debe asociar un socio al plan.");
        }
        this.socio = socio;
    }

    public String getNombrePlan() {
        return nombrePlan;
    }

    public void setNombrePlan(String nombrePlan) {
        if (nombrePlan == null || nombrePlan.trim().isEmpty()) {
            throw new ValidacionException("El nombre del plan es obligatorio.");
        }
        this.nombrePlan = nombrePlan.trim();
    }

    public int getDuracionSemanas() {
        return duracionSemanas;
    }

    public void setDuracionSemanas(int duracionSemanas) {
        if (duracionSemanas < 1 || duracionSemanas > 52) {
            throw new ValidacionException("La duración debe estar entre 1 y 52 semanas.");
        }
        this.duracionSemanas = duracionSemanas;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase <= 0) {
            throw new ValidacionException("El precio base debe ser mayor que 0.");
        }
        this.precioBase = precioBase;
    }

    public EstadoPlan getEstado() {
        return estado;
    }

    public void setEstado(EstadoPlan estado) {
        if (estado == null) {
            throw new ValidacionException("El estado del plan es obligatorio.");
        }
        this.estado = estado;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombrePlan + " [" + getTipoPlan() + "]";
    }
}