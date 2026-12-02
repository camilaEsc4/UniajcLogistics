package Chain;

import Dominio.Pedido;

import java.util.Optional;

public class Fraude extends Validador {
    private final double umbral;

    public Fraude(double umbral) { this.umbral = umbral; }

    @Override Optional<String> motivo(Pedido p) {
        return Optional.of(p)
                .filter(x -> x.subtotal() > umbral && !x.cliente().historial())
                .map(x -> "monto sospechoso sin historial del cliente");
    }
}