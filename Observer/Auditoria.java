package Observer;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Auditoria implements Observador {
    public final List<String> log = new ArrayList<>();

    @Override public void on(String id, String antes, String ahora) {
        log.add(Instant.now() + " | " + antes + " -> " + ahora);
    }
}