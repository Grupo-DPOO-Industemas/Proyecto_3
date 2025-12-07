package interfaz;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.net.URL;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import logica.usuario.Cliente;
import logica.usuario.Administrador;
import logica.reventa.Marketplace;
import logica.tiquete.Tiquete;
import logica.evento.Evento;
import logica.persistencia.PersistenciaBinaria;

public class VentanaCliente extends JFrame {
    private Cliente cliente;
    private Administrador admin;
    private Marketplace marketplace;
    private List<Tiquete> tiquetesDisponibles;
    private List<Cliente> todosLosClientes;
    private List<Evento> eventos;

    private static final String RUTA_EVENTOS = "data/eventos.dat";
    private static final String RUTA_CLIENTES = "data/clientes.dat";
    private static final String RUTA_MARKET = "data/marketplace.dat";

    public VentanaCliente(Cliente cliente, Administrador admin, Marketplace marketplace) {
        this.cliente = cliente;
        this.admin = admin;
        this.marketplace = marketplace;
        this.eventos = new java.util.ArrayList<>();
        cargarDatosAdicionales();

        setTitle("Panel Cliente - " + cliente.getNombreUsuario() + " | Saldo: $" + cliente.getSaldo());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        JPanel buyPanel = new JPanel(new BorderLayout());
        DefaultListModel<Tiquete> modelTiq = new DefaultListModel<>();
        for (Tiquete t : tiquetesDisponibles) {
            if (!t.isVendido())
                modelTiq.addElement(t);
        }
        JList<Tiquete> listBuy = new JList<>(modelTiq);
        JButton btnBuy = new JButton("Comprar Seleccionado");

        btnBuy.addActionListener(e -> {
            Tiquete sel = listBuy.getSelectedValue();
            if (sel != null) {
                if (cliente.comprarTiquete(sel)) {
                    JOptionPane.showMessageDialog(this, "Compra exitosa!");
                    guardarDatos();
                    setTitle("Panel Cliente - " + cliente.getNombreUsuario() + " | Saldo: $" + cliente.getSaldo());
                    modelTiq.removeElement(sel);
                } else {
                    JOptionPane.showMessageDialog(this, "Saldo insuficiente o error.");
                }
            }
        });

        buyPanel.add(new JScrollPane(listBuy), BorderLayout.CENTER);
        buyPanel.add(btnBuy, BorderLayout.SOUTH);
        tabs.addTab("Comprar Entradas", buyPanel);

        JPanel myTiqPanel = new JPanel(new BorderLayout());
        DefaultListModel<Tiquete> modelMyTiq = new DefaultListModel<>();
        cliente.getTiquetesComprados().forEach(modelMyTiq::addElement);
        JList<Tiquete> listMyTiq = new JList<>(modelMyTiq);

        JPanel btnPanelMy = new JPanel();
        JButton btnPrint = new JButton("Imprimir Tiquete");
        JButton btnSell = new JButton("Vender en Marketplace");

        btnPrint.addActionListener(e -> {
            Tiquete sel = listMyTiq.getSelectedValue();
            if (sel != null) {
                if (sel.isImpreso()) {
                    JOptionPane.showMessageDialog(this, "Este tiquete YA fue impreso.");
                } else {
                    sel.imprimirTiquete();
                    guardarDatos();
                    mostrarVentanaImpresion(sel);
                }
            }
        });

        btnSell.addActionListener(e -> {
            Tiquete sel = listMyTiq.getSelectedValue();
            if (sel != null) {
                if (sel.isImpreso()) {
                    JOptionPane.showMessageDialog(this, "No puede vender un tiquete impreso.");
                    return;
                }
                String priceStr = JOptionPane.showInputDialog("Precio de venta:");
                if (priceStr != null) {
                    try {
                        double price = Double.parseDouble(priceStr);
                        marketplace.agregarTiqueteEnVenta(sel, price);
                        guardarDatos();
                        JOptionPane.showMessageDialog(this, "Publicado en Marketplace");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Precio inválido");
                    }
                }
            }
        });

        btnPanelMy.add(btnPrint);
        btnPanelMy.add(btnSell);

        myTiqPanel.add(new JScrollPane(listMyTiq), BorderLayout.CENTER);
        myTiqPanel.add(btnPanelMy, BorderLayout.SOUTH);
        tabs.addTab("Mis Tiquetes", myTiqPanel);

        JPanel marketPanel = new JPanel(new BorderLayout());
        DefaultListModel<Tiquete> modelMarket = new DefaultListModel<>();
        marketplace.getTiquetesEnVenta().values().forEach(modelMarket::addElement);
        JList<Tiquete> listMarket = new JList<>(modelMarket);

        JButton btnOffer = new JButton("Hacer Oferta");
        btnOffer.addActionListener(e -> {
            Tiquete sel = listMarket.getSelectedValue();
            if (sel != null) {
                String offerStr = JOptionPane.showInputDialog("Monto de oferta:");
                try {
                    double off = Double.parseDouble(offerStr);
                    marketplace.contraOfertaTiquete(sel, off, cliente);
                    guardarDatos();
                    JOptionPane.showMessageDialog(this, "Oferta enviada");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Debe seleccionar un tiquete de la lista.");
            }
        });

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 2) {
                modelMarket.clear();
                marketplace.getTiquetesEnVenta().values().forEach(modelMarket::addElement);
            }
        });

        marketPanel.add(new JScrollPane(listMarket), BorderLayout.CENTER);
        marketPanel.add(btnOffer, BorderLayout.SOUTH);
        tabs.addTab("Marketplace", marketPanel);

        add(tabs, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        JButton btnRecargar = new JButton("Recargar Saldo");
        btnRecargar.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(this, "Ingrese monto a recargar:");
            if (input != null && !input.isEmpty()) {
                try {
                    double monto = Double.parseDouble(input);
                    if (monto > 0) {
                        cliente.recargarSaldo(monto);
                        guardarDatos();
                        setTitle("Panel Cliente - " + cliente.getNombreUsuario() + " | Saldo: $" + cliente.getSaldo());
                        JOptionPane.showMessageDialog(this, "Saldo recargado exitosamente.");
                    } else {
                        JOptionPane.showMessageDialog(this, "El monto debe ser positivo.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Monto inválido.");
                }
            }
        });
        bottomPanel.add(btnRecargar);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void mostrarVentanaImpresion(Tiquete t) {
        JDialog printDialog = new JDialog(this, "Tiquete Impreso", true);
        printDialog.setSize(450, 550);
        printDialog.setLayout(new BorderLayout());

        JPanel infoPanel = new JPanel(new GridLayout(5, 1));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        infoPanel.add(new JLabel("Evento: " + t.getEvento().getNombre(), SwingConstants.CENTER));
        infoPanel.add(new JLabel("ID Tiquete: " + t.getIdentificador(), SwingConstants.CENTER));
        infoPanel.add(new JLabel("Fecha Evento: " + t.getFecha(), SwingConstants.CENTER));
        infoPanel.add(new JLabel("Impreso el: " + t.getFechaImpresion(), SwingConstants.CENTER));
        infoPanel.add(new JLabel("Propietario: " + t.getDueno().getNombreCompleto(), SwingConstants.CENTER));

        String qrData = String.format("BOLETA_MASTER_TICKET\nID: %d\nEvento: %s\nFecha: %s\nImpreso: %s\nValido: SI",
                t.getIdentificador(), t.getEvento().getNombre(), t.getFecha(), t.getFechaImpresion());

        try {
            String encoded = java.net.URLEncoder.encode(qrData, java.nio.charset.StandardCharsets.UTF_8);
            String urlStr = "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=" + encoded;

            URL url = new java.net.URI(urlStr).toURL();
            Image image = ImageIO.read(url);
            if (image != null) {
                JLabel lblQr = new JLabel(new ImageIcon(image));
                lblQr.setBorder(BorderFactory.createLineBorder(Color.BLACK));
                printDialog.add(lblQr, BorderLayout.CENTER);
            } else {
                printDialog.add(new JLabel("No se pudo cargar la imagen del QR"), BorderLayout.CENTER);
            }
        } catch (Exception e) {
            JTextArea errArea = new JTextArea(
                    "Error QR: " + e.getMessage() + "\nRevise su conexión a internet.\nData: " + qrData);
            errArea.setLineWrap(true);
            printDialog.add(new JScrollPane(errArea), BorderLayout.CENTER);
        }

        printDialog.add(infoPanel, BorderLayout.NORTH);

        JButton close = new JButton("Cerrar");
        close.addActionListener(e -> printDialog.dispose());

        JPanel btnPanel = new JPanel();
        btnPanel.add(close);
        printDialog.add(btnPanel, BorderLayout.SOUTH);

        printDialog.setLocationRelativeTo(this);
        printDialog.setVisible(true);
    }

    private void cargarDatosAdicionales() {
        try {
            eventos = PersistenciaBinaria.cargarDatos(RUTA_EVENTOS);
            tiquetesDisponibles = new java.util.ArrayList<>();
            for (Evento e : eventos) {
                tiquetesDisponibles.addAll(e.getTiquetes());
            }

            todosLosClientes = PersistenciaBinaria.cargarDatos(RUTA_CLIENTES);
            todosLosClientes.removeIf(c -> c.getNombreUsuario().equals(cliente.getNombreUsuario()));
            todosLosClientes.add(cliente);
        } catch (Exception e) {
            eventos = new java.util.ArrayList<>();
            tiquetesDisponibles = new java.util.ArrayList<>();
            todosLosClientes = new java.util.ArrayList<>();
            todosLosClientes.add(cliente);
        }
    }

    private void guardarDatos() {
        try {
            PersistenciaBinaria.guardarDatos(eventos, RUTA_EVENTOS);
            todosLosClientes.removeIf(c -> c.getNombreUsuario().equals(cliente.getNombreUsuario()));
            todosLosClientes.add(cliente);
            PersistenciaBinaria.guardarDatos(todosLosClientes, RUTA_CLIENTES);
            PersistenciaBinaria.guardarDatos(List.of(marketplace), RUTA_MARKET);
        } catch (Exception e) {
        }
    }
}
