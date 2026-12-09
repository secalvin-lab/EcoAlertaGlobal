package cl.ecoalerta.ecoalertaglobal.modelo;

public class TraficoCazaFurtiva extends RegistroImpactoAntropico {
    private double biomasaKg;
    private String categoriaAmenaza;

    public TraficoCazaFurtiva(String codigoBitacora, String codigoEcorregion,
                              String especieOEcosistema, int anioDeteccion,
                              double distanciaKm, InspectorAmbiental inspector,
                              double biomasaKg, String categoriaAmenaza) {
        super(codigoBitacora, codigoEcorregion, especieOEcosistema, anioDeteccion, distanciaKm, inspector);
        setBiomasaKg(biomasaKg);
        setCategoriaAmenaza(categoriaAmenaza);
    }

    @Override
    public boolean validarFormatoBitacora(String codigo) {
        return codigo.matches("^([A-Za-z]{4}\\d{2}|[A-Za-z]{2}\\d{4})$");
    }

    @Override
    public double calcularCostoEstimado() {
        double costo = 65000;
        if ("crítico".equalsIgnoreCase(categoriaAmenaza) || "critico".equalsIgnoreCase(categoriaAmenaza)) {
            costo += 25000;
        } else if ("vulnerable".equalsIgnoreCase(categoriaAmenaza)) {
            costo -= 10000;
        }
        return costo;
    }

    @Override
    public String getTipoCaso() {
        return "Tráfico y Caza Furtiva";
    }

    public double getBiomasaKg() { return biomasaKg; }

    public final void setBiomasaKg(double biomasaKg) {
        if (biomasaKg <= 0 || biomasaKg > 1000) {
            throw new IllegalArgumentException("La biomasa debe ser mayor a 0 y hasta 1.000 kg.");
        }
        this.biomasaKg = biomasaKg;
    }

    public String getCategoriaAmenaza() { return categoriaAmenaza; }

    public final void setCategoriaAmenaza(String categoriaAmenaza) {
        if (categoriaAmenaza == null ||
                (!categoriaAmenaza.equalsIgnoreCase("vulnerable") &&
                        !categoriaAmenaza.equalsIgnoreCase("en peligro") &&
                        !categoriaAmenaza.equalsIgnoreCase("crítico") &&
                        !categoriaAmenaza.equalsIgnoreCase("critico"))) {
            throw new IllegalArgumentException("Categoría inválida (use: vulnerable, en peligro o crítico).");
        }
        this.categoriaAmenaza = categoriaAmenaza.toLowerCase();
    }
}