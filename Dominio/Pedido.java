package Dominio;

import Chain.Validador;
import Observer.Observador;
import State.Estado;
import Strategy.Envio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Contexto de State, Strategy y Observer. */
public class Pedido {
    private final String id;
    private final Cliente cliente;
    private final List<Item> items;
    private Direccion dir;
    private Envio envio;
    private Estado estado = Estado.PENDIENTE;
    private double desc;
    private String rechazo;
    private final Map<String, List<Observador>> observadores = new HashMap<>();

    public Pedido(String id, Cliente cliente, List<Item> items, Direccion dir, Envio envio) {
        this.id = id;
        this.cliente = cliente;
        this.items = List.copyOf(items);
        this.dir = dir;
        this.envio = envio;
    }

    // ---- Consultas ----
    public Cliente cliente()     { return cliente; }
    public List<Item> items()    { return items; }
    public Direccion direccion() { return dir; }
    public Estado estado()       { return estado; }
    public double descuentoActual() { return desc; }
    public double subtotal()     { return items.stream().mapToDouble(Item::subtotal).sum(); }
    public double peso()         { return items.stream().mapToDouble(Item::peso).sum(); }
    /** Se recalcula en cada consulta: el cambio de estrategia es transparente. */
    public double total()        { return subtotal() * (1 - desc / 100) + envio.costo(this); }

    // ---- Strategy y cambios administrativos ----
    public void cambiarEnvio(Envio e)  { estado.validarCambioEnvio(); envio = e; }
    public void descuento(double pct)  { estado.validarModificable(); desc = pct; }
    public void direccion(Direccion d) { estado.validarModificable(); dir = d; }

    // ---- State: delegación pura ----
    public void pagar()              { estado.pagar(this); }
    public void iniciarPreparacion() { estado.iniciarPreparacion(this); }
    public void enviar()             { estado.enviar(this); }
    public void entregar()           { estado.entregar(this); }
    public void cancelar()           { estado.cancelar(this); }

    // ---- Chain of Responsibility ----
    public Optional<String> validar(Validador cadena) {
        Optional<String> resultado = cadena.validar(this);
        resultado.ifPresent(motivo -> { rechazo = motivo; cancelar(); });
        return resultado;
    }

    // ---- Observer ----
    /** Suscribe a todos los cambios de estado. */
    public void suscribir(Observador o) { suscribir("*", o); }

    /** Suscribe solo a los cambios cuyo estado destino sea el indicado (ej. "PAGADO"). */
    public void suscribir(String estadoDestino, Observador o) {
        observadores.computeIfAbsent(estadoDestino, k -> new ArrayList<>()).add(o);
    }

    public void pasarA(Estado nuevo) {
        Estado antes = estado;
        estado = nuevo;
        for (String clave : List.of("*", nuevo.name())) {
            observadores.getOrDefault(clave, List.of())
                    .forEach(o -> o.on(id, antes.name(), nuevo.name()));
        }
    }
}