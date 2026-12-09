package cl.ecoalerta.ecoalertaglobal.controlador;

import cl.ecoalerta.ecoalertaglobal.modelo.*;
import cl.ecoalerta.ecoalertaglobal.persistencia.EcoAlertaRepository;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Optional;

public class RegistroFormController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtBitacora, txtEcorregion, txtEspecie, txtAnio, txtDistancia;
    @FXML private ComboBox<InspectorAmbiental> cmbInspector;

    // Específicos Tráfico
    @FXML private TextField txtBiomasa;
    @FXML private ComboBox<String> cmbCategoria;

    // Específicos Deforestación
    @FXML private TextField txtSuperficie;
    @FXML private ComboBox<String> cmbActividad;

    // Específicos Patrulla
    @FXML private TextField txtCapacidad, txtAgentes;

    private EcoAlertaRepository repository;
    private RegistroImpactoAntropico casoAEditar;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Tráfico y Caza Furtiva", "Deforestación y Extracción", "Patrulla de Fiscalización");
        cmbCategoria.getItems().addAll("vulnerable", "en peligro", "crítico");
        cmbActividad.getItems().addAll("tala ilegal", "minería", "monocultivo");
        cmbTipo.setValue("Tráfico y Caza Furtiva");
        onCambioTipo();
    }

    public void inicializarDatos(EcoAlertaRepository repository, RegistroImpactoAntropico casoAEditar) {
        this.repository = repository;
        this.casoAEditar = casoAEditar;
        cmbInspector.setItems(repository.getInspectoresObs());

        if (casoAEditar != null) {
            txtBitacora.setText(casoAEditar.getCodigoBitacora());
            txtBitacora.setDisable(true); // RF4: identificador no editable
            cmbTipo.setDisable(true);
            txtEcorregion.setText(casoAEditar.getCodigoEcorregion());
            txtEspecie.setText(casoAEditar.getEspecieOEcosistema());
            txtAnio.setText(String.valueOf(casoAEditar.getAnioDeteccion()));
            txtDistancia.setText(String.valueOf(casoAEditar.getDistanciaKm()));
            cmbInspector.setValue(casoAEditar.getInspector());

            if (casoAEditar instanceof TraficoCazaFurtiva t) {
                cmbTipo.setValue("Tráfico y Caza Furtiva");
                txtBiomasa.setText(String.valueOf(t.getBiomasaKg()));
                cmbCategoria.setValue(t.getCategoriaAmenaza());
            } else if (casoAEditar instanceof DeforestacionExtraccion d) {
                cmbTipo.setValue("Deforestación y Extracción");
                txtSuperficie.setText(String.valueOf(d.getSuperficieHa()));
                cmbActividad.setValue(d.getTipoActividad());
            } else if (casoAEditar instanceof PatrullaFiscalizacion p) {
                cmbTipo.setValue("Patrulla de Fiscalización");
                txtCapacidad.setText(String.valueOf(p.getCapacidadCargaKg()));
                txtAgentes.setText(String.valueOf(p.getCantidadAgentes()));
            }
            onCambioTipo();
        }
    }

    @FXML
    private void onCambioTipo() {
        String tipo = cmbTipo.getValue();
        boolean esTrafico = "Tráfico y Caza Furtiva".equals(tipo);
        boolean esDeforestacion = "Deforestación y Extracción".equals(tipo);
        boolean esPatrulla = "Patrulla de Fiscalización".equals(tipo);

        // RF6: Solo quedan habilitados los datos propios del tipo elegido
        txtBiomasa.setDisable(!esTrafico);
        cmbCategoria.setDisable(!esTrafico);

        txtSuperficie.setDisable(!esDeforestacion);
        cmbActividad.setDisable(!esDeforestacion);

        txtCapacidad.setDisable(!esPatrulla);
        txtAgentes.setDisable(!esPatrulla);
    }

    @FXML
    private void onNuevoInspector() {
        Dialog<InspectorAmbiental> dialog = new Dialog<>();
        dialog.setTitle("Nuevo Inspector Ambiental");
        dialog.setHeaderText("Registrar nuevo inspector en MySQL");

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(15));

        TextField txtRut = new TextField();
        txtRut.setPromptText("Ej: 12345678-9");
        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre completo");
        TextField txtTel = new TextField();
        txtTel.setPromptText("9 dígitos");

        grid.add(new Label("RUT:"), 0, 0); grid.add(txtRut, 1, 0);
        grid.add(new Label("Nombre:"), 0, 1); grid.add(txtNombre, 1, 1);
        grid.add(new Label("Teléfono:"), 0, 2); grid.add(txtTel, 1, 2);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnGuardar) {
                return new InspectorAmbiental(txtRut.getText(), txtNombre.getText(), txtTel.getText());
            }
            return null;
        });

        try {
            Optional<InspectorAmbiental> res = dialog.showAndWait();
            if (res.isPresent()) {
                repository.registrarInspector(res.get());
                cmbInspector.setValue(res.get());
            }
        } catch (IllegalArgumentException ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido", ex.getMessage());
        } catch (SQLException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de BD", "No se pudo guardar el inspector: " + ex.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            String bitacora = txtBitacora.getText();
            String ecorregion = txtEcorregion.getText();
            String especie = txtEspecie.getText();
            int anio = Integer.parseInt(txtAnio.getText().trim());
            double distancia = Double.parseDouble(txtDistancia.getText().trim());
            InspectorAmbiental inspector = cmbInspector.getValue();

            if (casoAEditar == null) {
                RegistroImpactoAntropico nuevo;
                String tipo = cmbTipo.getValue();
                if ("Tráfico y Caza Furtiva".equals(tipo)) {
                    double biomasa = Double.parseDouble(txtBiomasa.getText().trim());
                    nuevo = new TraficoCazaFurtiva(bitacora, ecorregion, especie, anio, distancia,
                            inspector, biomasa, cmbCategoria.getValue());
                } else if ("Deforestación y Extracción".equals(tipo)) {
                    double superficie = Double.parseDouble(txtSuperficie.getText().trim());
                    nuevo = new DeforestacionExtraccion(bitacora, ecorregion, especie, anio, distancia,
                            inspector, superficie, cmbActividad.getValue());
                } else {
                    double capacidad = Double.parseDouble(txtCapacidad.getText().trim());
                    int agentes = Integer.parseInt(txtAgentes.getText().trim());
                    nuevo = new PatrullaFiscalizacion(bitacora, ecorregion, especie, anio, distancia,
                            inspector, capacidad, agentes);
                }
                repository.registrarCaso(nuevo);
            } else {
                casoAEditar.setCodigoEcorregion(ecorregion);
                casoAEditar.setEspecieOEcosistema(especie);
                casoAEditar.setAnioDeteccion(anio);
                casoAEditar.setDistanciaKm(distancia);
                casoAEditar.setInspector(inspector);

                if (casoAEditar instanceof TraficoCazaFurtiva t) {
                    t.setBiomasaKg(Double.parseDouble(txtBiomasa.getText().trim()));
                    t.setCategoriaAmenaza(cmbCategoria.getValue());
                } else if (casoAEditar instanceof DeforestacionExtraccion d) {
                    d.setSuperficieHa(Double.parseDouble(txtSuperficie.getText().trim()));
                    d.setTipoActividad(cmbActividad.getValue());
                } else if (casoAEditar instanceof PatrullaFiscalizacion p) {
                    p.setCapacidadCargaKg(Double.parseDouble(txtCapacidad.getText().trim()));
                    p.setCantidadAgentes(Integer.parseInt(txtAgentes.getText().trim()));
                }
                repository.actualizarCaso(casoAEditar);
            }
            cerrar();
        } catch (NumberFormatException ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato numérico", "Revisa que año, distancia y los campos numéricos tengan números válidos.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de negocio", ex.getMessage());
        } catch (SQLException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de BD", "Error al guardar en MySQL: " + ex.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtBitacora.getScene().getWindow()).close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}