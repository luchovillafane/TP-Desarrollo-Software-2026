package ar.edu.utn.grupo27.evaluaciones.controladores;

import ar.edu.utn.grupo27.evaluaciones.dto.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorOpcionesRespuesta;
import java.util.List;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

/** CU024 y CU029. Acceso exclusivo del consultor por ConfiguracionSeguridad. */
@RestController
@RequestMapping("/api/opciones-respuesta")
public class OpcionesRespuestaController {
    private final GestorOpcionesRespuesta gestor;
    public OpcionesRespuestaController(GestorOpcionesRespuesta gestor) { this.gestor = gestor; }

    @PostMapping(consumes=MediaType.APPLICATION_JSON_VALUE, produces=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<OpcionRespuestaDetalleDTO> crear(@RequestBody OpcionRespuestaAltaDTO datos) {
        return ResponseEntity.status(201).cacheControl(CacheControl.noStore()).body(gestor.crear(datos));
    }

    @GetMapping(produces=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<OpcionRespuestaGestionDTO>> buscar(@RequestParam(defaultValue="") String nombre) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(gestor.buscar(nombre));
    }

    @GetMapping(value="/{id}", produces=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<OpcionRespuestaDetalleDTO> obtener(@PathVariable("id") int id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(gestor.obtener(id));
    }

    public record ErrorRespuesta(String codigo, String mensaje, List<ErrorCampo> errores) {}

    @ExceptionHandler(ExcepcionNegocio.class)
    public ResponseEntity<ErrorRespuesta> negocio(ExcepcionNegocio e) {
        int estado = switch (e.getCodigo()) {
            case DUPLICADO -> 409;
            case NO_ENCONTRADO -> 404;
            default -> 400;
        };
        return ResponseEntity.status(estado).cacheControl(CacheControl.noStore())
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
            .body(new ErrorRespuesta(CodigoError.VALIDACION.name(), "JSON inválido.", List.of()));
    }
}
