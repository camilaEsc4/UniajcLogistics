package Observer;

public interface Observador {
    void on(String pedidoId, String antes, String ahora);
}