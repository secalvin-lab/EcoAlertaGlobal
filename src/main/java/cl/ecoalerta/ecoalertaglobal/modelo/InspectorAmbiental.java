package cl.ecoalerta.ecoalertaglobal.modelo;

public class InspectorAmbiental {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public InspectorAmbiental(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() { return rut; }

    public final void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del inspector no puede estar vacío.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() { return nombreCompleto; }

    public final void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del inspector no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() { return telefono; }

    public final void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}