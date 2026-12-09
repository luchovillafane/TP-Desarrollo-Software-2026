package ar.edu.utn.grupo27.evaluaciones.pruebas;

import ar.edu.utn.grupo27.evaluaciones.controladores.EvaluacionesController;
import ar.edu.utn.grupo27.evaluaciones.controladores.EvaluacionesController.Identificador;
import ar.edu.utn.grupo27.evaluaciones.excepciones.ExcepcionNegocio;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorEvaluaciones.Borrador;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EvaluacionesSalidaTest {
    private static final String ATRIBUTO = "g27.e8.borrador";
    private final EvaluacionesController controller = new EvaluacionesController(null, null);
    private final MockHttpSession sesion = new MockHttpSession();
    private final UUID id = UUID.randomUUID();

    private Borrador preparar(boolean vencido) {
        Borrador b = mock(Borrador.class);
        when(b.id()).thenReturn(id);
        when(b.vencido()).thenReturn(vencido);
        when(b.confirmado()).thenReturn(9);
        sesion.setAttribute(ATRIBUTO, b);
        return b;
    }

    @Test void salirConPreparacionVencida() {
        preparar(true);
        assertEquals(Boolean.TRUE, controller.descartar(new Identificador(id), sesion).getBody().get("ok"));
        assertNull(sesion.getAttribute(ATRIBUTO));
    }

    @Test void salirConPreparacionVigente() {
        preparar(false);
        assertEquals(Boolean.TRUE, controller.descartar(new Identificador(id), sesion).getBody().get("ok"));
        assertNull(sesion.getAttribute(ATRIBUTO));
    }

    @Test void salirSinPreparacionEsIdempotente() {
        assertEquals(Boolean.TRUE, controller.descartar(new Identificador(id), sesion).getBody().get("ok"));
    }

    @Test void noDescartarUnaPreparacionDistinta() {
        Borrador b = preparar(false);
        assertThrows(ExcepcionNegocio.class, () -> controller.descartar(new Identificador(UUID.randomUUID()), sesion));
        assertSame(b, sesion.getAttribute(ATRIBUTO));
    }

    @Test void exportacionVencidaSigueBloqueadaYPermiteSalir() {
        preparar(true);
        assertThrows(ExcepcionNegocio.class, () -> controller.exportar(new Identificador(id), sesion));
        assertNull(sesion.getAttribute(ATRIBUTO));
        assertEquals(Boolean.TRUE, controller.descartar(new Identificador(id), sesion).getBody().get("ok"));
    }

    @Test void confirmacionVencidaSigueBloqueada() {
        preparar(true);
        assertThrows(ExcepcionNegocio.class, () -> controller.confirmar(new Identificador(id), sesion));
        assertNull(sesion.getAttribute(ATRIBUTO));
    }
}