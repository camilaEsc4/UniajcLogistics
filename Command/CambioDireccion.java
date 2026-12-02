package Command;

import Dominio.Direccion;
import Dominio.Pedido;

public class CambioDireccion implements Comando {
    private final Pedido p;
    private final Direccion nueva;
    private Direccion antes;

    public CambioDireccion(Pedido p, Direccion nueva) { this.p = p; this.nueva = nueva; }

    @Override public void ejecutar() { antes = p.direccion(); p.direccion(nueva); }
    @Override public void deshacer() { p.direccion(antes); }
}