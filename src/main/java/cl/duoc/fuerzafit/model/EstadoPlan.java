package cl.duoc.fuerzafit.model;

public enum EstadoPlan {
    CREADO("Creado"),
    EN_EJECUCION("En ejecución"),
    PAUSADO("Pausado"),
    FINALIZADO("Finalizado");

    private final String etiqueta;

    EstadoPlan(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static EstadoPlan desdeEtiqueta(String texto) {
        for (EstadoPlan e : values()) {
            if (e.etiqueta.equalsIgnoreCase(texto) || e.name().equalsIgnoreCase(texto)) {
                return e;
            }
        }
        throw new ValidacionException("Estado de plan no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}