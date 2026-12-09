package cl.ecoalerta.ecoalertaglobal.persistencia;

import cl.ecoalerta.ecoalertaglobal.modelo.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RegistroDAOImpl implements IRegistroDAO {
    private final IInspectorDAO inspectorDAO;

    // Recibe IInspectorDAO para poder buscar al Inspector dueño de cada registro al leer desde MySQL
    public RegistroDAOImpl(IInspectorDAO inspectorDAO) {
        this.inspectorDAO = inspectorDAO;
    }

    @Override
    public boolean insertar(RegistroImpactoAntropico r) throws SQLException {
        String sql = "INSERT INTO registro_impacto (codigo_bitacora, tipo_caso, codigo_ecorregion, "
                + "especie_ecosistema, anio_deteccion, distancia_km, estado, rut_inspector, "
                + "biomasa_kg, categoria_amenaza, superficie_ha, tipo_actividad, "
                + "capacidad_carga_kg, cantidad_agentes, costo_estimado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarParametros(ps, r, false);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(RegistroImpactoAntropico r) throws SQLException {
        String sql = "UPDATE registro_impacto SET tipo_caso=?, codigo_ecorregion=?, "
                + "especie_ecosistema=?, anio_deteccion=?, distancia_km=?, estado=?, rut_inspector=?, "
                + "biomasa_kg=?, categoria_amenaza=?, superficie_ha=?, tipo_actividad=?, "
                + "capacidad_carga_kg=?, cantidad_agentes=?, costo_estimado=? "
                + "WHERE codigo_bitacora=?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarParametros(ps, r, true);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(String codigoBitacora) throws SQLException {
        String sql = "DELETE FROM registro_impacto WHERE codigo_bitacora = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoBitacora);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<RegistroImpactoAntropico> listarTodos() throws SQLException {
        List<RegistroImpactoAntropico> lista = new ArrayList<>();
        String sql = "SELECT * FROM registro_impacto";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String codigo = rs.getString("codigo_bitacora");
                String tipo = rs.getString("tipo_caso");
                String eco = rs.getString("codigo_ecorregion");
                String especie = rs.getString("especie_ecosistema");
                int anio = rs.getInt("anio_deteccion");
                double dist = rs.getDouble("distancia_km");
                EstadoCaso estado = EstadoCaso.valueOf(rs.getString("estado"));
                InspectorAmbiental insp = inspectorDAO.buscarPorRut(rs.getString("rut_inspector"));

                RegistroImpactoAntropico reg;
                if ("TRAFICO".equals(tipo)) {
                    reg = new TraficoCazaFurtiva(codigo, eco, especie, anio, dist, insp,
                            rs.getDouble("biomasa_kg"), rs.getString("categoria_amenaza"));
                } else if ("DEFORESTACION".equals(tipo)) {
                    reg = new DeforestacionExtraccion(codigo, eco, especie, anio, dist, insp,
                            rs.getDouble("superficie_ha"), rs.getString("tipo_actividad"));
                } else {
                    reg = new PatrullaFiscalizacion(codigo, eco, especie, anio, dist, insp,
                            rs.getDouble("capacidad_carga_kg"), rs.getInt("cantidad_agentes"));
                }
                reg.setEstado(estado);
                lista.add(reg);
            }
        }
        return lista;
    }

    // Método auxiliar para no repetir los 15 parámetros en INSERT y UPDATE
    private void asignarParametros(PreparedStatement ps, RegistroImpactoAntropico r, boolean esUpdate) throws SQLException {
        int i = 1;
        if (!esUpdate) {
            ps.setString(i++, r.getCodigoBitacora());
        }

        if (r instanceof TraficoCazaFurtiva t) {
            ps.setString(i++, "TRAFICO");
            ps.setString(i++, r.getCodigoEcorregion());
            ps.setString(i++, r.getEspecieOEcosistema());
            ps.setInt(i++, r.getAnioDeteccion());
            ps.setDouble(i++, r.getDistanciaKm());
            ps.setString(i++, r.getEstado().name());
            ps.setString(i++, r.getInspector().getRut());
            ps.setDouble(i++, t.getBiomasaKg());
            ps.setString(i++, t.getCategoriaAmenaza());
            ps.setNull(i++, Types.DECIMAL);
            ps.setNull(i++, Types.VARCHAR);
            ps.setNull(i++, Types.DECIMAL);
            ps.setNull(i++, Types.INTEGER);
        } else if (r instanceof DeforestacionExtraccion d) {
            ps.setString(i++, "DEFORESTACION");
            ps.setString(i++, r.getCodigoEcorregion());
            ps.setString(i++, r.getEspecieOEcosistema());
            ps.setInt(i++, r.getAnioDeteccion());
            ps.setDouble(i++, r.getDistanciaKm());
            ps.setString(i++, r.getEstado().name());
            ps.setString(i++, r.getInspector().getRut());
            ps.setNull(i++, Types.DECIMAL);
            ps.setNull(i++, Types.VARCHAR);
            ps.setDouble(i++, d.getSuperficieHa());
            ps.setString(i++, d.getTipoActividad());
            ps.setNull(i++, Types.DECIMAL);
            ps.setNull(i++, Types.INTEGER);
        } else if (r instanceof PatrullaFiscalizacion p) {
            ps.setString(i++, "PATRULLA");
            ps.setString(i++, r.getCodigoEcorregion());
            ps.setString(i++, r.getEspecieOEcosistema());
            ps.setInt(i++, r.getAnioDeteccion());
            ps.setDouble(i++, r.getDistanciaKm());
            ps.setString(i++, r.getEstado().name());
            ps.setString(i++, r.getInspector().getRut());
            ps.setNull(i++, Types.DECIMAL);
            ps.setNull(i++, Types.VARCHAR);
            ps.setNull(i++, Types.DECIMAL);
            ps.setNull(i++, Types.VARCHAR);
            ps.setDouble(i++, p.getCapacidadCargaKg());
            ps.setInt(i++, p.getCantidadAgentes());
        }

        ps.setDouble(i++, r.calcularCostoEstimado());
        if (esUpdate) {
            ps.setString(i, r.getCodigoBitacora()); // Va en el WHERE codigo_bitacora=?
        }
    }
}
