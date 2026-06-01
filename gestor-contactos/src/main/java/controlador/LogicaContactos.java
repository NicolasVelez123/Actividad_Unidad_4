package controlador;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import modelo.Persona;
import modelo.PersonaDAO;
import vista.VentanaContactos;

public class LogicaContactos {

    private VentanaContactos vista;
    private PersonaDAO dao;
    private List<Persona> listaMemoria;
    private MonitorConcurrencia monitor;

    public LogicaContactos(VentanaContactos vista) {
        this.vista = vista;
        this.dao = new PersonaDAO();
        this.listaMemoria = new ArrayList<>();
        this.monitor = new MonitorConcurrencia();
        
        // Conectar el monitor a la vista para las estadísticas en tiempo real
        this.vista.setMonitor(monitor);
        
        // Cargar datos iniciales y arrancar escuchadores
        cargarDatosIniciales();
        inicializarEventos();
    }

    private void cargarDatosIniciales() {
        monitor.incrementarThreadsCreados();
        new Thread(() -> {
            long inicio = System.currentTimeMillis();
            boolean exito = false;
            try {
                List<Persona> cargados = dao.leerArchivo();
                synchronized (listaMemoria) {
                    listaMemoria.clear();
                    listaMemoria.addAll(cargados);
                }
                actualizarInterfaz();
                exito = true;
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                long duracion = System.currentTimeMillis() - inicio;
                monitor.registrarEvento(new EventoConcurrencia(
                    EventoConcurrencia.TipoEvento.LECTURA_COMPLETA,
                    Thread.currentThread().getName(),
                    duracion,
                    exito
                ));
                monitor.incrementarThreadsFinalizados();
                vista.actualizarEstadisticasMonitor();
            }
        }).start();
    }

