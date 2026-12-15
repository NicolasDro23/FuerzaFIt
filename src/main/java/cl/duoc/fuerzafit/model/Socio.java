package cl.duoc.fuerzafit.model;

public class Socio {

    private int idSocio;
    private String rut;
    private String nombreCompleto;
    private String correo;
    private String telefono;

    public Socio() {
    }

    public Socio(int idSocio, String rut, String nombreCompleto, String correo, String telefono) {
        this.idSocio = idSocio;
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setCorreo(correo);
        setTelefono(telefono);
    }

    public int getIdSocio() {
        return idSocio;
    }

    public void setIdSocio(int idSocio) {
        this.idSocio = idSocio;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new ValidacionException("El RUT del socio es obligatorio.");
        }
        this.rut = rut.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new ValidacionException("El nombre completo del socio es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.contains("@")) {
            throw new ValidacionException("El correo del socio es obligatorio y debe ser válido.");
        }
        this.correo = correo.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.matches("\\d{9}")) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}