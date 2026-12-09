package ar.edu.utn.grupo27.evaluaciones.pruebas;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.controladores.CompetenciasController;
import ar.edu.utn.grupo27.evaluaciones.dao.CompetenciaDAO;
import ar.edu.utn.grupo27.evaluaciones.dto.CompetenciaGestionDTO;
import ar.edu.utn.grupo27.evaluaciones.entidades.Competencia;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoCompetencia;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorCompetencias;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AltaCompetenciaTest {
    CompetenciaDAO dao;
    EjecutorTransaccional tx;
    GestorCompetencias gestor;
    @BeforeEach void preparar() {
        dao = mock(CompetenciaDAO.class);
        tx = mock(EjecutorTransaccional.class);
        when(tx.escribir(any())).thenAnswer(i -> ((Supplier<?>) i.getArgument(0)).get());
        when(dao.listarActivas()).thenReturn(List.of());
        gestor = new GestorCompetencias(dao, tx);
    }
    @Test void altaNormalizaYDevuelve201() {
        var dto = new CompetenciaGestionDTO(" c01 ", " java ", " programación ", TipoCompetencia.TECNICA);
        var respuesta = new CompetenciasController(gestor).crear(dto);
        assertEquals(201, respuesta.getStatusCode().value());
        assertEquals("C01", respuesta.getBody().getCodigo());
        assertEquals("JAVA", respuesta.getBody().getNombre());
        assertEquals("PROGRAMACIÓN", respuesta.getBody().getDescripcion());
        verify(dao).guardar(argThat(c -> c.getCodigo().equals("C01") && !c.isEliminado()
            && c.getTipo() == TipoCompetencia.TECNICA));
    }
    @Test void informaTodasLasOmisiones() {
        var e = assertThrows(ExcepcionNegocio.class, () -> gestor.crear(new CompetenciaGestionDTO()));
        assertEquals(CodigoError.VALIDACION, e.getCodigo());
        assertEquals(4, e.getErrores().size());
        verify(dao, never()).guardar(any());
    }
    @Test void rechazaLongitudesYCaracteresInvalidos() {
        var dto = new CompetenciaGestionDTO("A".repeat(51), "B".repeat(151), "a\0b", TipoCompetencia.TECNICA);
        var e = assertThrows(ExcepcionNegocio.class, () -> gestor.crear(dto));
        assertEquals(3, e.getErrores().size());
        verify(dao, never()).guardar(any());
    }
    @Test void informaDuplicadosDeCodigoYNombre() {
        when(dao.listarActivas()).thenReturn(List.of(new Competencia(1,"c01","Java",null,TipoCompetencia.TECNICA,false)));
        var dto = new CompetenciaGestionDTO("C01", "JAVA", "DESCRIPCION", TipoCompetencia.TECNICA);
        var e = assertThrows(ExcepcionNegocio.class, () -> gestor.crear(dto));
        assertEquals(CodigoError.DUPLICADO, e.getCodigo());
        assertEquals(2, e.getErrores().size());
        assertEquals(409, new CompetenciasController(gestor).negocio(e).getStatusCode().value());
        verify(dao, never()).guardar(any());
    }
}
