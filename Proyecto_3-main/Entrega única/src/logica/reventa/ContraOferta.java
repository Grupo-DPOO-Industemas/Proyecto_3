package logica.reventa;

import java.io.Serializable;
import logica.usuario.Cliente;
import logica.tiquete.Tiquete;

public class ContraOferta implements Serializable {
    private static final long serialVersionUID = 1L;

    private Cliente ofertante;
    private double valor;
    private Tiquete tiquete;

    public ContraOferta(Cliente ofertante, double valor, Tiquete tiquete) {
        this.ofertante = ofertante;
        this.valor = valor;
        this.tiquete = tiquete;
    }

    public Cliente getOfertante() {
        return ofertante;
    }

    public double getValor() {
        return valor;
    }

    public Tiquete getTiquete() {
        return tiquete;
    }

    @Override
    public String toString() {
        return "Oferta de " + valor + " por " + ofertante.getNombreUsuario();
    }
}
