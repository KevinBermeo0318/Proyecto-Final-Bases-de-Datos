package ui;

import config.DatabaseConfig;
import dao.MedicoDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class MainWindow extends JFrame {
    private final MedicoDAO dao = new MedicoDAO();
    private String rolActual;
    private JTable tablaPacientes;
    private JTable tablaCitas;
    private JComboBox<String> selectorMedico;
    private JLabel estadoPacientes;
    private JLabel estadoCitas;

    public MainWindow() {
        setTitle("Centro Médico Salud Vital");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ImageIcon icono=obtenerLogo(64);
        if(icono!=null)setIconImage(icono.getImage());
        mostrarLogin();
    }

    private void mostrarLogin() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(18,28,18,28));
        p.setPreferredSize(new Dimension(380,370));
        JTextField usuario = new JTextField(22);
        JPasswordField clave = new JPasswordField(22);
        GridBagConstraints gbc=new GridBagConstraints();
        gbc.gridx=0; gbc.gridy=0; gbc.gridwidth=2; gbc.insets=new Insets(4,4,10,4);
        gbc.anchor=GridBagConstraints.CENTER; gbc.fill=GridBagConstraints.NONE;
        ImageIcon logo=obtenerLogo(130);
        if(logo!=null)p.add(new JLabel(logo),gbc);
        gbc.gridy++; gbc.insets=new Insets(0,4,16,4);
        JLabel titulo=new JLabel("Centro Médico Salud Vital",SwingConstants.CENTER);
        titulo.setFont(new Font("Arial",Font.BOLD,17));
        p.add(titulo,gbc);
        gbc.gridwidth=1; gbc.gridx=0; gbc.gridy++; gbc.anchor=GridBagConstraints.LINE_START;
        gbc.insets=new Insets(4,4,3,4);
        p.add(new JLabel("Usuario"),gbc);
        gbc.gridx=1; gbc.anchor=GridBagConstraints.LINE_END;
        JLabel acceso=new JLabel("Acceso seguro");
        acceso.setForeground(new Color(90,100,110));
        p.add(acceso,gbc);
        gbc.gridx=0; gbc.gridy++; gbc.gridwidth=2; gbc.fill=GridBagConstraints.HORIZONTAL;
        gbc.anchor=GridBagConstraints.CENTER; gbc.insets=new Insets(0,4,10,4);
        p.add(usuario,gbc);
        gbc.gridy++; gbc.gridwidth=1; gbc.gridx=0; gbc.fill=GridBagConstraints.NONE;
        gbc.anchor=GridBagConstraints.LINE_START; gbc.insets=new Insets(4,4,3,4);
        p.add(new JLabel("Contraseña"),gbc);
        gbc.gridy++; gbc.gridwidth=2; gbc.fill=GridBagConstraints.HORIZONTAL;
        gbc.anchor=GridBagConstraints.CENTER; gbc.insets=new Insets(0,4,4,4);
        p.add(clave,gbc);
        int r = JOptionPane.showConfirmDialog(this,p,"Ingreso al sistema",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
        if(r != JOptionPane.OK_OPTION) System.exit(0);
        try {
            if(!dao.login(usuario.getText().trim(),new String(clave.getPassword()))) throw new Exception("Credenciales incorrectas");
            rolActual=dao.rol(usuario.getText().trim());
            construirVentana();
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this,e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
            mostrarLogin();
        }
    }

    private void construirVentana() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(34,126,172));
        header.setBorder(BorderFactory.createEmptyBorder(12,15,12,15));
        JLabel title = new JLabel("Centro Médico Salud Vital");
        title.setForeground(Color.WHITE); title.setFont(new Font("Arial",Font.BOLD,24));
        JLabel perfil = new JLabel("Perfil: "+rolActual);
        perfil.setForeground(Color.WHITE);
        ImageIcon logo=obtenerLogo(92);
        if(logo!=null)header.add(new JLabel(logo),BorderLayout.WEST);
        header.add(title,BorderLayout.CENTER); header.add(perfil,BorderLayout.EAST);
        add(header,BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Pacientes", panelPacientes());
        tabs.addTab("Citas", panelCitas());
        tabs.addTab("Catálogos y costos", panelAdministracion());
        tabs.addTab("Reportes", panelReportes());
        add(tabs,BorderLayout.CENTER);
    }

    private JPanel panelPacientes() {
        JPanel p=new JPanel(new BorderLayout(8,8));
        JPanel form=new JPanel(new GridLayout(3,4,8,8));
        JTextField id=new JTextField(), nombres=new JTextField(), apellidos=new JTextField(), telefono=new JTextField();
        JComboBox<String> tipo=new JComboBox<>(new String[]{"AFILIADO","PARTICULAR","CONVENIO_EMPRESARIAL"});
        JComboBox<String> asegura=new JComboBox<>(new String[]{"Ninguna","Seguros Salud Plus","Colsalud Empresarial"});
        id.setToolTipText("Identificación única del paciente.");
        telefono.setToolTipText("Opcional. Acepta números, espacios, paréntesis y el signo +.");
        form.add(new JLabel("Identificación")); form.add(id); form.add(new JLabel("Nombres")); form.add(nombres);
        form.add(new JLabel("Apellidos")); form.add(apellidos); form.add(new JLabel("Teléfono")); form.add(telefono);
        form.add(new JLabel("Tipo")); form.add(tipo); form.add(new JLabel("Aseguradora")); form.add(asegura);
        tablaPacientes=new JTable();
        estadoPacientes=new JLabel(" ");
        JButton crear=new JButton("Registrar paciente"), refrescar=new JButton("Actualizar lista");
        JButton ejemplos=new JButton("Agregar ejemplos (10 pacientes)");
        JButton duplicados=new JButton("Revisar nombres repetidos");
        crear.addActionListener(e->{
            if(!rolActual.equals("RECEPCIONISTA")&&!rolActual.equals("ADMINISTRADOR")) return;
            String identificacion=id.getText().trim();
            String nombrePaciente=nombres.getText().trim();
            String apellidoPaciente=apellidos.getText().trim();
            String telefonoPaciente=telefono.getText().trim();
            if(identificacion.isEmpty()||nombrePaciente.isEmpty()||apellidoPaciente.isEmpty()){
                JOptionPane.showMessageDialog(this,"Identificación, nombres y apellidos son obligatorios.","Datos incompletos",JOptionPane.WARNING_MESSAGE);
                return;
            }
            if(!telefonoPaciente.isEmpty()&&!telefonoPaciente.matches("[0-9+() -]{7,20}")){
                JOptionPane.showMessageDialog(this,"Revise el teléfono: use de 7 a 20 caracteres numéricos.","Teléfono inválido",JOptionPane.WARNING_MESSAGE);
                return;
            }
            try{
                for(Object[] existente:dao.listarPacientes()){
                    if(identificacion.equalsIgnoreCase(existente[0].toString())){
                        JOptionPane.showMessageDialog(this,"Ya existe un paciente con esa identificación. No se creó otro registro.",
                                "Paciente repetido",JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    String mismoNombre=(nombrePaciente+" "+apellidoPaciente).trim().replaceAll("\\s+"," ").toLowerCase(Locale.ROOT);
                    String nombreExistente=(existente[1]+" "+existente[2]).toString().trim().replaceAll("\\s+"," ").toLowerCase(Locale.ROOT);
                    String telefonoExistente=existente[5]==null?"":existente[5].toString().trim();
                    if(mismoNombre.equals(nombreExistente)&&!telefonoPaciente.isEmpty()&&telefonoPaciente.equals(telefonoExistente)){
                        int confirmar=JOptionPane.showConfirmDialog(this,
                                "Ya existe un registro con el mismo nombre y teléfono, pero otra identificación.\n¿Desea continuar de todas formas?",
                                "Posible paciente duplicado",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
                        if(confirmar!=JOptionPane.YES_OPTION)return;
                        break;
                    }
                }
                dao.crearPaciente(identificacion,nombrePaciente,apellidoPaciente,
                    tipo.getSelectedItem().toString(),telefonoPaciente,asegura.getSelectedItem().toString());
                JOptionPane.showMessageDialog(this,"Paciente registrado correctamente.","Registro exitoso",JOptionPane.INFORMATION_MESSAGE);
                id.setText(""); nombres.setText(""); apellidos.setText(""); telefono.setText("");
                id.requestFocusInWindow();
                refrescarPacientes();
            }catch(Exception ex){mostrarErrorRegistro("paciente",ex);}
        });
        refrescar.addActionListener(e->refrescarPacientes());
        ejemplos.addActionListener(e->agregarEjemplos());
        duplicados.addActionListener(e->revisarPacientesRepetidos());
        JPanel acciones=new JPanel(new FlowLayout(FlowLayout.LEFT)); acciones.add(crear); acciones.add(refrescar); acciones.add(ejemplos); acciones.add(duplicados);
        JPanel pie=new JPanel(new BorderLayout()); pie.add(estadoPacientes,BorderLayout.NORTH); pie.add(acciones,BorderLayout.SOUTH);
        p.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        p.add(form,BorderLayout.NORTH); p.add(new JScrollPane(tablaPacientes),BorderLayout.CENTER); p.add(pie,BorderLayout.SOUTH);
        refrescarPacientes();
        return p;
    }

    private JPanel panelCitas() {
        JPanel p=new JPanel(new BorderLayout(8,8));
        JPanel form=new JPanel(new GridLayout(3,4,8,8));
        JTextField paciente=new JTextField(), fecha=new JTextField(LocalDate.now().plusDays(1).toString()), hora=new JTextField("08:00:00");
        JComboBox<String> tipo=new JComboBox<>(new String[]{"General","Especializada","Odontologica","Urgencias"});
        JTextField especialidad=new JTextField();
        selectorMedico=new JComboBox<>();
        paciente.setToolTipText("Ejemplos: DEMO-1001, DEMO-1002 o DEMO-1003.");
        fecha.setToolTipText("Formato AAAA-MM-DD. La fecha debe ser hoy o futura.");
        hora.setToolTipText("Use formato 09:30 o 09:30:00.");
        selectorMedico.setToolTipText("Cada opción muestra el registro médico y su especialidad.");
        form.add(new JLabel("Identificación del paciente")); form.add(paciente);
        form.add(new JLabel("Tipo consulta")); form.add(tipo);
        form.add(new JLabel("Médico (registro y especialidad)")); form.add(selectorMedico);
        form.add(new JLabel("Fecha (AAAA-MM-DD)")); form.add(fecha);
        form.add(new JLabel("Hora (HH:MM o HH:MM:SS)")); form.add(hora);
        form.add(new JLabel("Especialidad a consultar")); form.add(especialidad);
        tablaCitas=new JTable();
        estadoCitas=new JLabel(" ");
        JButton agendar=new JButton("Agendar"), llegada=new JButton("Registrar llegada"), disponibles=new JButton("Médicos disponibles"),
                costo=new JButton("Calcular costo"), finalizar=new JButton("Finalizar/Generar factura"),
                actualizarMedicos=new JButton("Actualizar médicos"), refrescarCitas=new JButton("Actualizar citas"),
                revisarCitas=new JButton("Revisar citas repetidas");
        agendar.addActionListener(e->{
            Object seleccion=selectorMedico.getSelectedItem();
            if(seleccion==null||seleccion.toString().startsWith("No hay")){JOptionPane.showMessageDialog(this,"No hay médicos seleccionables. Actualice la lista de médicos.");return;}
            if(paciente.getText().trim().isEmpty()){
                JOptionPane.showMessageDialog(this,"Escriba la identificación de un paciente registrado.","Dato requerido",JOptionPane.WARNING_MESSAGE);
                return;
            }
            String registro=seleccion.toString().split("\\|",2)[0].trim();
            try{
                LocalDate fechaCita=LocalDate.parse(fecha.getText().trim());
                LocalTime horaCita=LocalTime.parse(hora.getText().trim());
                if(fechaCita.isBefore(LocalDate.now())){
                    JOptionPane.showMessageDialog(this,"La fecha de la cita no puede estar en el pasado.","Fecha inválida",JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if(fechaCita.isEqual(LocalDate.now())&&horaCita.isBefore(LocalTime.now())){
                    JOptionPane.showMessageDialog(this,"La hora de la cita ya pasó. Seleccione una hora futura.","Hora inválida",JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String horaNormalizada=horaCita.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                if(hayCitaDelPaciente(paciente.getText().trim(),fechaCita.toString(),horaNormalizada)){
                    JOptionPane.showMessageDialog(this,"Este paciente ya tiene una cita en esa fecha y hora.",
                            "Cita repetida",JOptionPane.WARNING_MESSAGE);
                    return;
                }
                boolean ok=dao.agendar(paciente.getText().trim(),registro,tipo.getSelectedItem().toString(),fechaCita.toString(),horaNormalizada);
                if(ok){JOptionPane.showMessageDialog(this,"Cita agendada correctamente.","Registro exitoso",JOptionPane.INFORMATION_MESSAGE);refrescarCitas();}
                else JOptionPane.showMessageDialog(this,"No se insertó la cita. Verifique paciente, médico y tipo de consulta.","No se agendó",JOptionPane.WARNING_MESSAGE);
            }
            catch(Exception ex){mostrarErrorRegistro("cita",ex);}
        });
        llegada.addActionListener(e->{
            int f=tablaCitas.getSelectedRow(); if(f<0){JOptionPane.showMessageDialog(this,"Seleccione una cita");return;}
            try{int modelo=tablaCitas.convertRowIndexToModel(f);int id=Integer.parseInt(tablaCitas.getModel().getValueAt(modelo,0).toString());JOptionPane.showMessageDialog(this,dao.registrarLlegada(id)? "Llegada registrada":"La cita no está agendada");refrescarCitas();}
            catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
        });
        disponibles.addActionListener(e->mostrarListado("Médicos disponibles",new String[]{"Identificación","Nombres","Apellidos","Especialidad","Registro"},leerMedicos(especialidad.getText().trim())));
        actualizarMedicos.addActionListener(e->cargarMedicos());
        refrescarCitas.addActionListener(e->refrescarCitas());
        revisarCitas.addActionListener(e->revisarCitasRepetidas());
        costo.addActionListener(e->{
            try{double v=dao.costoConsulta(tipo.getSelectedItem().toString(),paciente.getText().trim());
                JOptionPane.showMessageDialog(this,v<0?"No se encontró el paciente o el tipo":"Costo total: $"+String.format("%.2f",v));}
            catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
        });
        finalizar.addActionListener(e->{
            int f=tablaCitas.getSelectedRow(); if(f<0){JOptionPane.showMessageDialog(this,"Seleccione una cita");return;}
            try{int modelo=tablaCitas.convertRowIndexToModel(f);int id=Integer.parseInt(tablaCitas.getModel().getValueAt(modelo,0).toString());
                JOptionPane.showMessageDialog(this,dao.finalizarFactura(id));refrescarCitas();}
            catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
        });
        JPanel botones=new JPanel(new FlowLayout(FlowLayout.CENTER)); botones.add(estadoCitas); botones.add(agendar); botones.add(llegada);
        botones.add(disponibles); botones.add(costo); botones.add(finalizar);
        botones.add(actualizarMedicos); botones.add(refrescarCitas); botones.add(revisarCitas);
        p.add(form,BorderLayout.NORTH); p.add(new JScrollPane(tablaCitas),BorderLayout.CENTER); p.add(botones,BorderLayout.SOUTH);
        cargarMedicos();
        refrescarCitas();
        return p;
    }

    private void cargarMedicos() {
        String registroAnterior = selectorMedico == null || selectorMedico.getSelectedItem() == null
                ? null : selectorMedico.getSelectedItem().toString().split("\\|",2)[0].trim();
        List<Object[]> medicos = leerMedicos("");
        selectorMedico.removeAllItems();
        for (Object[] m : medicos) {
            selectorMedico.addItem(m[4] + " | " + nombreMedicoVisible(m[4].toString(),m[1].toString(),m[2].toString()) + " (" + m[3] + ")");
        }
        if (selectorMedico.getItemCount() == 0) selectorMedico.addItem("No hay médicos registrados");
        if (registroAnterior != null) {
            for (int i=0;i<selectorMedico.getItemCount();i++) {
                if (selectorMedico.getItemAt(i).startsWith(registroAnterior + " | ")) {
                    selectorMedico.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void agregarEjemplos() {
        String fecha = LocalDate.now().plusDays(1).toString();
        Object[][] ejemplos = {
            {"DEMO-1001","Ana","Montoya","3005550101","PARTICULAR","Ninguna","RM-1001","General","09:00:00"},
            {"DEMO-1002","Juan","Pardo","3005550102","CONVENIO_EMPRESARIAL","Colsalud Empresarial","RM-1002","Especializada","10:00:00"},
            {"DEMO-1003","Sara","Lopez","3005550103","AFILIADO","Seguros Salud Plus","RM-1003","Odontologica","11:00:00"},
            {"DEMO-1004","Diego","Cardenas","3005550104","AFILIADO","Seguros Salud Plus","RM-1004","Urgencias","12:00:00"},
            {"DEMO-1005","Valentina","Ruiz","3005550105","CONVENIO_EMPRESARIAL","Colsalud Empresarial","RM-1001","General","13:00:00"},
            {"DEMO-1006","Mateo","Castillo","3005550106","PARTICULAR","Ninguna","RM-1002","Especializada","14:00:00"},
            {"DEMO-1007","Camila","Torres","3005550107","AFILIADO","Seguros Salud Plus","RM-1003","Odontologica","15:00:00"},
            {"DEMO-1008","Sofia","Mendoza","3005550108","CONVENIO_EMPRESARIAL","Colsalud Empresarial","RM-1004","Urgencias","16:00:00"},
            {"DEMO-1009","Carlos","Fuentes","3005550109","PARTICULAR","Ninguna","RM-1001","General","17:00:00"},
            {"DEMO-1010","Lucia","Herrera","3005550110","AFILIADO","Seguros Salud Plus","RM-1002","Especializada","18:00:00"}
        };
        try {
            Set<String> identificaciones = new HashSet<>();
            for (Object[] paciente : dao.listarPacientes()) identificaciones.add(paciente[0].toString());
            int nuevosPacientes = 0;
            for (Object[] ejemplo : ejemplos) {
                String identificacion = ejemplo[0].toString();
                if (!identificaciones.contains(identificacion)) {
                    dao.crearPaciente(identificacion, ejemplo[1].toString(), ejemplo[2].toString(),
                            ejemplo[4].toString(), ejemplo[3].toString(), ejemplo[5].toString());
                    nuevosPacientes++;
                }
            }

            Set<String> pacientesConCita = new HashSet<>();
            for (Object[] cita : dao.listarCitas()) pacientesConCita.add(cita[1].toString());
            int nuevasCitas = 0;
            for (Object[] ejemplo : ejemplos) {
                String identificacion = ejemplo[0].toString();
                if (!pacientesConCita.contains(identificacion)) {
                    dao.agendar(ejemplo[0].toString(), ejemplo[6].toString(), ejemplo[7].toString(), fecha, ejemplo[8].toString());
                    nuevasCitas++;
                }
            }
            refrescarPacientes();
            refrescarCitas();
            String resumen=nuevosPacientes==0&&nuevasCitas==0
                    ?"Los ejemplos ya estaban cargados. No se crearon pacientes ni citas repetidas."
                    :"Ejemplos agregados correctamente.";
            JOptionPane.showMessageDialog(this,
                    resumen+"\nPacientes nuevos: " + nuevosPacientes +
                    "\nCitas nuevas: " + nuevasCitas +
                    (nuevasCitas>0?"\nFecha de las citas: "+fecha:"") +
                    "\nPaquete de prueba: DEMO-1001 a DEMO-1010.",
                    "Datos de demostración", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,"No se pudieron cargar todos los ejemplos: " + ex.getMessage(),
                    "Error cargando ejemplos",JOptionPane.ERROR_MESSAGE);
            refrescarPacientes();
            refrescarCitas();
        }
    }

    private JPanel panelAdministracion() {
        JPanel p=new JPanel(new BorderLayout(8,8));
        JTextField tipo=new JTextField("General"), costo=new JTextField(), asegura=new JTextField("Seguros Salud Plus"), descuento=new JTextField();
        JPanel f=new JPanel(new GridLayout(2,4,6,6));
        f.add(new JLabel("Tipo consulta")); f.add(tipo); f.add(new JLabel("Nuevo costo")); f.add(costo);
        f.add(new JLabel("Aseguradora")); f.add(asegura); f.add(new JLabel("Descuento %")); f.add(descuento);
        JButton bCosto=new JButton("Modificar costo"), bDesc=new JButton("Modificar descuento");
        bCosto.addActionListener(e->{if(!rolActual.equals("ADMINISTRADOR")){JOptionPane.showMessageDialog(this,"Solo administradores");return;}try{JOptionPane.showMessageDialog(this,dao.actualizarCostoConsulta(tipo.getText().trim(),Double.parseDouble(costo.getText()))?"Costo actualizado":"No encontrado");}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage());}});
        bDesc.addActionListener(e->{if(!rolActual.equals("ADMINISTRADOR")){JOptionPane.showMessageDialog(this,"Solo administradores");return;}try{JOptionPane.showMessageDialog(this,dao.actualizarDescuento(asegura.getText().trim(),Double.parseDouble(descuento.getText()))?"Descuento actualizado":"No encontrado");}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage());}});
        JPanel b=new JPanel(); b.add(bCosto);b.add(bDesc);
        JTable tabla=new JTable();
        p.add(f,BorderLayout.NORTH);p.add(new JScrollPane(tabla),BorderLayout.CENTER);p.add(b,BorderLayout.SOUTH);
        cargarTabla(tabla,new String[]{"Tipo","Nombre","Detalle"},leerCatalogo());
        return p;
    }

    private JPanel panelReportes() {
        JPanel p=new JPanel(new BorderLayout(8,8));
        JPanel f=new JPanel(new FlowLayout());
        JTextField anio=new JTextField("2026",5), mes=new JTextField("12",3);
        JButton mensual=new JButton("Ingresos adicionales mensuales"), citas=new JButton("Citas agendadas"),
                estadisticas=new JButton("Estadísticas"), catalogo=new JButton("Servicios y especialidades");
        f.add(new JLabel("Año"));f.add(anio);f.add(new JLabel("Mes"));f.add(mes);
        f.add(mensual);f.add(citas);f.add(estadisticas);f.add(catalogo);
        mensual.addActionListener(e->{try{mostrarListado("Ingresos mensuales",new String[]{"Servicio","Cantidad","Ingresos"},leerMensual(Integer.parseInt(anio.getText()),Integer.parseInt(mes.getText())));}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage());}});
        citas.addActionListener(e->mostrarListado("Citas agendadas",citasCols(),leerCitas()));
        estadisticas.addActionListener(e->mostrarListado("Estadísticas",new String[]{"Indicador","Valor"},leerEstadisticas()));
        catalogo.addActionListener(e->mostrarListado("Servicios y especialidades",new String[]{"Tipo","Nombre","Descripción"},leerCatalogo()));
        p.add(f,BorderLayout.NORTH);
        JTextArea info=new JTextArea("Reportes disponibles:\n- Servicios y especialidades\n- Citas médicas\n- Consolidado mensual\n- Ocupación, servicios más solicitados y cancelación");
        info.setEditable(false); info.setFont(new Font("Monospaced",Font.PLAIN,14)); p.add(info,BorderLayout.CENTER);
        return p;
    }

    private void mostrarListado(String titulo,String[] cols,List<Object[]> filas){
        JDialog d=new JDialog(this,titulo,true); JTable t=new JTable(); cargarTabla(t,cols,filas);
        d.add(new JScrollPane(t));d.setSize(900,450);d.setLocationRelativeTo(this);d.setVisible(true);
    }
    private void cargarTabla(JTable tabla,String[] columnas,List<Object[]> filas){
        DefaultTableModel m=new DefaultTableModel(columnas,0){public boolean isCellEditable(int r,int c){return false;}};
        for(Object[] fila:filas)m.addRow(fila);
        tabla.setModel(m);
        tabla.setRowHeight(26);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        TableRowSorter<DefaultTableModel> sorter=new TableRowSorter<>(m);
        tabla.setRowSorter(sorter);
        int fecha=-1;
        int hora=-1;
        for(int i=0;i<m.getColumnCount();i++){
            if("Fecha".equals(m.getColumnName(i)))fecha=i;
            if("Hora".equals(m.getColumnName(i)))hora=i;
        }
        if(fecha>=0&&hora>=0){
            sorter.setSortKeys(Arrays.asList(
                    new RowSorter.SortKey(fecha,SortOrder.ASCENDING),
                    new RowSorter.SortKey(hora,SortOrder.ASCENDING)));
        }
    }
    private void refrescarPacientes(){
        if(tablaPacientes!=null){
            List<Object[]> filas=leerPacientes();
            cargarTabla(tablaPacientes,new String[]{"Identificación","Nombres","Apellidos","Tipo","Aseguradora","Teléfono"},filas);
            if(estadoPacientes!=null)estadoPacientes.setText("Registros encontrados: "+filas.size());
        }
    }
    private void refrescarCitas(){
        if(tablaCitas!=null){
            List<Object[]> filas=leerCitas();
            cargarTabla(tablaCitas,citasCols(),filas);
            if(estadoCitas!=null)estadoCitas.setText("Citas: "+filas.size()+" · Ordenadas por fecha y hora");
        }
    }
    private String[] citasCols(){return new String[]{"ID","Identificación","Paciente","Médico","Consulta","Fecha","Hora","Estado"};}
    private List<Object[]> leerPacientes(){try{return dao.listarPacientes();}catch(Exception e){mostrarErrorLectura("pacientes",e);return java.util.Collections.emptyList();}}
    private List<Object[]> leerCitas(){
        try{
            List<Object[]> citas=dao.listarCitas();
            for(Object[] cita:citas) if("Laura".equals(cita[3])) cita[3]="Laura Sandoval";
            Collections.sort(citas,new Comparator<Object[]>(){
                @Override public int compare(Object[] a,Object[] b){
                    int porFecha=String.valueOf(a[5]).compareTo(String.valueOf(b[5]));
                    return porFecha!=0?porFecha:String.valueOf(a[6]).compareTo(String.valueOf(b[6]));
                }
            });
            return citas;
        }catch(Exception e){mostrarErrorLectura("citas",e);return java.util.Collections.emptyList();}
    }
    private List<Object[]> leerMedicos(String especialidad){
        try{
            List<Object[]> medicos=dao.medicosDisponibles(especialidad);
            for(Object[] medico:medicos) if("RM-1001".equals(medico[4])){medico[1]="Laura";medico[2]="Sandoval";}
            return medicos;
        }catch(Exception ex){mostrarErrorLectura("médicos",ex);return java.util.Collections.emptyList();}
    }
    private List<Object[]> leerMensual(int a,int m){try{return dao.reporteServiciosMensual(a,m);}catch(Exception ex){mostrarErrorLectura("reporte mensual",ex);return java.util.Collections.emptyList();}}
    private List<Object[]> leerEstadisticas(){try{return dao.estadisticas();}catch(Exception ex){mostrarErrorLectura("estadísticas",ex);return java.util.Collections.emptyList();}}
    private List<Object[]> leerCatalogo(){try{return dao.listaEspecialidadesServicios();}catch(Exception ex){mostrarErrorLectura("catálogo",ex);return java.util.Collections.emptyList();}}
    private void mostrarErrorLectura(String recurso,Exception e){
        JOptionPane.showMessageDialog(this,"No se pudieron cargar " + recurso + ":\n" + e.getMessage(),
                "Error de lectura",JOptionPane.ERROR_MESSAGE);
    }
    private String nombreMedicoVisible(String registro,String nombres,String apellidos){
        if("RM-1001".equals(registro))return "Laura Sandoval";
        return nombres+" "+apellidos;
    }
    private void mostrarErrorRegistro(String entidad,Exception e){
        Throwable causa=e;
        while(causa!=null){
            if(causa instanceof SQLException&&"23000".equals(((SQLException)causa).getSQLState())){
                String mensaje=entidad.equals("paciente")
                        ?"La identificación ya está registrada. Compruebe el número e inténtelo de nuevo."
                        :"No se pudo guardar la cita. Verifique que el paciente exista y que el médico no tenga otra cita en esa fecha y hora.";
                JOptionPane.showMessageDialog(this,mensaje,"No se pudo registrar",JOptionPane.WARNING_MESSAGE);
                return;
            }
            causa=causa.getCause();
        }
        String mensaje=e instanceof java.time.format.DateTimeParseException
                ?"Revise el formato de fecha (AAAA-MM-DD) y hora (HH:MM o HH:MM:SS)."
                :"No se pudo registrar el "+entidad+": "+e.getMessage();
        JOptionPane.showMessageDialog(this,mensaje,"Error de registro",JOptionPane.ERROR_MESSAGE);
    }

    private boolean hayCitaDelPaciente(String identificacion,String fecha,String hora)throws SQLException{
        for(Object[] cita:dao.listarCitas()){
            if(identificacion.equalsIgnoreCase(cita[1].toString())
                    &&fecha.equals(cita[5].toString())
                    &&hora.equals(cita[6].toString())){
                return true;
            }
        }
        return false;
    }

    private void revisarPacientesRepetidos(){
        try{
            Map<String,List<Object[]>> grupos=new HashMap<>();
            for(Object[] paciente:dao.listarPacientes()){
                String clave=(paciente[1]+" "+paciente[2]).toString().trim().replaceAll("\\s+"," ").toLowerCase(Locale.ROOT);
                grupos.computeIfAbsent(clave,k->new ArrayList<>()).add(paciente);
            }
            List<Object[]> candidatos=new ArrayList<>();
            for(List<Object[]> grupo:grupos.values()){
                if(grupo.size()>1){
                    for(Object[] paciente:grupo)candidatos.add(new Object[]{
                            paciente[0],paciente[1]+" "+paciente[2],paciente[3],paciente[4],paciente[5]});
                }
            }
            if(candidatos.isEmpty()){
                JOptionPane.showMessageDialog(this,"No se encontraron pacientes con el mismo nombre completo.",
                        "Revisión de pacientes",JOptionPane.INFORMATION_MESSAGE);
            }else{
                JOptionPane.showMessageDialog(this,
                        "Se encontraron nombres coincidentes. Verifique la identificación antes de decidir si son la misma persona.",
                        "Posibles duplicados",JOptionPane.WARNING_MESSAGE);
                mostrarListado("Posibles pacientes repetidos",
                        new String[]{"Identificación","Nombre completo","Tipo","Aseguradora","Teléfono"},candidatos);
            }
        }catch(Exception ex){mostrarErrorLectura("pacientes repetidos",ex);}
    }

    private void revisarCitasRepetidas(){
        try{
            Map<String,List<Object[]>> grupos=new HashMap<>();
            for(Object[] cita:dao.listarCitas()){
                String clave=cita[1]+"|"+cita[5]+"|"+cita[6];
                grupos.computeIfAbsent(clave,k->new ArrayList<>()).add(cita);
            }
            List<Object[]> repetidas=new ArrayList<>();
            for(List<Object[]> grupo:grupos.values())if(grupo.size()>1)repetidas.addAll(grupo);
            if(repetidas.isEmpty()){
                JOptionPane.showMessageDialog(this,"No se encontraron citas repetidas para un mismo paciente, fecha y hora.",
                        "Revisión de citas",JOptionPane.INFORMATION_MESSAGE);
            }else{
                mostrarListado("Citas que requieren revisión",citasCols(),repetidas);
            }
        }catch(Exception ex){mostrarErrorLectura("citas repetidas",ex);}
    }

    private ImageIcon obtenerLogo(int tamano){
        File archivo=new File("assets","logo_salud_vital.jpeg");
        if(!archivo.isFile()){
            System.err.println("No se encontró el logo: "+archivo.getAbsolutePath());
            return null;
        }
        ImageIcon original=new ImageIcon(archivo.getAbsolutePath());
        if(original.getIconWidth()<=0){
            System.err.println("No se pudo leer el logo: "+archivo.getAbsolutePath());
            return null;
        }
        Image escalada=original.getImage().getScaledInstance(tamano,tamano,Image.SCALE_SMOOTH);
        return new ImageIcon(escalada);
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> {
            if (!DatabaseConfig.testConnection()) {
                JOptionPane.showMessageDialog(null,
                    "No se pudo conectar a MySQL.\nInicie MySQL y ejecute sql/base.sql antes de abrir el sistema.",
                    "Error de conexión", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new MainWindow().setVisible(true);
        });
    }
}
