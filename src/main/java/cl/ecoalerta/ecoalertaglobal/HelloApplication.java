package cl.ecoalerta.ecoalertaglobal;

import cl.ecoalerta.ecoalertaglobal.controlador.PrincipalController;
import cl.ecoalerta.ecoalertaglobal.persistencia.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        try {
            IInspectorDAO inspectorDAO = new InspectorDAOImpl();
            IRegistroDAO registroDAO = new RegistroDAOImpl(inspectorDAO);
            EcoAlertaRepository repository = new EcoAlertaRepository(inspectorDAO, registroDAO);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/ecoalerta/ecoalertaglobal/vistas/Principal.fxml"));
            Parent root = loader.load();

            PrincipalController controller = loader.getController();
            controller.setRepository(repository);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/ecoalerta/ecoalertaglobal/css/estilos.css").toExternalForm());

            stage.setTitle("EcoAlertaGlobal - Observatorio Ambiental");
            stage.setScene(scene);
            stage.show();
        } catch (SQLException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error de conexión");
            alert.setHeaderText("No se pudo conectar a MySQL (XAMPP)");
            alert.setContentText("Verifica que MySQL esté iniciado en XAMPP y la BD ecoalerta_db exista.\nDetalle: " + ex.getMessage());
            alert.showAndWait();
        }
    }
}
