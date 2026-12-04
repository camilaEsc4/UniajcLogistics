import static org.junit.jupiter.api.Assertions.*;

import Chain.*;
import Dominio.*;
import Observer.*;
import State.Estado;
import Strategy.Envio;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LogisticsTest {

    // 2 laptops de 2 kg a 100.000 => subtotal 200.000, peso 4 kg
    private Pedido pedido(boolean historial, String ciudad) {
        return new Pedido("P-1", new Cliente(historial),
                List.of(new Item("P1", "Laptop", 2, 100_000, 2)),
                new Direccion(ciudad, 0), Envio.ESTANDAR);
    }

    private Pedido pedido() { return pedido(true, "Cali"); }

    private Stock cadena(int stock, double umbral) {
        Stock s = new Stock(Map.of("P1", stock));
        s.luego(new Fraude(umbral)).luego(new Cobertura(Set.of("Cali")));
        return s;
    }

    // 1. State: transición inválida
    @Test void noSePuedePrepararUnPedidoSinPago() {
        assertThrows(DominioException.class, () -> pedido().iniciarPreparacion());
    }

    // 2. State: cancelar un pedido enviado lanza excepción de dominio
    @Test void cancelarUnPedidoEnviadoLanzaExcepcion() {
        Pedido p = pedido();
        p.pagar(); p.iniciarPreparacion(); p.enviar();
        assertThrows(DominioException.class, p::cancelar);
        assertSame(Estado.ENVIADO, p.estado());
    }

    // 3. Chain: rechazo por stock (motivo exacto y pedido cancelado)
    @Test void rechazoPorStock() {
        Pedido p = pedido();
        String motivo = p.validar(cadena(1, 5_000_000)).orElseThrow();
        assertEquals("Stock: stock insuficiente de Laptop", motivo);
        assertSame(Estado.CANCELADO, p.estado());
    }

    // 4. Chain: rechazo por fraude (monto alto y cliente sin historial)
    @Test void rechazoPorFraude() {
        String motivo = pedido(false, "Cali").validar(cadena(10, 100_000)).orElseThrow();
        assertTrue(motivo.startsWith("Fraude"));
    }

    // 5. Chain: rechazo por cobertura (sin ruta hacia el destino)
    @Test void rechazoPorCobertura() {
        String motivo = pedido(true, "Leticia").validar(cadena(10, 5_000_000)).orElseThrow();
        assertTrue(motivo.startsWith("Cobertura"));
    }

    // 6. Strategy: cambiar la estrategia en runtime recalcula el total
    @Test void cambiarLaEstrategiaRecalculaElTotal() {
        Pedido p = pedido();
        assertEquals(214_000, p.total(), 0.001);   // estándar: 200.000 + 8.000 + 1.500 x 4
        p.cambiarEnvio(Envio.EXPRESS);
        assertEquals(220_400, p.total(), 0.001);   // express: 200.000 + 8.000 x 1,8 + 6.000
    }

    // 7. Strategy + OCP: una estrategia nueva se agrega sin modificar clases existentes
    @Test void ocpUnaNuevaEstrategiaNoRequiereModificarCodigoExistente() {
        Envio dron = p -> 25_000 + 500 * p.peso();
        Pedido p = pedido();
        p.cambiarEnvio(dron);
        assertEquals(227_000, p.total(), 0.001);
    }

    // 8. Observer: la bodega solo reacciona cuando el pedido pasa a PAGADO
    @Test void laBodegaSoloReaccionaAlPasarAPagado() {
        Pedido p = pedido();
        Bodega bodega = new Bodega();
        Notificador notificador = new Notificador();
        p.suscribir(notificador);
        p.suscribir("PAGADO", bodega);

        p.pagar();
        p.iniciarPreparacion();

        assertEquals(List.of("ALISTAR-P-1"), bodega.log);   // una sola orden
        assertEquals(2, notificador.log.size());            // el cliente sí recibe ambas
    }
}