package ar.edu.utn.grupo27.evaluaciones.pruebas;

import ar.edu.utn.grupo27.evaluaciones.dto.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import static org.junit.jupiter.api.Assertions.*;

class JsonDTOTest {
    private final ObjectMapper json = new ObjectMapper().registerModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Test void altaTransportaPesosExactos() throws Exception {
        var dto = json.readValue("""
            {"codigoCompetencia":"DEMO-C01","codigoFactor":"DEMO-F011","nombre":"Prueba",
             "enunciado":"¿Cómo?","idOpcionRespuesta":1,"ponderaciones":[
             {"idItem":1,"ordenVisualizacion":1,"descripcion":"Nunca","ponderacion":0.1250}]}
            """, PreguntaAltaDTO.class);
        assertEquals(1, dto.getIdOpcionRespuesta());
        assertEquals("¿Cómo?", dto.getEnunciado());
        assertEquals(new BigDecimal("0.1250"), dto.getPonderaciones().getFirst().getPonderacion());
        var vuelta = json.readValue(json.writeValueAsString(dto), PreguntaAltaDTO.class);
        assertEquals(dto.getPonderaciones().getFirst().getPonderacion(), vuelta.getPonderaciones().getFirst().getPonderacion());
    }
    @Test void omisionesNoSeOcultan() throws Exception {
        assertNull(json.readValue("{}", PreguntaAltaDTO.class).getPonderaciones());
        assertTrue(json.readValue("{\"ponderaciones\":[]}", PreguntaAltaDTO.class).getPonderaciones().isEmpty());
        assertNull(json.readValue("{\"ponderaciones\":[null]}", PreguntaAltaDTO.class).getPonderaciones().getFirst());
        assertNull(json.readValue("{\"ponderaciones\":[{}]}", PreguntaAltaDTO.class).getPonderaciones().getFirst().getPonderacion());
    }
    @Test void filaSinCompletarNoTieneCeroNiPosicion() throws Exception {
        var fila = new FilaOrdenMeritoDTO();
        fila.setEstado(EstadoCandidatoOrdenMerito.SIN_COMPLETAR);
        fila.setEstadoCuestionario(EstadoCuestionario.CANCELADO);
        fila.setFechaInicio(OffsetDateTime.parse("2026-11-25T12:00:00-03:00"));
        String texto = json.writeValueAsString(fila);
        var arbol = json.readTree(texto);
        assertTrue(arbol.get("posicion").isNull());
        assertTrue(arbol.get("puntajeTotal").isNull());
        assertEquals("CANCELADO", arbol.get("estadoCuestionario").asText());
        var vuelta = json.readValue(texto, FilaOrdenMeritoDTO.class);
        assertEquals(fila.getFechaInicio().toInstant(), vuelta.getFechaInicio().toInstant());
        assertNull(vuelta.getPuntajeTotal());
    }
}
