import static org.junit.jupiter.api.Assertions.*;

import Chain.*;
import Command.*;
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
    private Pedido pedido(boolean historial, String ciudad, Envio envio) {
        return new Pedido("P-1", new Cliente(historial),
                List.of(new Item("P1", "Laptop", 2, 100_000, 2)),
                new Direccion(ciudad, 0), envio);
    }

    private Pedido pedido() { return pedido(true, "Cali", Envio.ESTANDAR); }

    private Stock cadena(int stock, double umbral) {
        Stock s = new Stock(Map.of("P1", stock));
        s.luego(new Fraude(umbral)).luego(new Cobertura(Set.of("Cali")));
        return s;
    }

    // ================= STATE =================
    @Test void cicloDeVidaCompleto() {
        Pedido p = pedido();
        p.pagar(); p.iniciarPreparacion(); p.enviar(); p.entregar();
        assertSame(Estado.ENTREGADO, p.estado());
    }

    @Test void noSePuedePrepararSinPago() {
        assertThrows(DominioException.class, () -> pedido().iniciarPreparacion());
    }

    @Test void cancelarUnPedidoEnviadoLanzaExcepcion() {
        Pedido p = pedido();
        p.pagar(); p.iniciarPreparacion(); p.enviar();
        assertThrows(DominioException.class, p::cancelar);
        assertSame(Estado.ENVIADO, p.estado());
    }

    @Test void cancelarEsValidoAntesDelEnvio() {
        Pedido p = pedido();
        p.pagar(); p.iniciarPreparacion(); p.cancelar();
        assertSame(Estado.CANCELADO, p.estado());
    }

    @Test void entregadoEsTerminal() {
        Pedido p = pedido();
        p.pagar(); p.iniciarPreparacion(); p.enviar(); p.entregar();
        assertThrows(DominioException.class, p::pagar);
        assertThrows(DominioException.class, p::cancelar);
        assertThrows(DominioException.class, p::entregar);
    }

    // ================= CHAIN OF RESPONSIBILITY =================
    @Test void pedidoValidoPasaTodaLaCadena() {
        assertTrue(pedido().validar(cadena(10, 5_000_000)).isEmpty());
    }

    @Test void rechazoPorStockCancelaElPedidoYDaElMotivo() {
        Pedido p = pedido();
        String motivo = p.validar(cadena(1, 5_000_000)).orElseThrow();
        assertEquals("Stock: stock insuficiente de Laptop", motivo);
        assertSame(Estado.CANCELADO, p.estado());
    }

    @Test void rechazoPorFraude() {
        String motivo = pedido(false, "Cali", Envio.ESTANDAR)
                .validar(cadena(10, 100_000)).orElseThrow();
        assertTrue(motivo.startsWith("Fraude"));
    }

    @Test void rechazoPorCobertura() {
        String motivo = pedido(true, "Leticia", Envio.ESTANDAR)
                .validar(cadena(10, 5_000_000)).orElseThrow();
        assertTrue(motivo.startsWith("Cobertura"));
    }

    @Test void laCadenaSeDetieneEnElPrimerRechazo() {
        // Falla stock Y fraude a la vez: solo se reporta el primero.
        String motivo = pedido(false, "Cali", Envio.ESTANDAR)
                .validar(cadena(0, 100_000)).orElseThrow();
        assertTrue(motivo.startsWith("Stock"));
    }

    // ================= STRATEGY =================
    @Test void cambiarLaEstrategiaRecalculaElTotal() {
        Pedido p = pedido();
        assertEquals(214_000, p.total(), 0.001);
        p.cambiarEnvio(Envio.EXPRESS);
        assertEquals(220_400, p.total(), 0.001);
    }

    @Test void noSePuedeCambiarElEnvioDespuesDePagar() {
        Pedido p = pedido();
        p.pagar();
        assertThrows(DominioException.class, () -> p.cambiarEnvio(Envio.EXPRESS));
    }

    @Test void ocpUnaNuevaEstrategiaSeAgregaSinModificarCodigoExistente() {
        Envio dron = p -> 25_000 + 500 * p.peso();   // estrategia nueva, nada existente cambia
        Pedido p = pedido();
        p.cambiarEnvio(dron);
        assertEquals(227_000, p.total(), 0.001);
    }

    // ================= OBSERVER =================
    @Test void losObservadoresReaccionSegunSuSuscripcion() {
        Pedido p = pedido();
        Notificador n = new Notificador();
        Bodega b = new Bodega();
        Auditoria a = new Auditoria();
        p.suscribir(n);
        p.suscribir(a);
        p.suscribir("PAGADO", b);

        p.pagar();
        p.iniciarPreparacion();

        assertEquals(2, n.log.size());
        assertEquals(2, a.log.size());
        assertEquals(List.of("ALISTAR-P-1"), b.log);   // bodega: solo al pasar a PAGADO
    }

    @Test void unaTransicionInvalidaNoEmiteEventos() {
        Pedido p = pedido();
        Notificador n = new Notificador();
        p.suscribir(n);
        assertThrows(DominioException.class, p::enviar);
        assertTrue(n.log.isEmpty());
    }

    // ================= COMMAND =================
    @Test void elDescuentoSeAplicaYSeDeshace() {
        Pedido p = pedido();
        Historial h = new Historial();
        h.ejecutar(new Descuento(p, 10));
        assertEquals(194_000, p.total(), 0.001);
        h.deshacer();
        assertEquals(214_000, p.total(), 0.001);
    }

    @Test void elCambioDeDireccionSeDeshace() {
        Pedido p = pedido();
        Historial h = new Historial();
        h.ejecutar(new CambioDireccion(p, new Direccion("Bogotá", 0)));
        assertEquals("Bogotá", p.direccion().ciudad());
        h.deshacer();
        assertEquals("Cali", p.direccion().ciudad());
    }

    @Test void trasElEnvioNoSePermitenComandos() {
        Pedido p = pedido();
        Historial h = new Historial();
        p.pagar(); p.iniciarPreparacion(); p.enviar();
        assertThrows(DominioException.class, () -> h.ejecutar(new Descuento(p, 10)));
        assertTrue(h.auditoria.isEmpty());
    }
}