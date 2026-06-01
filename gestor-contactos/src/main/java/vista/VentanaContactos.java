package vista;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.util.Locale;
import java.util.ResourceBundle;
import java.text.DateFormat;
import java.util.Date;
import controlador.MonitorConcurrencia;
import controlador.EventoConcurrencia;

/**
 * VentanaContactos - Interfaz gráfica con panel de monitoreo
 * Añade una pestaña adicional para visualizar eventos de concurrencia e importación JSON
 */
public class VentanaContactos extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    
    private ResourceBundle rb;
    private Locale localeActual;

    // Componentes Pestaña Contactos
    public JTextField txt_nombre, txt_telefono, txt_email, txt_buscar;
    public JComboBox<String> cmb_categoria;
    public JCheckBox chb_favorito;
    public JButton btn_add, btn_modificar, btn_eliminar, btn_exportar, btn_importar_json;
    public JList<String> lst_contactos;
    public DefaultListModel<String> modeloLista;
    public JProgressBar progressBar;
    
    private JLabel lblNombre, lblTelefono, lblEmail, lblCategoria, lblBuscar, 
                   lblTotal, lblFavoritos, lblCatMasUsada;
    private JTabbedPane tabbedPane;

    // Componentes Pestaña Estadísticas
    public JLabel lbl_total, lbl_favoritos, lbl_categoria;
    public JTable tbl_contactos;
    public DefaultTableModel modeloTabla;

    // Componentes Pestaña Monitoreo
    private DefaultTableModel modeloMonitor;
    private JTable tblMonitor;
    private JLabel lblTotalEventos, lblThreadsActivos, lblDuracionPromedio;
    private JLabel lblTotalEventosVal, lblThreadsActivosVal, lblDuracionPromedioVal;
    private JButton btnLimpiarMonitor;
    
    private MonitorConcurrencia monitor;

    public static void main(String[] args) {
        // Inicializamos el entorno visual moderno de FlatLaf antes de arrancar la GUI
        try {
            com.formdev.flatlaf.FlatDarkLaf.setup();
        } catch (Exception e) {
            System.err.println("No se pudo inicializar FlatLaf, usando tema nativo.");
        }

        EventQueue.invokeLater(() -> {
            try {
                VentanaContactos frame = new VentanaContactos();
                new controlador.LogicaContactos(frame);
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public VentanaContactos() {
        localeActual = new Locale("es", "ES");
        rb = ResourceBundle.getBundle("recursos.mensajes", localeActual);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle(rb.getString("titulo_ventana"));
        setBounds(100, 100, 900, 620);
        
        contentPane = new JPanel(new BorderLayout(0, 0));
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);

        // Barra de Menú
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(0, 0, 0));
        JMenu menuIdioma = new JMenu("Idioma / Language");
        menuIdioma.setForeground(new Color(0, 255, 0));
        
        JMenuItem itemEs = new JMenuItem("Español");
        itemEs.addActionListener(e -> actualizarIdioma(new Locale("es", "ES")));
        JMenuItem itemEn = new JMenuItem("English");
        itemEn.addActionListener(e -> actualizarIdioma(new Locale("en", "US")));
        JMenuItem itemRu = new JMenuItem("Русский");
        itemRu.addActionListener(e -> actualizarIdioma(new Locale("ru", "RU")));
        
        menuIdioma.add(itemEs);
        menuIdioma.add(itemEn);
        menuIdioma.add(itemRu);
        menuBar.add(menuIdioma);
        setJMenuBar(menuBar);

        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        contentPane.add(tabbedPane, BorderLayout.CENTER);

        //  PESTAÑA CONTACTOS 
        JPanel panelContactos = new JPanel(null);
        panelContactos.setBackground(Color.BLACK);
        tabbedPane.addTab(rb.getString("tab_contactos"), panelContactos);

        lblNombre = new JLabel(rb.getString("lbl_nombre"));
        lblNombre.setHorizontalAlignment(SwingConstants.RIGHT);
        lblNombre.setForeground(Color.GREEN);
        lblNombre.setBounds(10, 10, 100, 12);
        panelContactos.add(lblNombre);

        txt_nombre = new JTextField();
        txt_nombre.setBackground(new Color(0, 255, 0));
        txt_nombre.setBounds(120, 10, 150, 18);
        panelContactos.add(txt_nombre);

        lblTelefono = new JLabel(rb.getString("lbl_telefono"));
        lblTelefono.setHorizontalAlignment(SwingConstants.RIGHT);
        lblTelefono.setForeground(Color.GREEN);
        lblTelefono.setBounds(10, 35, 100, 12);
        panelContactos.add(lblTelefono);

        txt_telefono = new JTextField();
        txt_telefono.setBackground(new Color(0, 255, 0));
        txt_telefono.setBounds(120, 35, 150, 18);
        panelContactos.add(txt_telefono);

        lblEmail = new JLabel(rb.getString("lbl_email"));
        lblEmail.setHorizontalAlignment(SwingConstants.RIGHT);
        lblEmail.setForeground(Color.GREEN);
        lblEmail.setBounds(10, 60, 100, 12);
        panelContactos.add(lblEmail);

        txt_email = new JTextField();
        txt_email.setBackground(new Color(0, 255, 0));
        txt_email.setBounds(120, 60, 150, 18);
        panelContactos.add(txt_email);

        lblCategoria = new JLabel(rb.getString("lbl_categoria"));
        lblCategoria.setHorizontalAlignment(SwingConstants.RIGHT);
        lblCategoria.setForeground(Color.GREEN);
        lblCategoria.setBounds(10, 85, 100, 12);
        panelContactos.add(lblCategoria);

        cmb_categoria = new JComboBox<>();
        cmb_categoria.setForeground(new Color(0, 255, 0));
        cmb_categoria.setBackground(new Color(0, 100, 0));
        actualizarCategorias();
        cmb_categoria.setBounds(120, 85, 150, 20);
        panelContactos.add(cmb_categoria);

        chb_favorito = new JCheckBox(rb.getString("chk_favorito"));
        chb_favorito.setBackground(new Color(0, 128, 0));
        chb_favorito.setForeground(Color.GREEN);
        chb_favorito.setBounds(120, 110, 150, 20);
        panelContactos.add(chb_favorito);

        btn_add = new JButton(rb.getString("btn_add"));
        btn_add.setForeground(new Color(0, 255, 0));
        btn_add.setBackground(new Color(0, 100, 0));
        btn_add.setBounds(10, 140, 130, 35);
        panelContactos.add(btn_add);

        btn_modificar = new JButton(rb.getString("btn_modificar"));
        btn_modificar.setForeground(new Color(0, 255, 0));
        btn_modificar.setBackground(new Color(0, 100, 0));
        btn_modificar.setBounds(145, 140, 125, 35);
        panelContactos.add(btn_modificar);

        btn_eliminar = new JButton(rb.getString("btn_eliminar"));
        btn_eliminar.setForeground(new Color(255, 0, 0));
        btn_eliminar.setBackground(new Color(178, 34, 34));
        btn_eliminar.setBounds(10, 180, 130, 35);
        panelContactos.add(btn_eliminar);

        btn_exportar = new JButton(rb.getString("btn_exportar"));
        btn_exportar.setForeground(new Color(0, 255, 0));
        btn_exportar.setBackground(new Color(0, 100, 0));
        btn_exportar.setBounds(145, 180, 125, 35);
        panelContactos.add(btn_exportar);

        // NUEVO BOTÓN: Importar JSON (Ubicado debajo de eliminar/exportar)
        btn_importar_json = new JButton("Importar JSON");
        btn_importar_json.setForeground(new Color(0, 255, 0));
        btn_importar_json.setBackground(new Color(0, 100, 0));
        btn_importar_json.setBounds(10, 220, 260, 35);
        panelContactos.add(btn_importar_json);

        lblBuscar = new JLabel(rb.getString("lbl_buscar"));
        lblBuscar.setForeground(Color.GREEN);
        lblBuscar.setBounds(300, 10, 100, 12);
        panelContactos.add(lblBuscar);

        txt_buscar = new JTextField();
        txt_buscar.setBackground(new Color(0, 255, 0));
        txt_buscar.setBounds(300, 27, 200, 18);
        panelContactos.add(txt_buscar);

        modeloLista = new DefaultListModel<>();
        lst_contactos = new JList<>(modeloLista);
        lst_contactos.setForeground(new Color(0, 255, 0));
        lst_contactos.setBackground(new Color(128, 128, 128));
        JScrollPane scrollLista = new JScrollPane(lst_contactos);
        scrollLista.setBounds(300, 50, 250, 205); // Ajustado el alto para alineación
        panelContactos.add(scrollLista);

        // Se desplaza la barra de progreso hacia abajo para dar espacio al nuevo botón
        progressBar = new JProgressBar();
        progressBar.setForeground(new Color(0, 100, 0));
        progressBar.setBackground(new Color(0, 255, 0));
        progressBar.setStringPainted(true);
        progressBar.setBounds(10, 265, 540, 18);
        panelContactos.add(progressBar);

        //  PESTAÑA ESTADÍSTICAS 
        JPanel panelEstadisticas = new JPanel(null);
        panelEstadisticas.setBackground(Color.BLACK);
        tabbedPane.addTab(rb.getString("tab_estadisticas"), panelEstadisticas);

        lblTotal = new JLabel(rb.getString("lbl_total"));
        lblTotal.setForeground(Color.GREEN);
        lblTotal.setBounds(10, 10, 160, 13);
        panelEstadisticas.add(lblTotal);

        lbl_total = new JLabel("0");
        lbl_total.setForeground(Color.GREEN);
        lbl_total.setBounds(180, 10, 80, 13);
        panelEstadisticas.add(lbl_total);

        lblFavoritos = new JLabel(rb.getString("lbl_favoritos"));
        lblFavoritos.setForeground(Color.GREEN);
        lblFavoritos.setBounds(10, 33, 110, 13);
        panelEstadisticas.add(lblFavoritos);

        lbl_favoritos = new JLabel("0");
        lbl_favoritos.setForeground(Color.GREEN);
        lbl_favoritos.setBounds(180, 33, 80, 13);
        panelEstadisticas.add(lbl_favoritos);

        lblCatMasUsada = new JLabel(rb.getString("lbl_cat_mas_usada"));
        lblCatMasUsada.setForeground(Color.GREEN);
        lblCatMasUsada.setBounds(10, 56, 170, 13);
        panelEstadisticas.add(lblCatMasUsada);

        lbl_categoria = new JLabel("-");
        lbl_categoria.setForeground(Color.GREEN);
        lbl_categoria.setBounds(180, 56, 100, 13);
        panelEstadisticas.add(lbl_categoria);

        inicializarTabla();
        JScrollPane scrollTabla = new JScrollPane(tbl_contactos);
        scrollTabla.setBounds(10, 80, 840, 400);
        panelEstadisticas.add(scrollTabla);

        // PESTAÑA MONITOREO 
        JPanel panelMonitoreo = new JPanel(new BorderLayout(5, 5));
        panelMonitoreo.setBackground(Color.BLACK);
        panelMonitoreo.setBorder(new EmptyBorder(10, 10, 10, 10));
        tabbedPane.addTab("Monitoreo Concurrencia", panelMonitoreo);

        // Panel de estadísticas
        JPanel panelStats = new JPanel();
        panelStats.setLayout(new GridLayout(2, 3, 10, 10));
        panelStats.setBackground(new Color(50, 50, 50));
        panelStats.setBorder(new TitledBorder("Estadísticas de Concurrencia"));

        lblTotalEventos = new JLabel("Total Eventos:");
        lblTotalEventos.setForeground(Color.GREEN);
        lblTotalEventosVal = new JLabel("0");
        lblTotalEventosVal.setForeground(Color.YELLOW);
        lblTotalEventosVal.setFont(new Font("Arial", Font.BOLD, 16));
        panelStats.add(lblTotalEventos);
        panelStats.add(lblTotalEventosVal);

        lblThreadsActivos = new JLabel("Threads Activos:");
        lblThreadsActivos.setForeground(Color.GREEN);
        lblThreadsActivosVal = new JLabel("0");
        lblThreadsActivosVal.setForeground(Color.YELLOW);
        lblThreadsActivosVal.setFont(new Font("Arial", Font.BOLD, 16));
        panelStats.add(lblThreadsActivos);
        panelStats.add(lblThreadsActivosVal);

        lblDuracionPromedio = new JLabel("Duración Promedio:");
        lblDuracionPromedio.setForeground(Color.GREEN);
        lblDuracionPromedioVal = new JLabel("0 ms");
        lblDuracionPromedioVal.setForeground(Color.YELLOW);
        lblDuracionPromedioVal.setFont(new Font("Arial", Font.BOLD, 16));
        panelStats.add(lblDuracionPromedio);
        panelStats.add(lblDuracionPromedioVal);

        panelMonitoreo.add(panelStats, BorderLayout.NORTH);

        // Tabla de eventos
        modeloMonitor = new DefaultTableModel(
            new String[]{"Hora", "Tipo", "Thread", "Duración (ms)", "Estado"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblMonitor = new JTable(modeloMonitor);
        tblMonitor.setForeground(Color.GREEN);
        tblMonitor.setBackground(Color.DARK_GRAY);
        tblMonitor.getTableHeader().setBackground(new Color(0, 100, 0));
        tblMonitor.getTableHeader().setForeground(Color.GREEN);
        JScrollPane scrollMonitor = new JScrollPane(tblMonitor);
        panelMonitoreo.add(scrollMonitor, BorderLayout.CENTER);

        btnLimpiarMonitor = new JButton("Limpiar Historial");
        btnLimpiarMonitor.setBackground(new Color(100, 0, 0));
        btnLimpiarMonitor.setForeground(Color.WHITE);
        btnLimpiarMonitor.addActionListener(e -> {
            if (monitor != null) {
                monitor.limpiar();
                modeloMonitor.setRowCount(0);
                actualizarEstadisticasMonitor();
            }
        });
        panelMonitoreo.add(btnLimpiarMonitor, BorderLayout.SOUTH);
    }

    public void setMonitor(MonitorConcurrencia monitor) {
        this.monitor = monitor;
    }

    public void agregarEventoAlMonitor(EventoConcurrencia evento) {
        java.text.DateFormat fmt = java.text.DateFormat.getTimeInstance(
            java.text.DateFormat.MEDIUM, localeActual);
        
        modeloMonitor.insertRow(0, new Object[]{
            fmt.format(new Date(evento.getHoraInicio()
                .atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli())),
            evento.getTipo().getDescripcion(),
            evento.getNombreThread(),
            evento.getDuracionMs(),
            evento.isExito() ? "✓" : "✗"
        });

        // Mantener solo los últimos 50 eventos
        while (modeloMonitor.getRowCount() > 50) {
            modeloMonitor.removeRow(modeloMonitor.getRowCount() - 1);
        }

        actualizarEstadisticasMonitor();
    }

    public void actualizarEstadisticasMonitor() {
        if (monitor == null) return;

        lblTotalEventosVal.setText(String.valueOf(monitor.obtenerTotalEventos()));
        lblThreadsActivosVal.setText(String.valueOf(monitor.getThreadsActivos()));
        lblDuracionPromedioVal.setText(monitor.obtenerDuracionPromedio() + " ms");
    }

    private void actualizarIdioma(Locale nuevaLocale) {
        this.localeActual = nuevaLocale;
        this.rb = ResourceBundle.getBundle("recursos.mensajes", localeActual);
        
        setTitle(rb.getString("titulo_ventana"));
        tabbedPane.setTitleAt(0, rb.getString("tab_contactos"));
        tabbedPane.setTitleAt(1, rb.getString("tab_estadisticas"));
        
        lblNombre.setText(rb.getString("lbl_nombre"));
        lblTelefono.setText(rb.getString("lbl_telefono"));
        lblEmail.setText(rb.getString("lbl_email"));
        lblCategoria.setText(rb.getString("lbl_categoria"));
        lblBuscar.setText(rb.getString("lbl_buscar"));
        chb_favorito.setText(rb.getString("chk_favorito"));
        
        btn_add.setText(rb.getString("btn_add"));
        btn_modificar.setText(rb.getString("btn_modificar"));
        btn_eliminar.setText(rb.getString("btn_eliminar"));
        btn_exportar.setText(rb.getString("btn_exportar"));
        
        // Soporte internacional para el botón de importación desde bundle
        try {
            btn_importar_json.setText(rb.getString("btn_importar"));
        } catch (Exception e) {
            btn_importar_json.setText("Importar JSON");
        }
        
        lblTotal.setText(rb.getString("lbl_total"));
        lblFavoritos.setText(rb.getString("lbl_favoritos"));
        lblCatMasUsada.setText(rb.getString("lbl_cat_mas_usada"));
        
        actualizarCategorias();
        inicializarTabla();
    }

    private void actualizarCategorias() {
        cmb_categoria.setModel(new DefaultComboBoxModel<>(new String[]{
            rb.getString("cat_elegir"), rb.getString("cat_familia"), 
            rb.getString("cat_trabajo"), rb.getString("cat_amigos"), rb.getString("cat_otro")
        }));
    }

    private void inicializarTabla() {
        String[] columnas = {
            rb.getString("col_nom"), rb.getString("col_tel"), 
            rb.getString("col_mail"), rb.getString("col_cat"), rb.getString("col_fav")
        };
        
        if (modeloTabla == null) {
            modeloTabla = new DefaultTableModel(new Object[][]{}, columnas) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            tbl_contactos = new JTable(modeloTabla);
            tbl_contactos.setForeground(Color.GREEN);
            tbl_contactos.setBackground(Color.DARK_GRAY);
        } else {
            modeloTabla.setColumnIdentifiers(columnas);
        }
    }
}