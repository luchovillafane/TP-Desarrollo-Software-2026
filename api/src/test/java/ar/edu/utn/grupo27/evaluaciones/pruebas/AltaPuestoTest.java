package ar.edu.utn.grupo27.evaluaciones.pruebas;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.controladores.PuestosController;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.dto.PuestoAltaDTO;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoCompetencia;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorPuestos;
import java.math.BigDecimal;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AltaPuestoTest {
    PuestoDAO puestos;
    EmpresaDAO empresas;
    CompetenciaDAO competencias;
    EjecutorTransaccional tx;
    GestorPuestos gestor;
    Empresa empresa;
    Competencia c1, c2;
    @BeforeEach void preparar() {
        puestos = mock(PuestoDAO.class);
        empresas = mock(EmpresaDAO.class);
        competencias = mock(CompetenciaDAO.class);
        tx = mock(EjecutorTransaccional.class);
        when(tx.escribir(any())).thenAnswer(i -> ((Supplier<?>) i.getArgument(0)).get());
        when(tx.leerReporte(any())).thenAnswer(i -> ((Supplier<?>) i.getArgument(0)).get());
        when(puestos.listarActivos()).thenReturn(List.of());
        empresa = new Empresa(1,"EMPRESA",true);
        c1 = new Competencia(1,"C1","JAVA",null,TipoCompetencia.TECNICA,false);
        c2 = new Competencia(2,"C2","EQUIPO",null,TipoCompetencia.ACTITUDINAL,false);
        when(empresas.buscarPorNombre("EMPRESA")).thenReturn(empresa);
        when(competencias.buscarPorCodigo("C1")).thenReturn(c1);
        when(competencias.buscarPorCodigo("C2")).thenReturn(c2);
        gestor = new GestorPuestos(puestos, empresas, competencias, tx);
    }
    private PuestoAltaDTO.Requisito r(String c, String p) {
        return new PuestoAltaDTO.Requisito(c, new BigDecimal(p));
    }
    private PuestoAltaDTO dto(PuestoAltaDTO.Requisito... rs) {
        return new PuestoAltaDTO(" p01 "," analista "," descripción "," empresa ",List.of(rs));
    }
    @Test void altaNormalizaYGuardaTodosLosRequisitos() {
        var respuesta = new PuestosController(gestor).crear(dto(r(" c1 ","0"),r("C2","10")));
        assertEquals(201,respuesta.getStatusCode().value());
        assertEquals("P01",respuesta.getBody().codigo());
        assertEquals("ANALISTA",respuesta.getBody().nombre());
        assertEquals("DESCRIPCIÓN",respuesta.getBody().descripcion());
        var captor = ArgumentCaptor.forClass(Puesto.class);
        verify(puestos).guardar(captor.capture());
        var p = captor.getValue();
        assertSame(empresa,p.getEmpresa());
        assertEquals(2,p.getRequisitos().size());
        assertSame(c1,p.getRequisitos().get(0).getCompetencia());
        assertEquals(BigDecimal.TEN,p.getRequisitos().get(1).getPuntajeMinimo());
        verify(empresas,never()).guardar(any());
    }
    @Test void creaEmpresaNuevaAntesDelPuesto() {
        when(empresas.buscarPorNombre("EMPRESA")).thenReturn(null);
        doAnswer(i -> { ((Empresa)i.getArgument(0)).asignarId(7); return null; }).when(empresas).guardar(any());
        gestor.crear(dto(r("C1","5")));
        var orden = inOrder(empresas,puestos);
        orden.verify(empresas).guardar(argThat(e -> e.getNombre().equals("EMPRESA") && e.isActiva()));
        orden.verify(puestos).guardar(argThat(p -> p.getEmpresa().getIdEmpresa()==7));
    }
    @Test void informaTodasLasOmisiones() {
        var e = assertThrows(ExcepcionNegocio.class, () -> gestor.crear(new PuestoAltaDTO(null,null,null,null,null)));
        assertEquals(5,e.getErrores().size());
        assertEquals(CodigoError.VALIDACION,e.getCodigo());
        verify(puestos,never()).guardar(any());
    }
    @Test void rechazaCodigoYNombreDuplicados() {
        when(puestos.listarActivos()).thenReturn(List.of(new Puesto(1,"p01","Analista",null,false,empresa)));
        var e = assertThrows(ExcepcionNegocio.class, () -> gestor.crear(dto(r("C1","5"))));
        assertEquals(CodigoError.DUPLICADO,e.getCodigo());
        assertEquals(2,e.getErrores().size());
        assertEquals(409,new PuestosController(gestor).negocio(e).getStatusCode().value());
        verify(puestos,never()).guardar(any());
    }
    @Test void rechazaCompetenciaRepetida() {
        var e = assertThrows(ExcepcionNegocio.class, () -> gestor.crear(dto(r("C1","5"),r(" c1 ","6"))));
        assertEquals(CodigoError.VALIDACION,e.getCodigo());
        assertEquals(1,e.getErrores().size());
        verify(puestos,never()).guardar(any());
    }
    @Test void rechazaPuntajesInvalidosYPrecisionExcesiva() {
        var e = assertThrows(ExcepcionNegocio.class, () -> gestor.crear(dto(r("C1","-1"),r("C2","10.1"),r("C3","0.00001"))));
        assertEquals(3,e.getErrores().size());
        verify(puestos,never()).guardar(any());
    }
    @Test void rechazaCompetenciaInexistenteSinCrearEmpresa() {
        when(empresas.buscarPorNombre("EMPRESA")).thenReturn(null);
        var e = assertThrows(ExcepcionNegocio.class, () -> gestor.crear(dto(r("NO-EXISTE","5"))));
        assertEquals(CodigoError.VALIDACION,e.getCodigo());
        verify(empresas,never()).guardar(any());
        verify(puestos,never()).guardar(any());
    }
    @Test void rechazaEmpresaInactiva() {
        empresa.desactivar();
        assertThrows(ExcepcionNegocio.class, () -> gestor.crear(dto(r("C1","5"))));
        verify(puestos,never()).guardar(any());
    }
    @Test void listaSoloEmpresasActivas() {
        when(empresas.listar()).thenReturn(List.of(empresa,new Empresa(2,"INACTIVA",false)));
        assertEquals(List.of("EMPRESA"),gestor.listarEmpresas());
    }
}
