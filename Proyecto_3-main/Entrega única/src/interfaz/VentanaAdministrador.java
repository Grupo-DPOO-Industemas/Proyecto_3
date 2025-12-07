package interfaz;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import logica.usuario.Administrador;
import logica.evento.Venue;
import logica.reventa.Marketplace;
import logica.reventa.Registro;
import logica.persistencia.PersistenciaBinaria;

public class VentanaAdministrador extends JFrame {
    private Administrador admin;
    private Marketplace marketplace;
    private List<Venue> venues;

    private static final String RUTA_VENUES = "data/venues.dat";
    private static final String RUTA_MARKET = "data/marketplace.dat";
    private static final String RUTA_REGISTROS = "data/registros.dat";
    private static final String RUTA_ADMIN = "data/admin.dat";

    public VentanaAdministrador(Administrador admin, Marketplace marketplace) {
        this.admin = admin;
        this.marketplace = marketplace;
        cargarDatos();

        setTitle("Panel Administrador - " + admin.getNombreUsuario());
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        JPanel venuesPanel = new JPanel(new BorderLayout());
        DefaultListModel<Venue> venueListModel = new DefaultListModel<>();
        venues.forEach(venueListModel::addElement);
        JList<Venue> listVenues = new JList<>(venueListModel);

        JPanel btnPanelVenue = new JPanel();
        JButton aprobarBtn = new JButton("Aprobar Venue");
        JButton revocarBtn = new JButton("Revocar Venue");

        aprobarBtn.addActionListener(e -> {
            Venue v = listVenues.getSelectedValue();
            if (v != null) {
                try {
                    admin.aprobarVenue(v);
                    listVenues.repaint();
                    guardarDatos();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        });

        revocarBtn.addActionListener(e -> {
            Venue v = listVenues.getSelectedValue();
            if (v != null) {
                try {
                    admin.revocarAprobacionVenue(v);
                    listVenues.repaint();
                    guardarDatos();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        });

        btnPanelVenue.add(aprobarBtn);
        btnPanelVenue.add(revocarBtn);

        venuesPanel.add(new JScrollPane(listVenues), BorderLayout.CENTER);
        venuesPanel.add(btnPanelVenue, BorderLayout.SOUTH);
        tabs.addTab("Venues", venuesPanel);

        JPanel feesPanel = new JPanel(new GridLayout(5, 2));
        feesPanel.add(new JLabel("Porcentaje General:"));
        JTextField txtGeneral = new JTextField(String.valueOf(admin.getPorcentajeGanancia()));
        feesPanel.add(txtGeneral);

        feesPanel.add(new JLabel("Cuota Emisión:"));
        JTextField txtEmision = new JTextField(String.valueOf(admin.getCuotaEmision()));
        feesPanel.add(txtEmision);

        JButton updateFeesBtn = new JButton("Actualizar Tarifas Globales");
        updateFeesBtn.addActionListener(e -> {
            try {
                admin.setPorcentajeGanancia(Double.parseDouble(txtGeneral.getText()));
                admin.setCuotaEmision(Double.parseDouble(txtEmision.getText()));
                guardarDatos();
                JOptionPane.showMessageDialog(this, "Tarifas actualizadas");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });
        feesPanel.add(updateFeesBtn);

        tabs.addTab("Tarifas", feesPanel);

        JPanel logsPanel = new JPanel(new BorderLayout());
        DefaultListModel<String> logListModel = new DefaultListModel<>();
        if (marketplace.getLogRegistros() != null) {
            marketplace.getLogRegistros().forEach(r -> logListModel.addElement(r.toString()));
        }
        JList<String> logsList = new JList<>(logListModel);
        logsPanel.add(new JScrollPane(logsList), BorderLayout.CENTER);
        tabs.addTab("Logs Marketplace", logsPanel);

        add(tabs);
    }

    private void cargarDatos() {
        try {
            venues = PersistenciaBinaria.cargarDatos(RUTA_VENUES);
        } catch (Exception e) {
            venues = new java.util.ArrayList<>();
        }
    }

    private void guardarDatos() {
        try {
            PersistenciaBinaria.guardarDatos(venues, RUTA_VENUES);
            PersistenciaBinaria.guardarDatos(java.util.List.of(admin), RUTA_ADMIN);
        } catch (Exception e) {
        }
    }
}
