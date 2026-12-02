package Command;

import Dominio.Pedido;

public class Descuento implements Comando {
    private final Pedido p;
    private final double pct;
    private double antes;

    public Descuento(Pedido p, double pct) { this.p = p; this.pct = pct; }

    @Override public void ejecutar() { antes = p.descuentoActual(); p.descuento(pct); }
    @Override public void deshacer() { p.descuento(antes); }
}