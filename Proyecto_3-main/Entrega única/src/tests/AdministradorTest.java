package tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import logica.usuario.Administrador;
import logica.evento.Venue;

public class AdministradorTest {

    private Administrador admin;

    @BeforeEach
    public void setUp() {
        admin = new Administrador("admin", "1234", "Admin Principal");
    }

    @Test
    public void testConstructor() {
        assertEquals("admin", admin.getNombreUsuario());
        assertEquals("1234", admin.getContrasena());
        assertEquals("Admin Principal", admin.getNombreCompleto());
    }

    @Test
    public void testSetPorcentajeGanancia() {
        admin.setPorcentajeGanancia(0.15);
        assertEquals(0.15, admin.getPorcentajeGanancia());
    }

    @Test
    public void testSetCuotaEmision() {
        admin.setCuotaEmision(2000);
        assertEquals(2000, admin.getCuotaEmision());
    }

    @Test
    public void testAprobarVenue() {
        Venue v = new Venue("Estadio", 50000, "Ninguna", null, false);
        assertFalse(v.isAprobado());
        admin.aprobarVenue(v);
        assertTrue(v.isAprobado());
    }

    @Test
    public void testRevocarVenue() {
        Venue v = new Venue("Teatro", 500, "Ninguna", null, false);
        admin.aprobarVenue(v);
        assertTrue(v.isAprobado());
        admin.revocarAprobacionVenue(v);
        assertFalse(v.isAprobado());
    }
}