    private void inicializarEventos() {
        // Evento Añadir Contacto
        vista.btn_add.addActionListener(e -> añadirContacto());

        // Evento Modificar Contacto
        vista.btn_modificar.addActionListener(e -> modificarContacto());

        // Evento Eliminar Contacto
        vista.btn_eliminar.addActionListener(e -> eliminarContacto());

        // Evento Exportar CSV
        vista.btn_exportar.addActionListener(e -> exportarA_CSV());

        // IMPLEMENTACIÓN PASO 3.b: Evento Importar JSON Externo
        vista.btn_importar_json.addActionListener(e -> importarContactosJSON());

        // Evento de Selección en la Tabla para rellenar campos
        vista.tbl_contactos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && vista.tbl_contactos.getSelectedRow() != -1) {
                int fila = vista.tbl_contactos.getSelectedRow();
                vista.txt_nombre.setText(vista.modeloTabla.getValueAt(fila, 0).toString());
                vista.txt_telefono.setText(vista.modeloTabla.getValueAt(fila, 1).toString());
                vista.txt_email.setText(vista.modeloTabla.getValueAt(fila, 2).toString());
                vista.cmb_categoria.setSelectedItem(vista.modeloTabla.getValueAt(fila, 3).toString());
                vista.chb_favorito.setSelected((Boolean) vista.modeloTabla.getValueAt(fila, 4));
            }
        });

        // Buscador interactivo en tiempo real utilizando DocumentListener
        vista.txt_buscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrar(); }
            
            private void filtrar() {
                String query = vista.txt_buscar.getText().toLowerCase().trim();
                actualizarTablaYLista(query);
            }
        });
    }

    private void añadirContacto() {
        String nombre = vista.txt_nombre.getText().trim();
        String telf = vista.txt_telefono.getText().trim();
        String email = vista.txt_email.getText().trim();
        String cat = vista.cmb_categoria.getSelectedItem().toString();
        boolean fav = vista.chb_favorito.isSelected();

        if (nombre.isEmpty() || telf.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "El nombre y el teléfono son obligatorios.");
            return;
        }

        Persona nueva = new Persona(nombre, telf, email, cat, fav);

        monitor.incrementarThreadsCreados();
        new Thread(() -> {
            long inicio = System.currentTimeMillis();
            boolean exito = false;
            try {
                // Simulación de pequeña latencia de red/disco para observar la barra de progreso
                simularLatencia(20);
                
                synchronized (listaMemoria) {
                    listaMemoria.add(nueva);
                }
                dao.guardarTodos(listaMemoria);
                actualizarInterfaz();
                limpiarCampos();
                exito = true;
            } catch (IOException ex) {
                ex.printStackTrace();
            } finally {
                long duracion = System.currentTimeMillis() - inicio;
                monitor.registrarEvento(new EventoConcurrencia(
                    EventoConcurrencia.TipoEvento.ESCRITURA,
                    Thread.currentThread().getName(),
                    duracion,
                    exito
                ));
                monitor.incrementarThreadsFinalizados();
            }
        }).start();
    }

    private void modificarContacto() {
        int filaSeleccionada = vista.tbl_contactos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(vista, "Selecciona un contacto de la tabla para modificar.");
            return;
        }

        String nombreOriginal = vista.modeloTabla.getValueAt(filaSeleccionada, 0).toString();

        monitor.incrementarThreadsCreados();
        new Thread(() -> {
            long inicio = System.currentTimeMillis();
            boolean exito = false;
            try {
                simularLatencia(15);
                synchronized (listaMemoria) {
                    for (Persona p : listaMemoria) {
                        if (p.getNombre().equals(nombreOriginal)) {
                            p.setNombre(vista.txt_nombre.getText().trim());
                            p.setTelefono(vista.txt_telefono.getText().trim());
                            p.setEmail(vista.txt_email.getText().trim());
                            p.setCategoria(vista.cmb_categoria.getSelectedItem().toString());
                            p.setFavorito(vista.chb_favorito.isSelected());
                            break;
                        }
                    }
                }
                dao.guardarTodos(listaMemoria);
                actualizarInterfaz();
                limpiarCampos();
                exito = true;
            } catch (IOException ex) {
                ex.printStackTrace();
            }  finally {
                long duracion = System.currentTimeMillis() - inicio;
                monitor.registrarEvento(new EventoConcurrencia(
                    EventoConcurrencia.TipoEvento.MODIFICACION,
                    Thread.currentThread().getName(),
                    duracion,
                    exito
                ));
                monitor.incrementarThreadsFinalizados();
            }
        }).start();
    }

    private void eliminarContacto() {
        int filaSeleccionada = vista.tbl_contactos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(vista, "Selecciona un contacto de la tabla para eliminar.");
            return;
        }

        String nombreEliminar = vista.modeloTabla.getValueAt(filaSeleccionada, 0).toString();

        monitor.incrementarThreadsCreados();
        new Thread(() -> {
            long inicio = System.currentTimeMillis();
            boolean exito = false;
            try {
                simularLatencia(10);
                synchronized (listaMemoria) {
                    listaMemoria.removeIf(p -> p.getNombre().equals(nombreEliminar));
                }
                dao.guardarTodos(listaMemoria);
                actualizarInterfaz();
                limpiarCampos();
                exito = true;
            } catch (IOException ex) {
                ex.printStackTrace();
            } finally {
                long duracion = System.currentTimeMillis() - inicio;
                monitor.registrarEvento(new EventoConcurrencia(
                    EventoConcurrencia.TipoEvento.ELIMINACION,
                    Thread.currentThread().getName(),
                    duracion,
                    exito
                ));
                monitor.incrementarThreadsFinalizados();
            }
        }).start();
    }

    private void exportarA_CSV() {
        monitor.incrementarThreadsCreados();
        new Thread(() -> {
            long inicio = System.currentTimeMillis();
            boolean exito = false;
            try {
                simularLatencia(30);
                List<Persona> clon;
                synchronized (listaMemoria) {
                    clon = new ArrayList<>(listaMemoria);
                }
                dao.exportarCSV(clon);
                exito = true;
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(vista, "¡Base de datos exportada a contactos_exportados.csv!"));
            } catch (IOException ex) {
                ex.printStackTrace();
            } finally {
                long duracion = System.currentTimeMillis() - inicio;
                monitor.registrarEvento(new EventoConcurrencia(
                    EventoConcurrencia.TipoEvento.EXPORTACION,
                    Thread.currentThread().getName(),
                    duracion,
                    exito
                ));
                monitor.incrementarThreadsFinalizados();
            }
        }).start();
    }

    /**
     * IMPLEMENTACIÓN PASO 3.b: Carga un archivo JSON externo en un hilo secundario 
     * concurrente y mezcla los contactos con el almacén principal.
     */
    private void importarContactosJSON() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Seleccionar archivo de contactos JSON");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos JSON (*.json)", "json"));
        
        int seleccion = fileChooser.showOpenDialog(vista);
        
        if (seleccion == JFileChooser.APPROVE_OPTION) {
            File archivoSeleccionado = fileChooser.getSelectedFile();
            
            monitor.incrementarThreadsCreados();
            new Thread(() -> {
                long inicio = System.currentTimeMillis();
                boolean exito = false;
                try {
                    simularLatencia(25); // Simulación interactiva de carga masiva
                    
                    // Deserializamos usando Gson desde el archivo externo
                    List<Persona> nuevosContactos = dao.importarJSONExterno(archivoSeleccionado);
                    
                    // Bloqueamos la lista para evitar condiciones de carrera concurrentes
                    synchronized (listaMemoria) {
                        listaMemoria.addAll(nuevosContactos);
                    }
                    
                    // Consolidamos la mezcla en nuestro JSON base local
                    dao.guardarTodos(listaMemoria);
                    
                    // Refrescamos pantallas
                    actualizarInterfaz();
                    exito = true;
                    
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(vista, "¡Contactos importados y combinados con éxito!"));
                } catch (Exception ex) {
                    ex.printStackTrace();
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(vista, "Error crítico al procesar el archivo JSON externo."));
                } finally {
                    long duracion = System.currentTimeMillis() - inicio;
                    monitor.registrarEvento(new EventoConcurrencia(
                        EventoConcurrencia.TipoEvento.LECTURA_COMPLETA, 
                        Thread.currentThread().getName(), 
                        duracion, 
                        exito
                    ));
                    monitor.incrementarThreadsFinalizados();
                }
            }).start();
        }
    }

    // --- MÉTODOS AUXILIARES DE INTERFAZ GRÁFICA ---

    private void actualizarInterfaz() {
        SwingUtilities.invokeLater(() -> {
            actualizarTablaYLista("");
            calcularEstadisticas();
            vista.actualizarEstadisticasMonitor();
        });
    }

    private void actualizarTablaYLista(String filtro) {
        vista.modeloTabla.setRowCount(0);
        vista.modeloLista.clear();

        synchronized (listaMemoria) {
            for (Persona p : listaMemoria) {
                if (filtro.isEmpty() || p.getNombre().toLowerCase().contains(filtro) || p.getTelefono().contains(filtro)) {
                    // Cargar Tabla Estática
                    vista.modeloTabla.addRow(new Object[]{
                        p.getNombre(), p.getTelefono(), p.getEmail(), p.getCategoria(), p.isFavorito()
                    });
                    // Cargar Lista Dinámica
                    vista.modeloLista.addElement(p.getNombre() + " - " + p.getTelefono());
                }
            }
        }
    }

    private void calcularEstadisticas() {
        int total = 0;
        int favs = 0;
        java.util.Map<String, Integer> mapaCat = new java.util.HashMap<>();

        synchronized (listaMemoria) {
            total = listaMemoria.size();
            for (Persona p : listaMemoria) {
                if (p.isFavorito()) favs++;
                mapaCat.put(p.getCategoria(), mapaCat.getOrDefault(p.getCategoria(), 0) + 1);
            }
        }

        String catMasUsada = "-";
        int max = 0;
        for (java.util.Map.Entry<String, Integer> entry : mapaCat.entrySet()) {
            if (entry.getValue() > max && !entry.getKey().contains("--")) {
                max = entry.getValue();
                catMasUsada = entry.getKey();
            }
        }

        vista.lbl_total.setText(String.valueOf(total));
        vista.lbl_favoritos.setText(String.valueOf(favs));
        vista.lbl_categoria.setText(catMasUsada);
    }

    private void limpiarCampos() {
        SwingUtilities.invokeLater(() -> {
            vista.txt_nombre.setText("");
            vista.txt_telefono.setText("");
            vista.txt_email.setText("");
            vista.cmb_categoria.setSelectedIndex(0);
            vista.chb_favorito.setSelected(false);
            vista.tbl_contactos.clearSelection();
        });
    }

    private void simularLatencia(int vueltas) {
        try {
            vista.progressBar.setValue(0);
            for (int i = 1; i <= vueltas; i++) {
                Thread.sleep(20);
                final int progreso = (i * 100) / vueltas;
                SwingUtilities.invokeLater(() -> vista.progressBar.setValue(progreso));
            }
            Thread.sleep(50);
            SwingUtilities.invokeLater(() -> vista.progressBar.setValue(0));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}