import Chain.*;
import Command.*;
import Dominio.*;
import Observer.*;
import Strategy.Envio;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        Pedido p = new Pedido("PED-1", new Cliente(true),
                List.of(new Item("P1", "Laptop", 2, 100_000, 2)),
                new Direccion("Cali", 0), Envio.ESTANDAR);

        Notificador n = new Notificador();
        Bodega b = new Bodega();
        Auditoria au = new Auditoria();
        p.suscribir(n);
        p.suscribir(au);
        p.suscribir("PAGADO", b);

        Stock cadena = new Stock(Map.of("P1", 10));
        cadena.luego(new Fraude(5_000_000)).luego(new Cobertura(Set.of("Cali", "Bogotá")));

        System.out.println("Total estándar: " + p.total());
        p.cambiarEnvio(Envio.EXPRESS);
        System.out.println("Total express:  " + p.total());
        System.out.println("Validación: " + p.validar(cadena).orElse("aprobado"));

        Historial h = new Historial();
        h.ejecutar(new Descuento(p, 10));
        System.out.println("Con 10% desc.: " + p.total());
        h.deshacer();
        System.out.println("Tras undo:     " + p.total());

        p.pagar();
        p.iniciarPreparacion();
        p.enviar();
        try {
            p.cancelar();
        } catch (DominioException e) {
            System.out.println("Bloqueado: " + e.getMessage());
        }
        p.entregar();

        n.log.forEach(System.out::println);
        System.out.println(b.log);
        au.log.forEach(System.out::println);
        System.out.println(h.auditoria);
    }
}