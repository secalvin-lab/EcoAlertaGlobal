package cl.ecoalerta.ecoalertaglobal.modelo;

public class DeforestacionExtraccion extends RegistroImpactoAntropico {
    private double superficieHa;
    private String tipoActividad;

    public DeforestacionExtraccion(String codigoBitacora, String codigoEcorregion,
                                   String especieOEcosistema, int anioDeteccion,
                                   double distanciaKm, InspectorAmbiental inspector,
                                   double superficieHa, String tipoActividad) {
        super(codigoBitacora, codigoEcorregion, especieOEcosistema, anioDeteccion, distanciaKm, inspector);
        setSuperficieHa(superficieHa);
        setTipoActividad(tipoActividad);
    }

    @Override
    public boolean validarFormatoBitacora(String codigo) {
        return codigo.matches("^[A-Za-z]{3}\\d{2}$");
    }

    @Override
    public double calcularCostoEstimado() {
        double costo = 80000;
        if (superficieHa > 500) {
            costo += 30000;
        }
        return costo;
    }

    @Override
    public String getTipoCaso() {
        return "Deforestación y Extracción";
    }

    public double getSuperficieHa() { return superficieHa; }

    public final void setSuperficieHa(double superficieHa) {
        if (superficieHa < 0.5 || superficieHa > 5000) {
            throw new IllegalArgumentException("La superficie debe estar entre 0,5 y 5.000 hectáreas.");
        }
        this.superficieHa = superficieHa;
    }

    public String getTipoActividad() { return tipoActividad; }

    public final void setTipoActividad(String tipoActividad) {
        if (tipoActividad == null ||
                (!tipoActividad.equalsIgnoreCase("tala ilegal") &&
                        !tipoActividad.equalsIgnoreCase("minería") &&
                        !tipoActividad.equalsIgnoreCase("mineria") &&
                        !tipoActividad.equalsIgnoreCase("monocultivo"))) {
            throw new IllegalArgumentException("Actividad inválida (use: tala ilegal, minería o monocultivo).");
        }
        this.tipoActividad = tipoActividad.toLowerCase();
    }
}
