package cl.ecoalerta.ecoalertaglobal.modelo;

import java.time.Year;
/**
 * Clase base abstracta para los casos ambientales de EcoAlertaGlobal.
 * Centraliza los atributos comunes, validaciones generales y la sobrecarga
 * del cálculo de costo estimado.
 */
public abstract class RegistroImpactoAntropico implements ICalculable {
    private String codigoBitacora;
    private String codigoEcorregion;
    private String especieOEcosistema;
    private int anioDeteccion;
    private double distanciaKm;
    private EstadoCaso estado;
    private InspectorAmbiental inspector;

    public RegistroImpactoAntropico(String codigoBitacora, String codigoEcorregion,
                                    String especieOEcosistema, int anioDeteccion,
                                    double distanciaKm, InspectorAmbiental inspector) {
        setCodigoBitacora(codigoBitacora);
        setCodigoEcorregion(codigoEcorregion);
        setEspecieOEcosistema(especieOEcosistema);
        setAnioDeteccion(anioDeteccion);
        setDistanciaKm(distanciaKm);
        setInspector(inspector);
        this.estado = EstadoCaso.DENUNCIADO;
    }

    // --- Polimorfismo (C2 y C5) ---
    @Override
    public abstract double calcularCostoEstimado();
    public abstract boolean validarFormatoBitacora(String codigo);
    public abstract String getTipoCaso();

    // --- Sobrecarga de método funcional (exigido por IE 1.2.1) ---
    public double calcularCostoEstimado(double porcentajeRecargo) {
        if (porcentajeRecargo < 0) {
            throw new IllegalArgumentException("El porcentaje de recargo no puede ser negativo.");
        }
        return calcularCostoEstimado() * (1 + porcentajeRecargo / 100.0);
    }

    // --- Comportamiento común (C3 / C6) ---
    public boolean estaFinalizado() {
        return this.estado == EstadoCaso.FINALIZADO;
    }

    public void avanzarEstado() {
        EstadoCaso siguiente = this.estado.siguiente();
        if (siguiente == null) {
            throw new IllegalStateException("El caso " + codigoBitacora + " ya está Finalizado.");
        }
        this.estado = siguiente;
    }

    // --- Getters y Setters ---
    public String getCodigoBitacora() { return codigoBitacora; }

    public final void setCodigoBitacora(String codigoBitacora) {
        if (codigoBitacora == null || !validarFormatoBitacora(codigoBitacora.trim())) {
            throw new IllegalArgumentException("Formato de código de bitácora inválido para este tipo.");
        }
        this.codigoBitacora = codigoBitacora.trim().toUpperCase();
    }

    public String getCodigoEcorregion() { return codigoEcorregion; }

    public final void setCodigoEcorregion(String codigoEcorregion) {
        if (codigoEcorregion == null || codigoEcorregion.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de ecorregión es obligatorio.");
        }
        this.codigoEcorregion = codigoEcorregion.trim().toUpperCase();
    }

    public String getEspecieOEcosistema() { return especieOEcosistema; }

    public final void setEspecieOEcosistema(String especieOEcosistema) {
        if (especieOEcosistema == null || especieOEcosistema.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar la especie o ecosistema afectado.");
        }
        this.especieOEcosistema = especieOEcosistema.trim();
    }

    public int getAnioDeteccion() { return anioDeteccion; }

    public final void setAnioDeteccion(int anioDeteccion) {
        int anioActual = Year.now().getValue();
        if (anioDeteccion < 1950 || anioDeteccion > anioActual) {
            throw new IllegalArgumentException("El año debe estar entre 1950 y " + anioActual + ".");
        }
        this.anioDeteccion = anioDeteccion;
    }

    public double getDistanciaKm() { return distanciaKm; }

    public final void setDistanciaKm(double distanciaKm) {
        if (distanciaKm < 0) {
            throw new IllegalArgumentException("La distancia no puede ser negativa.");
        }
        this.distanciaKm = distanciaKm;
    }

    public EstadoCaso getEstado() { return estado; }

    public void setEstado(EstadoCaso estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    public InspectorAmbiental getInspector() { return inspector; }

    public final void setInspector(InspectorAmbiental inspector) {
        if (inspector == null) {
            throw new IllegalArgumentException("Debe asignar un Inspector Ambiental.");
        }
        this.inspector = inspector;
    }
}