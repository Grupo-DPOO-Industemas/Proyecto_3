package interfaz;
import javax.swing.*;
import java.awt.*;
import java.util.List;

import logica.usuario.Administrador;
import logica.usuario.Cliente;
import logica.usuario.OrganizadorDeEventos;
import logica.persistencia.PersistenciaBinaria;
import logica.reventa.Marketplace;

public class VentanaPrincipal extends JFrame {

    private static final String RUTA_ADMIN = "data/admin.dat";
    private static final String RUTA_CLIENTES = "data/clientes.dat";
    private static final String RUTA_EVENTOS = "data/eventos.dat";

    private JComboBox<String> roleSelector;
    private LoginPanel loginPanel;

    public VentanaPrincipal() {
        setTitle("BoletaMaster - Bienvenido");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel rolePanel = new JPanel();
        rolePanel.add(new JLabel("Seleccione su rol:"));
        roleSelector = new JComboBox<>(new String[] { "Administrador", "Cliente", "Promotor" });
        rolePanel.add(roleSelector);

        mainPanel.add(rolePanel, BorderLayout.NORTH);

        loginPanel = new LoginPanel(e -> autenticar());
        mainPanel.add(loginPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void autenticar() {
        String rol = (String) roleSelector.getSelectedItem();
        String user = loginPanel.getUsuario();
        String pass = loginPanel.getContrasena();

        if ("Administrador".equals(rol)) {
            try {
                List<Administrador> admins = PersistenciaBinaria.cargarDatos(RUTA_ADMIN);
                Administrador admin = null;
                if (!admins.isEmpty())
                    admin = admins.get(0);

                if (admin == null && user.equals("admin") && pass.equals("1234")) {
                    admin = new Administrador("admin", "1234", "Admin General");
                } else if (admin != null && admin.getNombreUsuario().equals(user)
                        && admin.getContrasena().equals(pass)) {
                } else if (admin != null) {
                    JOptionPane.showMessageDialog(this, "Credenciales incorrectas");
                    return;
                } else {
                    JOptionPane.showMessageDialog(this, "Credenciales incorrectas");
                    return;
                }

                new VentanaAdministrador(admin, cargarMarketplace(admin)).setVisible(true);
                this.dispose();

            } catch (Exception e) {
                e.printStackTrace();
            }

        } else if ("Cliente".equals(rol)) {
            try {
                List<Cliente> clientes = PersistenciaBinaria.cargarDatos(RUTA_CLIENTES);
                Cliente encontrado = null;
                for (Cliente c : clientes) {
                    if (c.getNombreUsuario().equals(user) && c.getContrasena().equals(pass)) {
                        encontrado = c;
                        break;
                    }
                }

                if (encontrado == null && user.equals("juan") && pass.equals("1234")) {
                    encontrado = new Cliente("juan", "1234", "Juan Perez", 1000);
                    clientes.add(encontrado);
                }

                if (encontrado != null) {
                    new VentanaCliente(encontrado, cargarAdmin(), cargarMarketplace(cargarAdmin())).setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Cliente no encontrado o credenciales inválidas");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        } else if ("Promotor".equals(rol)) {
            if (user.equals("promotor") && pass.equals("1234")) {
                OrganizadorDeEventos org = new OrganizadorDeEventos("promotor", "1234", "Promotor Principal", 1000);
                org.setAprobado(true);
                new VentanaPromotor(org).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Promotor no encontrado (Use promotor/1234)");
            }
        }
    }

    private Administrador cargarAdmin() {
        try {
            List<Administrador> admins = PersistenciaBinaria.cargarDatos(RUTA_ADMIN);
            if (!admins.isEmpty())
                return admins.get(0);
        } catch (Exception e) {
        }
        return new Administrador("admin", "1234", "Admin Default");
    }

    private Marketplace cargarMarketplace(Administrador admin) {
        try {
            java.util.List<Marketplace> markets = PersistenciaBinaria.cargarDatos("data/marketplace.dat");
            if (!markets.isEmpty()) {
                Marketplace m = markets.get(0);
                m.setAdministrador(admin);
                return m;
            }
        } catch (Exception e) {
        }
        return new Marketplace(new java.util.ArrayList<>(), admin);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
