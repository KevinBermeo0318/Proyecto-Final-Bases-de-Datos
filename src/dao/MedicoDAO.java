package dao;

import config.DatabaseConfig;
import java.sql.*;
import java.util.*;

public class MedicoDAO {
    public boolean login(String usuario, String clave) throws SQLException {
        String sql = "SELECT 1 FROM usuarios WHERE nombre_usuario = ? AND clave = ? AND activo = TRUE";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, usuario);
            p.setString(2, clave);
            try (ResultSet r = p.executeQuery()) { return r.next(); }
        }
    }

    public String rol(String usuario) throws SQLException {
        String sql = "SELECT rol FROM usuarios WHERE nombre_usuario = ? AND activo = TRUE";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, usuario);
            try (ResultSet r = p.executeQuery()) { return r.next() ? r.getString(1) : null; }
        }
    }

    public boolean crearPaciente(String identificacion, String nombres, String apellidos,
                                 String tipo, String telefono, String aseguradora) throws SQLException {
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement p = c.prepareStatement(
                    "INSERT INTO personas (identificacion,nombres,apellidos,telefono) VALUES (?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                p.setString(1, identificacion); p.setString(2, nombres); p.setString(3, apellidos); p.setString(4, telefono);
                p.executeUpdate();
                try (ResultSet k = p.getGeneratedKeys()) {
                    k.next();
                    int personaId = k.getInt(1);
                    try (PreparedStatement q = c.prepareStatement(
                            "INSERT INTO pacientes (id_persona,id_tipo_paciente,id_aseguradora) " +
                            "VALUES (?,(SELECT id_tipo_paciente FROM tipos_paciente WHERE nombre=?), " +
                            "(SELECT id_aseguradora FROM aseguradoras WHERE nombre=?))")) {
                        q.setInt(1, personaId); q.setString(2, tipo); q.setString(3, aseguradora);
                        q.executeUpdate();
                    }
                }
            }
            c.commit();
            return true;
        } catch (SQLException e) {
            throw e;
        }
    }

    public List<Object[]> listarPacientes() throws SQLException {
        String sql = "SELECT p.identificacion,p.nombres,p.apellidos,tp.nombre,a.nombre,p.telefono " +
                     "FROM pacientes pc JOIN personas p ON p.id_persona=pc.id_persona " +
                     "JOIN tipos_paciente tp ON tp.id_tipo_paciente=pc.id_tipo_paciente " +
                     "LEFT JOIN aseguradoras a ON a.id_aseguradora=pc.id_aseguradora " +
                     "WHERE pc.activo=TRUE ORDER BY p.apellidos,p.nombres";
        List<Object[]> out = new ArrayList<>();
        try (Connection c = DatabaseConfig.getConnection();
             Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) out.add(new Object[]{
                r.getString(1),r.getString(2),r.getString(3),r.getString(4),
                r.getObject(5)==null?"N/A":r.getString(5),r.getString(6)});
        }
        return out;
    }

    public List<Object[]> medicosDisponibles(String especialidad) throws SQLException {
        String sql = "SELECT pe.identificacion,pe.nombres,pe.apellidos,e.nombre,m.registro_medico " +
                     "FROM medicos m JOIN personas pe ON pe.id_persona=m.id_persona " +
                     "JOIN medico_especialidad me ON me.id_medico=m.id_medico " +
                     "JOIN especialidades e ON e.id_especialidad=me.id_especialidad " +
                     "WHERE m.activo=TRUE AND (?='' OR e.nombre=?) ORDER BY pe.apellidos";
        List<Object[]> out = new ArrayList<>();
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, especialidad); p.setString(2, especialidad);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) out.add(new Object[]{r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5)});
            }
        }
        return out;
    }

    public double costoConsulta(String tipo, String identificacion) throws SQLException {
        String sql = "SELECT tc.costo - (tc.costo * COALESCE(a.descuento_porcentaje,0)/100) " +
                     "FROM tipos_consulta tc, pacientes pc JOIN personas pe ON pc.id_persona=pe.id_persona " +
                     "LEFT JOIN aseguradoras a ON a.id_aseguradora=pc.id_aseguradora " +
                     "WHERE tc.nombre=? AND pe.identificacion=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, tipo); p.setString(2, identificacion);
            try (ResultSet r = p.executeQuery()) { return r.next()?r.getDouble(1):-1; }
        }
    }

    public boolean agendar(String identificacionPaciente, String registroMedico,
                           String tipoConsulta, String fecha, String hora) throws SQLException {
        String sql = "INSERT INTO citas (id_paciente,id_medico,id_tipo_consulta,fecha,hora) " +
                     "VALUES ((SELECT pc.id_paciente FROM pacientes pc JOIN personas pe ON pe.id_persona=pc.id_persona WHERE pe.identificacion=?), " +
                     "(SELECT id_medico FROM medicos WHERE registro_medico=?), " +
                     "(SELECT id_tipo_consulta FROM tipos_consulta WHERE nombre=?),?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, identificacionPaciente); p.setString(2, registroMedico);
            p.setString(3, tipoConsulta); p.setDate(4, java.sql.Date.valueOf(fecha)); p.setTime(5, java.sql.Time.valueOf(hora));
            return p.executeUpdate()>0;
        }
    }

    public boolean registrarLlegada(int idCita) throws SQLException {
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement p = c.prepareStatement(
                 "UPDATE citas SET estado='EN_CURSO' WHERE id_cita=? AND estado='AGENDADA'")) {
            p.setInt(1,idCita); return p.executeUpdate()>0;
        }
    }

    public String finalizarFactura(int idCita) throws SQLException {
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            int atencionId;
            try (PreparedStatement p = c.prepareStatement(
                    "SELECT id_atencion FROM atenciones WHERE id_cita=?",
                    ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)) {
                p.setInt(1, idCita);
                try (ResultSet r = p.executeQuery()) {
                    if (r.next()) atencionId = r.getInt(1);
                    else {
                        try (PreparedStatement q = c.prepareStatement(
                                "INSERT INTO atenciones (id_cita,id_paciente,id_medico,fecha_hora_inicio) " +
                                "SELECT id_cita,id_paciente,id_medico,NOW() FROM citas WHERE id_cita=?",
                                Statement.RETURN_GENERATED_KEYS)) {
                            q.setInt(1, idCita); q.executeUpdate();
                            try (ResultSet k = q.getGeneratedKeys()) { k.next(); atencionId = k.getInt(1); }
                        }
                    }
                }
            }
            double consulta, descuento, servicios;
            try (PreparedStatement p = c.prepareStatement(
                    "SELECT tc.costo, COALESCE(tc.costo*a.descuento_porcentaje/100,0) " +
                    "FROM citas ci JOIN tipos_consulta tc ON tc.id_tipo_consulta=ci.id_tipo_consulta " +
                    "JOIN pacientes pc ON pc.id_paciente=ci.id_paciente " +
                    "LEFT JOIN aseguradoras a ON a.id_aseguradora=pc.id_aseguradora " +
                    "WHERE ci.id_cita=?")) {
                p.setInt(1, idCita);
                try (ResultSet r = p.executeQuery()) { r.next(); consulta=r.getDouble(1); descuento=r.getDouble(2); }
            }
            try (PreparedStatement p = c.prepareStatement(
                    "SELECT COALESCE(SUM(cantidad*valor_unitario),0) FROM consumos_servicio WHERE id_atencion=?")) {
                p.setInt(1, atencionId);
                try (ResultSet r = p.executeQuery()) { r.next(); servicios=r.getDouble(1); }
            }
            double total = consulta - descuento + servicios;
            int facturaId;
            try (PreparedStatement p = c.prepareStatement(
                    "INSERT INTO facturas (id_atencion,subtotal_consulta,descuento,subtotal_servicios,total,estado) " +
                    "VALUES (?,?,?,?,?,'EN_DEUDA')",
                    Statement.RETURN_GENERATED_KEYS)) {
                p.setInt(1,atencionId); p.setDouble(2,consulta); p.setDouble(3,descuento);
                p.setDouble(4,servicios); p.setDouble(5,total); p.executeUpdate();
                try (ResultSet k=p.getGeneratedKeys()) { k.next(); facturaId=k.getInt(1); }
            }
            try (PreparedStatement p=c.prepareStatement("INSERT INTO deudas (id_factura,saldo,estado) VALUES (?,?,'PENDIENTE')")) {
                p.setInt(1,facturaId); p.setDouble(2,total); p.executeUpdate();
            }
            try (PreparedStatement p=c.prepareStatement("UPDATE citas SET estado='FINALIZADA' WHERE id_cita=?")) {
                p.setInt(1,idCita); p.executeUpdate();
            }
            c.commit();
            return "Factura y deuda registradas. Total: $" + String.format("%.2f",total);
        } catch (SQLException e) { throw e; }
    }

    public boolean actualizarCostoConsulta(String tipo, double costo) throws SQLException {
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE tipos_consulta SET costo=? WHERE nombre=?")) {
            p.setDouble(1,costo); p.setString(2,tipo); return p.executeUpdate()>0;
        }
    }

    public boolean actualizarDescuento(String aseguradora, double descuento) throws SQLException {
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement p = c.prepareStatement(
                 "UPDATE aseguradoras SET descuento_porcentaje=? WHERE nombre=?")) {
            p.setDouble(1,descuento); p.setString(2, aseguradora); return p.executeUpdate()>0;
        }
    }

    public List<Object[]> listarCitas() throws SQLException {
        String sql = "SELECT c.id_cita,pe.identificacion,pe.nombres,pe.apellidos," +
                     "pm.nombres,tc.nombre,c.fecha,c.hora,c.estado FROM citas c " +
                     "JOIN pacientes pc ON pc.id_paciente=c.id_paciente JOIN personas pe ON pe.id_persona=pc.id_persona " +
                     "JOIN medicos m ON m.id_medico=c.id_medico JOIN personas pm ON pm.id_persona=m.id_persona " +
                     "JOIN tipos_consulta tc ON tc.id_tipo_consulta=c.id_tipo_consulta ORDER BY c.fecha DESC,c.hora";
        List<Object[]> out = new ArrayList<>();
        try (Connection c=DatabaseConfig.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery(sql)) {
            while(r.next()) out.add(new Object[]{r.getInt(1),r.getString(2),r.getString(3)+" "+r.getString(4),
                r.getString(5),r.getString(6),r.getDate(7),r.getTime(8),r.getString(9)});
        }
        return out;
    }

    public List<Object[]> reporteServiciosMensual(int anio, int mes) throws SQLException {
        String sql="SELECT ts.nombre,COUNT(cs.id_consumo),SUM(cs.cantidad*cs.valor_unitario) " +
                   "FROM consumos_servicio cs JOIN tipos_servicio ts ON ts.id_tipo_servicio=cs.id_tipo_servicio " +
                   "WHERE YEAR(cs.fecha_hora)=? AND MONTH(cs.fecha_hora)=? GROUP BY ts.id_tipo_servicio,ts.nombre ORDER BY SUM(cs.cantidad*cs.valor_unitario) DESC";
        List<Object[]> out=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setInt(1,anio); p.setInt(2,mes);
            try(ResultSet r=p.executeQuery()){while(r.next())out.add(new Object[]{r.getString(1),r.getInt(2),r.getDouble(3)});}
        }
        return out;
    }

    public List<Object[]> estadisticas() throws SQLException {
        List<Object[]> out=new ArrayList<>();
        String[] sqls={
          "SELECT 'Porcentaje ocupacion medicos',ROUND(COUNT(*)/(SELECT COUNT(*) FROM citas)*100,2) FROM citas WHERE estado IN ('EN_CURSO','FINALIZADA')",
          "SELECT ts.nombre,COUNT(*) FROM consumos_servicio cs JOIN tipos_servicio ts ON ts.id_tipo_servicio=cs.id_tipo_servicio GROUP BY ts.nombre ORDER BY COUNT(*) DESC",
          "SELECT 'Tasa cancelacion',ROUND(SUM(estado='CANCELADA')/COUNT(*)*100,2) FROM citas"};
        try(Connection c=DatabaseConfig.getConnection(); Statement s=c.createStatement()) {
            for(String sql:sqls) try(ResultSet r=s.executeQuery(sql)){while(r.next())out.add(new Object[]{r.getString(1),r.getObject(2)});}
        }
        return out;
    }

    public List<Object[]> listaEspecialidadesServicios() throws SQLException {
        List<Object[]> out=new ArrayList<>();
        String sql="SELECT 'Especialidad',nombre,descripcion FROM especialidades UNION ALL SELECT 'Servicio',nombre,descripcion FROM tipos_servicio";
        try(Connection c=DatabaseConfig.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery(sql)){while(r.next())out.add(new Object[]{r.getString(1),r.getString(2),r.getString(3)});}
        return out;
    }
}
