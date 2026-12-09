package ar.edu.utn.grupo27.evaluaciones.controladores;

import ar.edu.utn.grupo27.evaluaciones.dto.CompetenciaGestionDTO;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorCompetencias;
import java.util.List;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

/** CU013. Acceso exclusivo del consultor por ConfiguracionSeguridad. */
@RestController
@RequestMapping("/api/competencias")
public class CompetenciasController {
    private final GestorCompetencias gestor;
    public CompetenciasController(GestorCompetencias gestor) { this.gestor = gestor; }

    @PostMapping(consumes=MediaType.APPLICATION_JSON_VALUE, produces=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CompetenciaGestionDTO> crear(@RequestBody CompetenciaGestionDTO datos) {
        return ResponseEntity.status(201).cacheControl(CacheControl.noStore()).body(gestor.crear(datos));
    }

    public record ErrorRespuesta(String codigo, String mensaje, List<ErrorCampo> errores) {}

    @ExceptionHandler(ExcepcionNegocio.class)
    public ResponseEntity<ErrorRespuesta> negocio(ExcepcionNegocio e) {
        return ResponseEntity.status(e.getCodigo() == CodigoError.DUPLICADO ? 409 : 400)
            .cacheControl(CacheControl.noStore())
            .body(new ErrorRespuesta(e.getCodigo().name(), e.getMensajePublico(), e.getErrores()));
    }

    @ExceptionHandler(ExcepcionPersistencia.class)
    public ResponseEntity<ErrorRespuesta> persistencia(ExcepcionPersistencia e) {
        return ResponseEntity.status(e.getCodigo() == CodigoError.DUPLICADO ? 409 : 503)
            .cacheControl(CacheControl.noStore())
            .body(new ErrorRespuesta(e.getCodigo().name(), e.getMensajePublico(), List.of()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorRespuesta> formatoInvalido() {
        return ResponseEntity.badRequest().cacheControl(CacheControl.noStore())
            .body(new ErrorRespuesta(CodigoError.VALIDACION.name(), "JSON inválido o tipo de competencia no reconocido.", List.of()));
    }
}
