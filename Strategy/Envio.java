package Strategy;

import Dominio.Pedido;

/** Strategy: cada modalidad de envío es una implementación. */
public interface Envio {
    double costo(Pedido p);

    Envio ESTANDAR      = p -> 8_000 + 1_500 * p.peso();
    Envio EXPRESS       = p -> 8_000 * 1.8 + 6_000;
    Envio INTERNACIONAL = p -> p.direccion().tarifaZona() + p.subtotal() * 0.12;
}