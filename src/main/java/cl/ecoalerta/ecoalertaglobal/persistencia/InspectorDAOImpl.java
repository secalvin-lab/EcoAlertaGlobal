package cl.ecoalerta.ecoalertaglobal.persistencia;

import cl.ecoalerta.ecoalertaglobal.modelo.InspectorAmbiental;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InspectorDAOImpl implements IInspectorDAO {

    @Override
    public boolean insertar(InspectorAmbiental inspector) throws SQLException {
        String sql = "INSERT INTO inspector_ambiental (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, inspector.getRut());
            ps.setString(2, inspector.getNombreCompleto());
            ps.setString(3, inspector.getTelefono());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<InspectorAmbiental> listarTodos() throws SQLException {
        List<InspectorAmbiental> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM inspector_ambiental";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new InspectorAmbiental(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                ));
            }
        }
        return lista;
    }

    @Override
    public InspectorAmbiental buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono FROM inspector_ambiental WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new InspectorAmbiental(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );
                }
            }
        }
        return null;
    }
}