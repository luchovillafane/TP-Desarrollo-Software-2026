package ar.edu.utn.grupo27.evaluaciones.pruebas;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.dao.jdbc.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.ExcepcionNegocio;
import ar.edu.utn.grupo27.evaluaciones.gestores.*;
import ar.edu.utn.grupo27.evaluaciones.servicios.*;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CambiosQuirurgicosEtapa8Test {

    @Test
    @SuppressWarnings("unchecked")
    void preguntaDaoExcluyeFactorYCompetenciaEliminados() {
        var jdbc = mock(JdbcTemplate.class);
        when(jdbc.query(anyString(), any(RowMapper.class), any(), any(), any(), any(), any())).thenReturn(List.of());
        when(jdbc.query(anyString(), any(RowMapper.class), anyInt())).thenReturn(List.of());
        var dao = new PreguntaDAOImpl(jdbc);

        dao.buscar("COMUNICACION", "F01", "PREGUNTA");
        var sqlBuscar = ArgumentCaptor.forClass(String.class);
        verify(jdbc).query(sqlBuscar.capture(), any(RowMapper.class),
                eq("%COMUNICACION%"), eq("%COMUNICACION%"),
                eq("%F01%"), eq("%F01%"), eq("%PREGUNTA%"));
        assertTrue(sqlBuscar.getValue().contains("(c.nombre ILIKE ? ESCAPE '!' OR c.codigo ILIKE ? ESCAPE '!')"));
        assertTrue(sqlBuscar.getValue().contains("(f.nombre ILIKE ? ESCAPE '!' OR f.codigo ILIKE ? ESCAPE '!')"));
        assertTrue(sqlBuscar.getValue().contains("p.nombre ILIKE ? ESCAPE '!'"));
        assertTrue(sqlBuscar.getValue().contains("NOT p.eliminado"));
        assertTrue(sqlBuscar.getValue().contains("NOT f.eliminado"));
        assertTrue(sqlBuscar.getValue().contains("NOT c.eliminado"));

        dao.buscarPorId(10);
        var sqlId = ArgumentCaptor.forClass(String.class);
        verify(jdbc).query(sqlId.capture(), any(RowMapper.class), eq(10));
        assertTrue(sqlId.getValue().contains("NOT f.eliminado"));
        assertTrue(sqlId.getValue().contains("NOT c.eliminado"));
    }

    @Test
    void limitesDeBusquedaAlineadosConEsquemaV2() {
        var preguntas = mock(PreguntaDAO.class);
        var tx = mock(EjecutorTransaccional.class);
        when(tx.leerReporte(any())).thenAnswer(i -> ((Supplier<?>) i.getArgument(0)).get());
        when(preguntas.buscar(anyString(), anyString(), anyString())).thenReturn(List.of());

        var gp = new GestorPreguntas(preguntas, mock(CompetenciaDAO.class), mock(FactorDAO.class),
                tx, mock(OpcionRespuestaDAO.class), mock(ServicioAuditoria.class));

        // Competencia y factor admiten hasta 150; nombrePregunta mantiene limite 100
        assertDoesNotThrow(() -> gp.buscar("C".repeat(150), "F".repeat(150), "N".repeat(100)));
        assertThrows(ExcepcionNegocio.class, () -> gp.buscar("C".repeat(151), "", ""));
        assertThrows(ExcepcionNegocio.class, () -> gp.buscar("", "F".repeat(151), ""));
        assertThrows(ExcepcionNegocio.class, () -> gp.buscar("", "", "N".repeat(101)));

        // Candidato.nombre admite hasta 150 en buscarCandidatos
        var candidatos = mock(CandidatoDAO.class);
        when(candidatos.buscar(anyString(), anyString(), anyString())).thenReturn(List.of());
        var ge = new GestorEvaluaciones(candidatos, mock(CuestionarioDAO.class), mock(PuestoDAO.class),
                mock(ProcesoEvaluacionDAO.class), mock(ModeloEvaluacionDAO.class),
                mock(ConstructorModeloEvaluacion.class), mock(GeneradorCuestionarios.class),
                mock(ServicioClavesAcceso.class), mock(ServicioConfiguracion.class),
                tx, mock(BloqueoEvaluacion.class));

        assertDoesNotThrow(() -> ge.buscarCandidatos("A".repeat(100), "N".repeat(150), "1".repeat(50)));
        assertThrows(ExcepcionNegocio.class, () -> ge.buscarCandidatos("", "N".repeat(151), ""));
    }

    @Test
    void cuestionarioDaoActualizarInformaDelegacionCorrecta() {
        var dao = new CuestionarioDAOImpl(mock(JdbcTemplate.class));
        var ex = assertThrows(UnsupportedOperationException.class, () -> dao.actualizar(null));
        assertTrue(ex.getMessage().contains("EjecucionCuestionarioDAO"));
    }
}