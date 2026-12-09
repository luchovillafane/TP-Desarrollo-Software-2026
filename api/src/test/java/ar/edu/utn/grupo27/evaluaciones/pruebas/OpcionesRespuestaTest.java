package ar.edu.utn.grupo27.evaluaciones.pruebas;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.controladores.OpcionesRespuestaController;
import ar.edu.utn.grupo27.evaluaciones.dao.OpcionRespuestaDAO;
import ar.edu.utn.grupo27.evaluaciones.dto.OpcionRespuestaAltaDTO;
import ar.edu.utn.grupo27.evaluaciones.dto.OpcionRespuestaAltaDTO.Item;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorOpcionesRespuesta;
import java.util.*;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OpcionesRespuestaTest {
    OpcionRespuestaDAO dao;
    GestorOpcionesRespuesta gestor;
    OpcionesRespuestaController controller;

    @BeforeEach void preparar() {
        dao = mock(OpcionRespuestaDAO.class);
        var tx = mock(EjecutorTransaccional.class);
        when(tx.escribir(any())).thenAnswer(i -> ((Supplier<?>) i.getArgument(0)).get());
        when(tx.leerReporte(any())).thenAnswer(i -> ((Supplier<?>) i.getArgument(0)).get());
        when(dao.listarActivas()).thenReturn(List.of());
        gestor = new GestorOpcionesRespuesta(dao, tx);
        controller = new OpcionesRespuestaController(gestor);
    }
    private OpcionRespuestaAltaDTO datos(List<Item> items) { return new OpcionRespuestaAltaDTO(" prueba "," descripción ",items); }
    private List<Item> validos() { return List.of(new Item(2," sí "),new Item(1," no ")); }
    private OpcionRespuesta existente() {
        var o = new OpcionRespuesta(1,"PRUEBA","D",false);
        o.cargarItems(List.of(new ItemOpcionRespuesta(2,2,"SÍ",o),new ItemOpcionRespuesta(1,1,"NO",o)));
        return o;
    }
    @Test void altaNormalizadaConIdentificadoresYOrden() {
        doAnswer(i -> { OpcionRespuesta o=i.getArgument(0); o.asignarId(9); int id=30; for(var item:o.obtenerItems()) item.asignarId(id++); return null; }).when(dao).guardar(any());
        var r=controller.crear(datos(validos()));
        assertEquals(201,r.getStatusCode().value());
        var b=r.getBody();
        assertEquals(9,b.idOpcionRespuesta());
        assertEquals("PRUEBA",b.nombre()); assertEquals("DESCRIPCIÓN",b.descripcion());
        assertEquals(List.of("NO","SÍ"),b.items().stream().map(i->i.getDescripcion()).toList());
        assertEquals(List.of(30,31),b.items().stream().map(i->i.getIdItem()).toList());
        verify(dao).guardar(argThat(o->o.validarOrdenConsecutivo() && !o.isEliminado()));
    }
    @Test void todasLasOmisiones() {
        var e=assertThrows(ExcepcionNegocio.class,()->gestor.crear(new OpcionRespuestaAltaDTO(null,null,null)));
        assertEquals(3,e.getErrores().size()); assertEquals(400,controller.negocio(e).getStatusCode().value()); verify(dao,never()).guardar(any());
    }
    @Test void rechazaNombreDuplicado() {
        when(dao.listarActivas()).thenReturn(List.of(existente()));
        var e=assertThrows(ExcepcionNegocio.class,()->gestor.crear(datos(validos())));
        assertEquals(409,controller.negocio(e).getStatusCode().value()); verify(dao,never()).guardar(any());
    }
    @Test void rechazaOrdenNoConsecutivo() {
        var e=assertThrows(ExcepcionNegocio.class,()->gestor.crear(datos(List.of(new Item(1,"A"),new Item(3,"B")))));
        assertEquals("items[1].ordenVisualizacion",e.getErrores().getFirst().campo()); verify(dao,never()).guardar(any());
    }
    @Test void rechazaOrdenDuplicado() {
        assertThrows(ExcepcionNegocio.class,()->gestor.crear(datos(List.of(new Item(1,"A"),new Item(1,"B"))))); verify(dao,never()).guardar(any());
    }
    @Test void rechazaDescripcionDuplicadaNormalizada() {
        var e=assertThrows(ExcepcionNegocio.class,()->gestor.crear(datos(List.of(new Item(1," Sí "),new Item(2,"sí")))));
        assertEquals("items[1].descripcion",e.getErrores().getFirst().campo()); verify(dao,never()).guardar(any());
    }
    @Test void rechazaItemNuloYNombreLargo() {
        var e=assertThrows(ExcepcionNegocio.class,()->gestor.crear(new OpcionRespuestaAltaDTO("N".repeat(151),"D",Arrays.asList(null,new Item(2,"B")))));
        assertEquals(3,e.getErrores().size()); verify(dao,never()).guardar(any());
    }
    @Test void exigeDosItems() {
        assertThrows(ExcepcionNegocio.class,()->gestor.crear(datos(List.of(new Item(1,"A"))))); verify(dao,never()).guardar(any());
    }
    @Test void listaTodoSiNoHayFiltro() {
        when(dao.listarActivas()).thenReturn(List.of(existente()));
        assertEquals("PRUEBA",controller.buscar("  ").getBody().getFirst().getNombre()); verify(dao).listarActivas(); verify(dao,never()).buscarPorNombre(any());
    }
    @Test void filtraPorNombre() {
        when(dao.buscarPorNombre("rue")).thenReturn(List.of(existente()));
        assertEquals(1,gestor.buscar(" rue ").size()); verify(dao).buscarPorNombre("rue");
    }
    @Test void consultaDetalleOrdenado() {
        when(dao.buscarPorId(1)).thenReturn(existente());
        assertEquals(List.of(1,2),controller.obtener(1).getBody().items().stream().map(i->i.getOrdenVisualizacion()).toList());
    }
    @Test void detalleInexistente() {
        var e=assertThrows(ExcepcionNegocio.class,()->gestor.obtener(99));
        assertEquals(404,controller.negocio(e).getStatusCode().value());
    }
}
