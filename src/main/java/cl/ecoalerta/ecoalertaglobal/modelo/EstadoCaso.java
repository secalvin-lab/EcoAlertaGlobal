package cl.ecoalerta.ecoalertaglobal.modelo;

public enum EstadoCaso {
    DENUNCIADO("Denunciado"),
    EN_INSPECCION("En inspección"),
    EN_CONTENCION("En contención"),
    FINALIZADO("Finalizado");

    private final String descripcion;

    EstadoCaso(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public EstadoCaso siguiente() {
        switch (this) {
            case DENUNCIADO: return EN_INSPECCION;
            case EN_INSPECCION: return EN_CONTENCION;
            case EN_CONTENCION: return FINALIZADO;
            default: return null;
        }
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
