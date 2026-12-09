package cl.ecoalerta.ecoalertaglobal.modelo;

public class PatrullaFiscalizacion extends RegistroImpactoAntropico {
    private double capacidadCargaKg;
    private int cantidadAgentes;

    public PatrullaFiscalizacion(String codigoBitacora, String codigoEcorregion,
                                 String especieOEcosistema, int anioDeteccion,
                                 double distanciaKm, InspectorAmbiental inspector,
                                 double capacidadCargaKg, int cantidadAgentes) {
        super(codigoBitacora, codigoEcorregion, especieOEcosistema, anioDeteccion, distanciaKm, inspector);
        setCapacidadCargaKg(capacidadCargaKg);
        setCantidadAgentes(cantidadAgentes);
    }

    @Override
    public boolean validarFormatoBitacora(String codigo) {
        return codigo.matches("^([A-Za-z]{4}\\d{2}|[A-Za-z]{2}\\d{4})$");
    }

    @Override
    public double calcularCostoEstimado() {
        return 50000 + (15000 * cantidadAgentes);
    }

    @Override
    public String getTipoCaso() {
        return "Patrulla de Fiscalización";
    }

    public double getCapacidadCargaKg() { return capacidadCargaKg; }

    public final void setCapacidadCargaKg(double capacidadCargaKg) {
        if (capacidadCargaKg <= 0 || capacidadCargaKg > 2500) {
            throw new IllegalArgumentException("La capacidad debe ser mayor a 0 y hasta 2.500 kg.");
        }
        this.capacidadCargaKg = capacidadCargaKg;
    }

    public int getCantidadAgentes() { return cantidadAgentes; }

    public final void setCantidadAgentes(int cantidadAgentes) {
        if (cantidadAgentes < 1 || cantidadAgentes > 4) {
            throw new IllegalArgumentException("La cantidad de agentes o drones debe estar entre 1 y 4.");
        }
        this.cantidadAgentes = cantidadAgentes;
    }
}
