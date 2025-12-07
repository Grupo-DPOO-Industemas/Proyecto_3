package tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import logica.reventa.Registro;
import logica.usuario.Cliente;
import logica.tiquete.Tiquete;
import logica.tiquete.TiqueteBasico;
import logica.evento.Evento;
import logica.evento.Localidad;

public class RegistroTest {

    private Registro registro; // Assuming Registro is the class name
    private Cliente cliente;
    private Tiquete tiquete;

    @BeforeEach
    public void setUp() {
        // Dummy data for testing
        cliente = new Cliente("user", "pass", "User Name", 100);
        // Minimal mock for tiquete if possible or null
        tiquete = null;

        registro = new Registro(1, 50.0, "Venta Tiquete", cliente, tiquete);
    }

    @Test
    public void testConstructor() {
        assertEquals(1, registro.getId());
        assertEquals(50.0, registro.getPrecio());
        assertEquals("Venta Tiquete", registro.getDetalle());
        assertEquals(cliente, registro.getUsuario());
    }

    @Test
    public void testSetPrecio() {
        registro.setPrecio(100.0);
        assertEquals(100.0, registro.getPrecio());
    }
}
