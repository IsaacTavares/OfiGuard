package ofiguard.Services;

import ofiguard.Interfaces.GestionReporte;
import ofiguard.database.Conexion;
import ofiguard.models.Admin;
import ofiguard.models.Guardia;

import java.sql.*;
import java.time.LocalDate;

public class ImpInteReporte extends ConBD implements GestionReporte {

    @Override
    public boolean guardarReporte(Guardia guardia, Admin admin, LocalDate fecha, int idFalta, String observaciones) throws SQLException {
        String sqlInsertReporte = """
            INSERT INTO reporte (guardia_id_guardia, id_administrador, fecha_incidente_reporte, observacion_reporte)
            VALUES (?, ?, ?, ?)
        """;
        String sqlInsertReporteFalta = """
            INSERT INTO reporte_falta (reporte_id_reporte, falta_id_falta)
            VALUES (?, ?)
        """;

        try (Connection conn = new Conexion().conectar()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtReporte = conn.prepareStatement(sqlInsertReporte, Statement.RETURN_GENERATED_KEYS)) {

                int idGuardia = getIdGuardia(guardia);
                int idAdmin = getIdAdmin(admin);

                stmtReporte.setInt(1, idGuardia);
                stmtReporte.setInt(2, idAdmin);
                stmtReporte.setDate(3, Date.valueOf(fecha));
                stmtReporte.setString(4, observaciones);
                stmtReporte.executeUpdate();

                ResultSet keys = stmtReporte.getGeneratedKeys();
                if (!keys.next()) throw new SQLException("No se obtuvo el ID del reporte");
                int idReporte = keys.getInt(1);

                try (PreparedStatement stmtRF = conn.prepareStatement(sqlInsertReporteFalta)) {
                    stmtRF.setInt(1, idReporte);
                    stmtRF.setInt(2, idFalta);
                    stmtRF.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private int getIdGuardia(Guardia g) {
        try {
            return (int) Guardia.class.getMethod("getIdGuardia").invoke(g);
        } catch (Exception ignore) {
            try {
                return (int) Guardia.class.getMethod("getId").invoke(g);
            } catch (Exception e) {
                throw new RuntimeException("No encuentro getIdGuardia() ni getId() en Guardia");
            }
        }
    }

    private int getIdAdmin(Admin a) {
        try {
            return (int) Admin.class.getMethod("getIdAdministrador").invoke(a);
        } catch (Exception ignore) {
            try {
                return (int) Admin.class.getMethod("getId").invoke(a);
            } catch (Exception e) {
                throw new RuntimeException("No encuentro getIdAdministrador() ni getId() en Admin");
            }
        }
    }




    @Override
    public int crearNuevaFalta(String descripcion, int categoria, String observaciones) throws SQLException {
        String sql = """
    INSERT INTO falta (descripcion_falta, categoria_falta_id_categoria, orden_falta)
    VALUES (?, ?, ?)
""";
        try (Connection conn = new Conexion().conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, descripcion);
            ps.setInt(2, categoria);
            ps.setInt(3, 999); //999 es default son pruebas
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            throw new SQLException("No se obtuvo el ID generado de la falta");
        }
    }



    @Override
    public boolean editarReporte(int idReporte, Guardia guardia, Admin admin, LocalDate fecha, int idFalta, String observaciones) throws SQLException {
        String sqlUpdateReporte = """
        UPDATE reporte
        SET guardia_id_guardia = ?, id_administrador = ?, fecha_incidente_reporte = ?, observacion_reporte = ?
        WHERE id_reporte = ?
    """;

        String sqlUpdateReporteFalta = """
        UPDATE reporte_falta
        SET falta_id_falta = ?
        WHERE reporte_id_reporte = ?
    """;

        try (Connection conn = new Conexion().conectar()) {
            conn.setAutoCommit(false);

            try (
                    PreparedStatement stmtReporte = conn.prepareStatement(sqlUpdateReporte);
                    PreparedStatement stmtFalta = conn.prepareStatement(sqlUpdateReporteFalta)
            ) {
                int idGuardia = getIdGuardia(guardia);
                int idAdmin = getIdAdmin(admin);

                stmtReporte.setInt(1, idGuardia);
                stmtReporte.setInt(2, idAdmin);
                stmtReporte.setDate(3, Date.valueOf(fecha));
                stmtReporte.setString(4, observaciones);
                stmtReporte.setInt(5, idReporte);
                stmtReporte.executeUpdate();

                stmtFalta.setInt(1, idFalta);
                stmtFalta.setInt(2, idReporte);
                stmtFalta.executeUpdate();

                conn.commit();
                return true;

            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

}
