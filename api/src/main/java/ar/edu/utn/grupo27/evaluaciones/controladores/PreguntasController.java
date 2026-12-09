package ar.edu.utn.grupo27.evaluaciones.controladores;

import ar.edu.utn.grupo27.evaluaciones.configuracion.PrincipalConsultor;
import ar.edu.utn.grupo27.evaluaciones.dto.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorPreguntas;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.HtmlUtils;

/** Protegido por ConfiguracionSeguridad de CU001. Endpoints de gestión de preguntas. */
@Controller
public class PreguntasController {
    private final GestorPreguntas gestor;
    public PreguntasController(GestorPreguntas gestor) { this.gestor = gestor; }

    @GetMapping(value="/preguntas", produces="text/html;charset=UTF-8")
    public ResponseEntity<String> pantalla(CsrfToken csrf, Authentication auth) throws IOException {
        var consultor = ((PrincipalConsultor) auth.getPrincipal()).sesion().getConsultor();
        try (var in = new ClassPathResource("vistas/preguntas.html").getInputStream()) {
            String vista = new String(in.readAllBytes(), StandardCharsets.UTF_8)
                .replace("@@CSRF_NOMBRE@@", HtmlUtils.htmlEscape(csrf.getParameterName()))
                .replace("@@CSRF_VALOR@@", HtmlUtils.htmlEscape(csrf.getToken()))
                .replace("@@CONSULTOR@@", HtmlUtils.htmlEscape(consultor.getNombre()+" "+consultor.getApellido()));
            return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(new MediaType("text", "html", StandardCharsets.UTF_8)).body(vista);
        }
    }
    @GetMapping(value="/api/preguntas", produces=MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody public ResponseEntity<List<PreguntaGestionDTO>> buscar(
            @RequestParam(name="competencia", defaultValue="") String competencia,
            @RequestParam(name="factor", defaultValue="") String factor,
            @RequestParam(name="nombrePregunta", defaultValue="") String nombrePregunta) {
        return sinCache(gestor.buscar(competencia, factor, nombrePregunta));
    }
    @GetMapping(value="/api/preguntas/competencias", produces=MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody public ResponseEntity<List<CompetenciaGestionDTO>> competencias() {
        return sinCache(gestor.listarCompetencias());
    }
    @GetMapping(value="/api/preguntas/factores", produces=MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody public ResponseEntity<List<FactorGestionDTO>> factores(
            @RequestParam(name="codigoCompetencia", defaultValue="") String codigoCompetencia) {
        return sinCache(gestor.listarFactores(codigoCompetencia));
    }
    @GetMapping(value="/api/preguntas/opciones-respuesta", produces=MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody public ResponseEntity<List<OpcionRespuestaGestionDTO>> opcionesRespuesta() {
        return sinCache(gestor.listarOpcionesRespuesta());
    }
    @GetMapping(value="/api/preguntas/opciones-respuesta/{id}/items", produces=MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody public ResponseEntity<List<ItemPonderacionDTO>> items(@PathVariable("id") int id) {
        return sinCache(gestor.obtenerItemsOpcionRespuesta(id));
    }
    @PostMapping(value="/api/preguntas", consumes=MediaType.APPLICATION_JSON_VALUE, produces=MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody public ResponseEntity<PreguntaGestionDTO> crear(@RequestBody PreguntaAltaDTO datos) {
        return ResponseEntity.status(201).cacheControl(CacheControl.noStore()).body(gestor.crear(datos));
    }
    @GetMapping(value="/api/preguntas/{id}", produces=MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody public ResponseEntity<PreguntaModificacionDTO> obtener(@PathVariable("id") int id) {
        return sinCache(gestor.obtenerPregunta(id));
    }
    @PutMapping(value="/api/preguntas/{id}", consumes=MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody public ResponseEntity<Void> modificar(@PathVariable("id") int id, @RequestBody PreguntaModificacionDTO datos) {
        if (datos == null || id != datos.getIdPregunta()) throw new ExcepcionNegocio(CodigoError.VALIDACION,
            List.of(new ErrorCampo("idPregunta", "El identificador de la pregunta no coincide.")));
        gestor.modificar(datos);
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }
    @DeleteMapping(value="/api/preguntas/{id}")
    @ResponseBody public ResponseEntity<Void> eliminar(@PathVariable("id") int id, Authentication auth) {
        var consultor = ((PrincipalConsultor) auth.getPrincipal()).sesion().getConsultor();
        gestor.eliminar(id, consultor);
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }
    private static <T> ResponseEntity<T> sinCache(T dato) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(dato);
    }
    public record ErrorRespuesta(String codigo, String mensaje, List<ErrorCampo> errores) {}
    @ExceptionHandler(ExcepcionNegocio.class)
    @ResponseBody public ResponseEntity<ErrorRespuesta> negocio(ExcepcionNegocio e) {
        int estado = e.getCodigo() == CodigoError.NO_ENCONTRADO ? 404 : e.getCodigo() == CodigoError.DUPLICADO ? 409 : 400;
        return ResponseEntity.status(estado).cacheControl(CacheControl.noStore())
            .body(new ErrorRespuesta(e.getCodigo().name(), e.getMensajePublico(), e.getErrores()));
    }
    @ExceptionHandler(ExcepcionPersistencia.class)
    @ResponseBody public ResponseEntity<ErrorRespuesta> persistencia(ExcepcionPersistencia e) {
        return ResponseEntity.status(e.getCodigo() == CodigoError.DUPLICADO ? 409 : 503).cacheControl(CacheControl.noStore())
            .body(new ErrorRespuesta(e.getCodigo().name(), e.getMensajePublico(), List.of()));
    }
}
