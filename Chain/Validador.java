package Chain;

import Dominio.Pedido;

import java.util.Optional;

/** Chain of Responsibility: Optional vacío = aprobado; con valor = motivo del primer rechazo. */
public abstract class Validador {
    private Validador sig;

    public <T extends Validador> T luego(T siguiente) {
        this.sig = siguiente;
        return siguiente;
    }

    abstract Optional<String> motivo(Pedido p);

    public final Optional<String> validar(Pedido p) {
        return motivo(p).map(m -> getClass().getSimpleName() + ": " + m)
                .or(() -> Optional.ofNullable(sig).flatMap(s -> s.validar(p)));
    }
}