package ar.edu.utn.grupo27.evaluaciones.pruebas;

import ar.edu.utn.grupo27.evaluaciones.configuracion.*;
import ar.edu.utn.grupo27.evaluaciones.controladores.AdaptadorArchivoMultipart;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.*;
import ar.edu.utn.grupo27.evaluaciones.servicios.ArchivoImportable;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioConfiguracion.Parametros;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PatronesDisenoTest {
    @Test void adapterConservaNombreYContenido() {
        byte[] bytes = "Apellido;Nombre\nPÉREZ;ANA".getBytes(StandardCharsets.UTF_8);
        ArchivoImportable archivo = new AdaptadorArchivoMultipart(new MockMultipartFile("archivo", "prueba.csv", "text/csv", bytes));
        assertEquals("prueba.csv", archivo.nombre());
        assertArrayEquals(bytes, archivo.contenido());
    }
    @Test void adapterTraduceErrorDeLectura() throws IOException {
        MultipartFile multipart = mock(MultipartFile.class);
        when(multipart.getBytes()).thenThrow(new IOException("interno"));
        var error = assertThrows(ExcepcionNegocio.class, () -> new AdaptadorArchivoMultipart(multipart).contenido());
        assertEquals(CodigoError.VALIDACION, error.getCodigo());
        assertEquals("archivo", error.getErrores().getFirst().campo());
    }
    private static PreguntaEvaluacion pregunta(int id) {
        return new PreguntaEvaluacion(id,id,1,"P"+id,"Enunciado",null,"BINARIA",List.of(
            new ItemRespuestaEvaluacion(id*10+1,1,1,"SI",BigDecimal.TEN),
            new ItemRespuestaEvaluacion(id*10+2,2,2,"NO",BigDecimal.ZERO)));
    }
    private static CompetenciaEvaluacion competencia() {
        return new CompetenciaEvaluacion(0,1,"JAVA",BigDecimal.valueOf(5),List.of(
            new FactorEvaluacion(0,1,"FACTOR A",List.of(pregunta(1),pregunta(2),pregunta(3))),
            new FactorEvaluacion(0,2,"FACTOR B",List.of(pregunta(4),pregunta(5),pregunta(6)))));
    }
    private static final OffsetDateTime FECHA = OffsetDateTime.parse("2026-11-26T12:00:00Z");
    private static final Parametros CFG = new Parametros("INSTRUCCIONES",60,7,3,4);
    @Test void builderConservaConfiguracionYCopiaCompetencias() {
        var builder = new ModeloEvaluacionBuilder(1,FECHA).configurar(CFG).agregarCompetencia(competencia());
        var modelo = builder.construir();
        assertEquals(new ModeloEvaluacion(0,1,FECHA,"INSTRUCCIONES",60,7,3,4,List.of(competencia())), modelo);
        builder.agregarCompetencia(competencia());
        assertEquals(1,modelo.competencias().size());
        assertThrows(IllegalArgumentException.class,builder::construir);
    }
    @Test void builderNoConstruyeSinConfiguracionOCompetencias() {
        assertThrows(IllegalStateException.class, () -> new ModeloEvaluacionBuilder(1,FECHA).agregarCompetencia(competencia()).construir());
        assertThrows(IllegalArgumentException.class, () -> new ModeloEvaluacionBuilder(1,FECHA).configurar(CFG).construir());
    }
    @Test void estrategiaMantieneDosPreguntasPorFactor() {
        var modelo = new ModeloEvaluacionBuilder(1,FECHA).configurar(CFG).agregarCompetencia(competencia()).construir();
        EstrategiaSeleccionPreguntas estrategia = new SelectorPreguntasAleatorias(new Random(27));
        var combinaciones = new HashSet<List<Integer>>();
        for (int i=0;i<30;i++) {
            var ids = estrategia.seleccionarPreguntas(modelo).stream().map(PreguntaEvaluacion::idPregunta).toList();
            assertEquals(4, new HashSet<>(ids).size());
            assertEquals(2,ids.stream().filter(id -> id<=3).count());
            assertEquals(2,ids.stream().filter(id -> id>=4).count());
            combinaciones.add(ids);
        }
        assertTrue(combinaciones.size()>1);
    }
    @Test void factoryMethodCreaIdentidadConsultor() {
        var consultor = new Consultor(1,"consultor","PRUEBA","CONSULTOR",null,true);
        var sesion = new Sesion(1, FECHA, null, true, consultor);
        FabricaPrincipal<Sesion, PrincipalConsultor> fabrica = new FabricaPrincipalConsultor();
        var principal = fabrica.crearPrincipal(sesion);
        assertSame(sesion, principal.sesion());
        assertEquals("consultor", principal.getName());
    }
    @Test void factoryMethodCreaIdentidadCandidato() {
        FabricaPrincipal<FabricaPrincipalCandidato.Identidad, PrincipalCandidato> fabrica = new FabricaPrincipalCandidato();
        var principal = fabrica.crearPrincipal(new FabricaPrincipalCandidato.Identidad(21,31));
        assertEquals(new PrincipalCandidato(21,31), principal);
        assertEquals("candidato:21", principal.getName());
        assertThrows(IllegalArgumentException.class, () -> fabrica.crearPrincipal(new FabricaPrincipalCandidato.Identidad(0,31)));
    }
}
