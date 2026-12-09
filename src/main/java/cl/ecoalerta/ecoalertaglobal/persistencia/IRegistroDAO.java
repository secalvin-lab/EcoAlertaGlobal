package cl.ecoalerta.ecoalertaglobal.persistencia;

import cl.ecoalerta.ecoalertaglobal.modelo.RegistroImpactoAntropico;
import java.sql.SQLException;
import java.util.List;

public interface IRegistroDAO {
    boolean insertar(RegistroImpactoAntropico registro) throws SQLException;
    boolean actualizar(RegistroImpactoAntropico registro) throws SQLException;
    boolean eliminar(String codigoBitacora) throws SQLException;
    List<RegistroImpactoAntropico> listarTodos() throws SQLException;
}
