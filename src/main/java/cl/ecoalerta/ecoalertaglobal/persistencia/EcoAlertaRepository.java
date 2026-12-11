package cl.ecoalerta.ecoalertaglobal.persistencia;

import cl.ecoalerta.ecoalertaglobal.modelo.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.SQLException;
/**
 * Repositorio central que coordina los DAOs MySQL con las listas observables
 * de JavaFX y valida las reglas de negocio R2, R3 y unicidad de bitácora.
 */
public class EcoAlertaRepository {
    private final IInspectorDAO inspectorDAO;
    private final IRegistroDAO registroDAO;
    private final ObservableList<InspectorAmbiental> inspectoresObs;
    private final ObservableList<RegistroImpactoAntropico> registrosObs;

    public EcoAlertaRepository(IInspectorDAO inspectorDAO, IRegistroDAO registroDAO) throws SQLException {
        this.inspectorDAO = inspectorDAO;
        this.registroDAO = registroDAO;
        this.inspectoresObs = FXCollections.observableArrayList();
        this.registrosObs = FXCollections.observableArrayList();
        cargarDatosDesdeBD();
    }

    public final void cargarDatosDesdeBD() throws SQLException {
        inspectoresObs.setAll(inspectorDAO.listarTodos());
        registrosObs.setAll(registroDAO.listarTodos());
    }

    public ObservableList<InspectorAmbiental> getInspectoresObs() {
        return inspectoresObs;
    }

    public ObservableList<RegistroImpactoAntropico> getRegistrosObs() {
        return registrosObs;
    }

    public void registrarInspector(InspectorAmbiental inspector) throws SQLException {
        for (InspectorAmbiental i : inspectoresObs) {
            if (i.getRut().equalsIgnoreCase(inspector.getRut())) {
                throw new IllegalArgumentException("Ya existe un inspector con RUT " + inspector.getRut());
            }
        }
        if (inspectorDAO.insertar(inspector)) {
            inspectoresObs.add(inspector);
        }
    }

    public void registrarCaso(RegistroImpactoAntropico nuevo) throws SQLException {
        for (RegistroImpactoAntropico r : registrosObs) {
            if (r.getCodigoBitacora().equalsIgnoreCase(nuevo.getCodigoBitacora())) {
                throw new IllegalArgumentException("El código de bitácora " + nuevo.getCodigoBitacora() + " ya existe.");
            }
        }
        validarReglasR2yR3(nuevo, false);

        if (registroDAO.insertar(nuevo)) {
            registrosObs.add(nuevo);
        }
    }

    public void actualizarCaso(RegistroImpactoAntropico editado) throws SQLException {
        validarReglasR2yR3(editado, true);
        if (registroDAO.actualizar(editado)) {
            cargarDatosDesdeBD();
        }
    }

    public void eliminarCaso(RegistroImpactoAntropico caso) throws SQLException {
        if (registroDAO.eliminar(caso.getCodigoBitacora())) {
            registrosObs.remove(caso);
        }
    }

    private void validarReglasR2yR3(RegistroImpactoAntropico caso, boolean esEdicion) {
        if (caso.estaFinalizado()) return;

        int activosInspector = 0;
        int activosTipo = 0;

        for (RegistroImpactoAntropico r : registrosObs) {
            if (esEdicion && r.getCodigoBitacora().equalsIgnoreCase(caso.getCodigoBitacora())) {
                continue; // No contarse a sí mismo al editar
            }
            if (!r.estaFinalizado()) {
                if (r.getInspector().getRut().equalsIgnoreCase(caso.getInspector().getRut())) {
                    activosInspector++;
                }
                if (r.getClass().equals(caso.getClass())) {
                    activosTipo++;
                }
            }
        }

        if (activosInspector >= 3) {
            throw new IllegalStateException("Regla R2: El inspector ya tiene el máximo de 3 registros activos.");
        }
        if (caso instanceof PatrullaFiscalizacion && activosTipo >= 3) {
            throw new IllegalStateException("Regla R3: Límite máximo de 3 patrullas activas simultáneas.");
        }
        if (caso instanceof DeforestacionExtraccion && activosTipo >= 6) {
            throw new IllegalStateException("Regla R3: Límite máximo de 6 casos de deforestación activos.");
        }
        if (caso instanceof TraficoCazaFurtiva && activosTipo >= 10) {
            throw new IllegalStateException("Regla R3: Límite máximo de 10 denuncias de tráfico activas.");
        }
    }
}
