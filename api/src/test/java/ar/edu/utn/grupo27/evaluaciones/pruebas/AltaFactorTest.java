package ar.edu.utn.grupo27.evaluaciones.pruebas;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.controladores.FactoresController;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.dto.FactorAltaDTO;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoCompetencia;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorFactores;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AltaFactorTest {
    FactorDAO dao;
    CompetenciaDAO competencias;
    EjecutorTransaccional tx;
    GestorFactores gestor;
    Competencia competencia;

    @BeforeEach void preparar() {
        dao = mock(FactorDAO.class);
        competencias = mock(CompetenciaDAO.class);
        tx = mock(EjecutorTransaccional.class);
        when(tx.escribir(any())).thenAnswer(i -> ((Supplier<?>) i.getArgument(0)).get());
        when(tx.leerReporte(any())).thenAnswer(i -> ((Supplier<?>) i.getArgument(0)).get());
        competencia = new Competencia(1,"C01","JAVA","DESCRIPCION",TipoCompetencia.TECNICA,false);
        when(competencias.buscarPorCodigo("C01")).thenReturn(competencia);
        when(dao.buscar("", "")).thenReturn(List.of());
        when(dao.buscarPorCompetencia(competencia)).thenReturn(List.of());
        gestor = new GestorFactores(dao, competencias, tx);
    }
    @Test void altaNormalizada201() {
        var r = new FactoresController(gestor).crear(new FactorAltaDTO(" f01 "," clases "," descripción ",1," c01 "));
        assertEquals(201,r.getStatusCode().value());
        assertEquals(new FactorAltaDTO("F01","CLASES","DESCRIPCIÓN",1,"C01"),r.getBody());
        verify(dao).guardar(argThat(f -> f.getCompetencia() == competencia && f.getNroOrden()==1 && !f.isEliminado()));
    }
    @Test void informaTodasLasOmisiones() {
        var e = assertThrows(ExcepcionNegocio.class, () -> gestor.crear(new FactorAltaDTO(null,null,null,null,null)));
        assertEquals(CodigoError.VALIDACION,e.getCodigo());
        assertEquals(5,e.getErrores().size());
        verify(dao,never()).guardar(any());
    }
    @Test void rechazaCompetenciaInexistente() {
        var e = assertThrows(ExcepcionNegocio.class, () -> gestor.crear(new FactorAltaDTO("F01","CLASES","D",1,"OTRA")));
        assertEquals(CodigoError.VALIDACION,e.getCodigo());
        verify(dao,never()).guardar(any());
    }
    @Test void rechazaOrdenNoPositivoYLongitudes() {
        var e = assertThrows(ExcepcionNegocio.class, () -> gestor.crear(new FactorAltaDTO("F".repeat(51),"N".repeat(151),"D",0,"C01")));
        assertEquals(3,e.getErrores().size());
        verify(dao,never()).guardar(any());
    }
    @Test void informaTresDuplicados() {
        var previo = new Factor(1,"F01","CLASES","D",1,false,competencia);
        when(dao.buscar("", "")).thenReturn(List.of(previo));
        when(dao.buscarPorCompetencia(competencia)).thenReturn(List.of(previo));
        var e = assertThrows(ExcepcionNegocio.class, () -> gestor.crear(new FactorAltaDTO("f01","clases","D",1,"C01")));
        assertEquals(CodigoError.DUPLICADO,e.getCodigo());
        assertEquals(3,e.getErrores().size());
        assertEquals(409,new FactoresController(gestor).negocio(e).getStatusCode().value());
        verify(dao,never()).guardar(any());
    }
    @Test void permiteMismoOrdenEnOtraCompetencia() {
        var otra = new Competencia(2,"C02","SQL","D",TipoCompetencia.TECNICA,false);
        when(dao.buscar("", "")).thenReturn(List.of(new Factor(2,"F02","CONSULTAS","D",1,false,otra)));
        gestor.crear(new FactorAltaDTO("F01","CLASES","D",1,"C01"));
        verify(dao).guardar(any());
    }
    @Test void sugierePrimerOrdenLibre() {
        when(dao.buscarPorCompetencia(competencia)).thenReturn(List.of(new Factor(1,"F01","A","D",1,false,competencia),new Factor(2,"F02","B","D",3,false,competencia)));
        var r = gestor.consultarOrdenes("c01");
        assertEquals(List.of(1,3),r.ocupados());
        assertEquals(Integer.valueOf(2),r.sugerido());
    }
}
