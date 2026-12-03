package Chain;

import Dominio.Pedido;
import java.util.Optional;
import java.util.Set;

public class Cobertura extends Validador {

    private final Set<String> ciudades;

    public Cobertura(Set<String> ciudades) {
        this.ciudades = ciudades;
    }

    @Override
    Optional<String> motivo(Pedido p) {
        return Optional.of(p.direccion().ciudad())
                .filter(c -> !ciudades.contains(c))
                .map(c -> "sin ruta logística hacia " + c);
    }
}
