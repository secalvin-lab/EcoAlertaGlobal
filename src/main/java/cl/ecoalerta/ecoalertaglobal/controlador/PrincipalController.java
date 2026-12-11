package cl.ecoalerta.ecoalertaglobal.controlador;

import cl.ecoalerta.ecoalertaglobal.modelo.*;
import cl.ecoalerta.ecoalertaglobal.persistencia.EcoAlertaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;
/**
 * Controlador de la vista principal. Gestiona la tabla de registros, filtros
 * en tiempo real, indicadores R3 y las acciones CRUD sobre los casos.
 */
public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<RegistroImpactoAntropico> tblRegistros;
    @FXML private TableColumn<RegistroImpactoAntropico, String> colBitacora;
    @FXML private TableColumn<RegistroImpactoAntropico, String> colTipo;
    @FXML private TableColumn<RegistroImpactoAntropico, String> colEcorregion;
    @FXML private TableColumn<RegistroImpactoAntropico, String> colEspecie;
    @FXML private TableColumn<RegistroImpactoAntropico, String> colInspector;
    @FXML private TableColumn<RegistroImpactoAntropico, String> colEstado;
    @FXML private TableColumn<RegistroImpactoAntropico, String> colCosto;
    @FXML private Label lblIndicadores;

    private EcoAlertaRepository repository;
    private FilteredList<RegistroImpactoAntropico> listaFiltrada;

    public void setRepository(EcoAlertaRepository repository) {
        this.repository = repository;
        configurarTablaYFiltro();
        actualizarIndicadores();
    }

    @FXML
    public void initialize() {
        tblRegistros.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colBitacora.setCellValueFactory(new PropertyValueFactory<>("codigoBitacora"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoCaso"));
        colEcorregion.setCellValueFactory(new PropertyValueFactory<>("codigoEcorregion"));
        colEspecie.setCellValueFactory(new PropertyValueFactory<>("especieOEcosistema"));
        colInspector.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getInspector().getNombreCompleto()));
        colEstado.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getEstado().getDescripcion()));
        colCosto.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("$%,.0f", cell.getValue().calcularCostoEstimado())));

        cmbFiltroTipo.getItems().addAll(
                "Todos", "Tráfico y Caza Furtiva", "Deforestación y Extracción", "Patrulla de Fiscalización"
        );
        cmbFiltroTipo.setValue("Todos");
    }

    private void configurarTablaYFiltro() {
        listaFiltrada = new FilteredList<>(repository.getRegistrosObs(), p -> true);
        txtBuscar.textProperty().addListener((obs, v, n) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, v, n) -> aplicarFiltros());
        tblRegistros.setItems(listaFiltrada);
    }

    private void aplicarFiltros() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSel = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(reg -> {
            boolean coincideTipo = "Todos".equals(tipoSel) || reg.getTipoCaso().equals(tipoSel);
            if (!coincideTipo) return false;
            if (texto.isEmpty()) return true;

            return reg.getCodigoBitacora().toLowerCase().contains(texto)
                    || reg.getEspecieOEcosistema().toLowerCase().contains(texto)
                    || reg.getInspector().getNombreCompleto().toLowerCase().contains(texto)
                    || reg.getInspector().getRut().toLowerCase().contains(texto);
        });
    }

    private void actualizarIndicadores() {
        int total = repository.getRegistrosObs().size();
        double sumaCostos = 0;
        int patrullas = 0, deforestacion = 0, trafico = 0;

        for (RegistroImpactoAntropico r : repository.getRegistrosObs()) {
            sumaCostos += r.calcularCostoEstimado();
            if (!r.estaFinalizado()) {
                if (r instanceof PatrullaFiscalizacion) patrullas++;
                else if (r instanceof DeforestacionExtraccion) deforestacion++;
                else if (r instanceof TraficoCazaFurtiva) trafico++;
            }
        }
        lblIndicadores.setText(String.format(
                "Registros: %d | Costo total: $%,.0f | Activos R3 -> Patrullas: %d/3, Deforestación: %d/6, Tráfico: %d/10",
                total, sumaCostos, patrullas, deforestacion, trafico
        ));
    }

    @FXML
    private void onNuevoCaso() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarCaso() {
        RegistroImpactoAntropico sel = tblRegistros.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un caso de la tabla para editar.");
            return;
        }
        abrirFormulario(sel);
    }

    @FXML
    private void onAvanzarEstado() {
        RegistroImpactoAntropico sel = tblRegistros.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un caso de la tabla para avanzar su estado.");
            return;
        }
        try {
            sel.avanzarEstado();
            repository.actualizarCaso(sel);
            tblRegistros.refresh();
            actualizarIndicadores();
        } catch (IllegalStateException ex) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado límite", ex.getMessage());
        } catch (SQLException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de BD", "No se pudo actualizar el estado: " + ex.getMessage());
        }
    }

    @FXML
    private void onEliminarCaso() {
        RegistroImpactoAntropico sel = tblRegistros.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un caso de la tabla para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Eliminar el registro " + sel.getCodigoBitacora() + "?");
        confirm.setContentText("Esta acción eliminará el registro de MySQL.");
        Optional<ButtonType> resp = confirm.showAndWait();

        if (resp.isPresent() && resp.get() == ButtonType.OK) {
            try {
                repository.eliminarCaso(sel);
                actualizarIndicadores();
            } catch (SQLException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de BD", "No se pudo eliminar: " + ex.getMessage());
            }
        }
    }

    private void abrirFormulario(RegistroImpactoAntropico casoAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/ecoalerta/ecoalertaglobal/vistas/RegistroForm.fxml"));
            Parent root = loader.load();

            RegistroFormController formCtrl = loader.getController();
            formCtrl.inicializarDatos(repository, casoAEditar);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/ecoalerta/ecoalertaglobal/css/estilos.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle(casoAEditar == null ? "Registrar Nuevo Caso" : "Editar Caso " + casoAEditar.getCodigoBitacora());
            stage.showAndWait();

            tblRegistros.refresh();
            actualizarIndicadores();
        } catch (IOException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de vista", "No se pudo abrir el formulario: " + ex.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
