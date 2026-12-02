package Command;

import Dominio.DominioException;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/** Invoker del Command: ejecuta, audita y deshace en orden inverso. */
public class Historial {
    private final Deque<Comando> pila = new ArrayDeque<>();
    public final List<String> auditoria = new ArrayList<>();

    public void ejecutar(Comando c) {
        c.ejecutar();
        pila.push(c);
        auditoria.add("EJECUTADO " + c.getClass().getSimpleName());
    }

    public void deshacer() {
        Comando c = Optional.ofNullable(pila.peek())
                .orElseThrow(() -> new DominioException("Nada que deshacer"));
        c.deshacer();
        pila.pop();
        auditoria.add("DESHECHO " + c.getClass().getSimpleName());
    }
}