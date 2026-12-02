package Observer;

import java.util.ArrayList;
import java.util.List;

public class Bodega implements Observador {
    public final List<String> log = new ArrayList<>();

    @Override public void on(String id, String antes, String ahora) {
        log.add("ALISTAR-" + id);
    }
}