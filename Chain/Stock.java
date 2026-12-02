package Chain;

import Dominio.Pedido;

import java.util.Map;
import java.util.Optional;

public class Stock extends Validador {
    private final Map<String, Integer> inventario;

    public Stock(Map<String, Integer> inventario) { this.inventario = inventario; }

    @Override Optional<String> motivo(Pedido p) {
        return p.items().stream()
                .filter(i -> inventario.getOrDefault(i.id(), 0) < i.cantidad())
                .findFirst()
                .map(i -> "stock insuficiente de " + i.nombre());
    }
}