package interfaz;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import logica.usuario.OrganizadorDeEventos;
import logica.usuario.Administrador;
import logica.evento.Evento;
import logica.evento.Venue;
import logica.evento.Localidad;
import logica.tiquete.*;
import logica.persistencia.PersistenciaBinaria;

public class VentanaPromotor extends JFrame {
    private OrganizadorDeEventos promotor;
    private List<Evento> eventos;
    private List<Venue> venues;
    private Administrador adminConfig;

    private static final String RUTA_EVENTOS = "data/eventos.dat";
    private static final String RUTA_VENUES = "data/venues.dat";
    private static final String RUTA_ADMIN = "data/admin.dat";

    public VentanaPromotor(OrganizadorDeEventos promotor) {
        this.promotor = promotor;
        cargarDatos();

        setTitle("Panel Promotor - " + promotor.getNombreUsuario());
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        JPanel createPanel = new JPanel(new GridLayout(6, 2));
        createPanel.add(new JLabel("Nombre Evento:"));
        JTextField txtNombre = new JTextField();
        createPanel.add(txtNombre);

        createPanel.add(new JLabel("Tipo (MUSICAL/DEPORTIVO/etc):"));
        JTextField txtTipo = new JTextField();
        createPanel.add(txtTipo);

        createPanel.add(new JLabel("Fecha (yyyy-MM-dd HH:mm):"));
        JTextField txtFecha = new JTextField();
        createPanel.add(txtFecha);

        createPanel.add(new JLabel("Venue:"));
        JComboBox<Venue> comboVenues = new JComboBox<>();
        venues.stream().filter(Venue::isAprobado).forEach(comboVenues::addItem);
        createPanel.add(comboVenues);

        JButton btnCrear = new JButton("Crear y Configurar Localidades");

        btnCrear.addActionListener(e -> {
            try {
                String nombre = txtNombre.getText().trim();
                String tipo = txtTipo.getText().trim();
                String fechaStr = txtFecha.getText().trim();

                if (nombre.isEmpty() || tipo.isEmpty() || fechaStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Por favor complete todos los campos (Nombre, Tipo, Fecha).");
                    return;
                }

                LocalDateTime fecha;
                try {
                    fecha = LocalDateTime.parse(fechaStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                } catch (Exception parseEx) {
                    JOptionPane.showMessageDialog(this,
                            "Formato de fecha inválido. Use: yyyy-MM-dd HH:mm (Ej: 2023-12-31 20:00)");
                    return;
                }

                Venue v = (Venue) comboVenues.getSelectedItem();
                if (v == null) {
                    JOptionPane.showMessageDialog(this, "Debe seleccionar un venue. Si no hay, sugiera uno primero.");
                    return;
                }

                Evento nuevo = promotor.crearEvento(nombre, fecha, tipo, v);
                configurarLocalidades(nuevo);

                eventos.add(nuevo);
                guardarDatos();
                JOptionPane.showMessageDialog(this, "Evento Creado Exitosamente");

                txtNombre.setText("");
                txtTipo.setText("");
                txtFecha.setText("");

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        createPanel.add(new JLabel(""));
        createPanel.add(btnCrear);

        tabs.addTab("Crear Evento", createPanel);

        JPanel listPanel = new JPanel(new BorderLayout());
        DefaultListModel<Evento> listModel = new DefaultListModel<>();
        eventos.stream().filter(ev -> ev.getOrganizador().getNombreUsuario().equals(promotor.getNombreUsuario()))
                .forEach(listModel::addElement);
        JList<Evento> listEventos = new JList<>(listModel);
        listPanel.add(new JScrollPane(listEventos), BorderLayout.CENTER);
        tabs.addTab("Mis Eventos", listPanel);

        initSugerirVenueTab(tabs);

        add(tabs);
    }

    private void configurarLocalidades(Evento evento) {
        JDialog dialog = new JDialog(this, "Agregar Localidad", true);
        dialog.setLayout(new GridLayout(6, 2));
        dialog.setSize(400, 300);

        JTextField txtLocName = new JTextField();
        JTextField txtPrecio = new JTextField();
        JTextField txtCapacidad = new JTextField();
        JCheckBox chkNumerada = new JCheckBox("Numerada");

        dialog.add(new JLabel("Nombre Localidad:"));
        dialog.add(txtLocName);
        dialog.add(new JLabel("Precio Base:"));
        dialog.add(txtPrecio);
        dialog.add(new JLabel("Capacidad:"));
        dialog.add(txtCapacidad);
        dialog.add(new JLabel("Tipo:"));
        dialog.add(chkNumerada);

        JButton btnAdd = new JButton("Agregar y Salir");
        btnAdd.addActionListener(e -> {
            try {
                String nom = txtLocName.getText();
                double precio = Double.parseDouble(txtPrecio.getText());
                int cap = Integer.parseInt(txtCapacidad.getText());
                boolean num = chkNumerada.isSelected();

                Localidad loc = new Localidad(nom, precio, cap, num);
                evento.agregarLocalidad(loc);

                int idStart = (int) (System.currentTimeMillis() % 100000);
                double fee = adminConfig.getPorcentajePorTipo(evento.getTipo());
                double emission = adminConfig.getCuotaEmision();

                for (int i = 0; i < cap; i++) {
                    Tiquete t;
                    String f = evento.getFechaHora().toLocalDate().toString();
                    String h = evento.getFechaHora().toLocalTime().toString();
                    if (num) {
                        t = new TiqueteNumerado(idStart + i, precio, fee, emission, loc, evento, f, h, "disponible",
                                i + 1);
                    } else {
                        t = new TiqueteBasico(idStart + i, precio, fee, emission, loc, evento, f, h, "disponible");
                    }
                    evento.agregarTiquete(t);
                }

                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });

        dialog.add(new JLabel(""));
        dialog.add(btnAdd);

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void initSugerirVenueTab(JTabbedPane tabs) {
        JPanel suggestPanel = new JPanel(new GridLayout(5, 2));

        suggestPanel.add(new JLabel("Ubicación:"));
        JTextField txtUbicacion = new JTextField();
        suggestPanel.add(txtUbicacion);

        suggestPanel.add(new JLabel("Capacidad Máxima:"));
        JTextField txtCapacidad = new JTextField();
        suggestPanel.add(txtCapacidad);

        suggestPanel.add(new JLabel("Restricciones:"));
        JTextField txtRestricciones = new JTextField();
        suggestPanel.add(txtRestricciones);

        JButton btnSugerir = new JButton("Sugerir Venue");
        btnSugerir.addActionListener(e -> {
            try {
                String ubi = txtUbicacion.getText();
                int cap = Integer.parseInt(txtCapacidad.getText());
                String res = txtRestricciones.getText();

                if (ubi.isEmpty())
                    throw new IllegalArgumentException("Ubicación requerida");

                Venue v = promotor.sugerirVenue(ubi, cap, res);
                venues.add(v);
                guardarDatos();
                JOptionPane.showMessageDialog(this, "Venue sugerido. Espere aprobación del Administrador.");

                txtUbicacion.setText("");
                txtCapacidad.setText("");
                txtRestricciones.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        suggestPanel.add(new JLabel(""));
        suggestPanel.add(btnSugerir);

        tabs.addTab("Sugerir Venue", suggestPanel);
    }

    private void cargarDatos() {
        try {
            List<Administrador> ad = PersistenciaBinaria.cargarDatos(RUTA_ADMIN);
            if (!ad.isEmpty())
                adminConfig = ad.get(0);
            else
                adminConfig = new Administrador("def", "def", "Default");

            eventos = PersistenciaBinaria.cargarDatos(RUTA_EVENTOS);
            venues = PersistenciaBinaria.cargarDatos(RUTA_VENUES);
        } catch (Exception e) {
            eventos = new java.util.ArrayList<>();
            venues = new java.util.ArrayList<>();
            if (adminConfig == null)
                adminConfig = new Administrador("def", "def", "Default");
        }
    }

    private void guardarDatos() {
        try {
            PersistenciaBinaria.guardarDatos(eventos, RUTA_EVENTOS);
            PersistenciaBinaria.guardarDatos(venues, RUTA_VENUES);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
