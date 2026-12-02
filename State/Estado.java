package State;

import Dominio.DominioException;
import Dominio.Pedido;

/** State: por defecto toda operación es inválida; cada estado habilita solo las suyas. */
public enum Estado {
    PENDIENTE {
        @Override public void pagar(Pedido p)    { p.pasarA(PAGADO); }
        @Override public void cancelar(Pedido p) { p.pasarA(CANCELADO); }
        @Override public void validarModificable() {}
        @Override public void validarCambioEnvio() {}
    },
    PAGADO {
        @Override public void iniciarPreparacion(Pedido p) { p.pasarA(EN_PREPARACION); }
        @Override public void cancelar(Pedido p)           { p.pasarA(CANCELADO); }
        @Override public void validarModificable() {}
    },
    EN_PREPARACION {
        @Override public void enviar(Pedido p)   { p.pasarA(ENVIADO); }
        @Override public void cancelar(Pedido p) { p.pasarA(CANCELADO); }
        @Override public void validarModificable() {}
    },
    ENVIADO {
        @Override public void entregar(Pedido p) { p.pasarA(ENTREGADO); }
    },
    ENTREGADO {},   // terminal
    CANCELADO {};   // terminal

    public void pagar(Pedido p)              { no("pagar"); }
    public void iniciarPreparacion(Pedido p) { no("iniciar preparación"); }
    public void enviar(Pedido p)             { no("enviar"); }
    public void entregar(Pedido p)           { no("entregar"); }
    public void cancelar(Pedido p)           { no("cancelar"); }
    public void validarModificable()         { no("modificar"); }
    public void validarCambioEnvio()         { no("cambiar modalidad de envío"); }

    private void no(String accion) {
        throw new DominioException("No se puede " + accion + " en estado " + name());
    }
}