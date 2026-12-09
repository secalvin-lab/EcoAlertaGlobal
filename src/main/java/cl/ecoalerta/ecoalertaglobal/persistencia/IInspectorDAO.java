package cl.ecoalerta.ecoalertaglobal.persistencia;

import cl.ecoalerta.ecoalertaglobal.modelo.InspectorAmbiental;
import java.sql.SQLException;
import java.util.List;

public interface IInspectorDAO {
    boolean insertar(InspectorAmbiental inspector) throws SQLException;
    List<InspectorAmbiental> listarTodos() throws SQLException;
    InspectorAmbiental buscarPorRut(String rut) throws SQLException;
}
