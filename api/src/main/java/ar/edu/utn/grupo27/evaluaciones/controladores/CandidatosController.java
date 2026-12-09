package ar.edu.utn.grupo27.evaluaciones.controladores;

import ar.edu.utn.grupo27.evaluaciones.dto.ImportacionCandidatosDTO;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorImportacionCandidatos;
import java.io.IOException;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

/** CU006. Protegido por la cadena de seguridad de consultores. */
@RestController
@RequestMapping("/api/candidatos")
public class CandidatosController {
    private final GestorImportacionCandidatos gestor;
    public CandidatosController(GestorImportacionCandidatos gestor) { this.gestor = gestor; }
    @PostMapping(value="/importar", consumes=MediaType.MULTIPART_FORM_DATA_VALUE, produces=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ImportacionCandidatosDTO> importar(@RequestParam("archivo") MultipartFile archivo) {
        try { return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(gestor.importar(archivo.getOriginalFilename(), archivo.getBytes())); }
        catch (IOException e) { throw new ExcepcionNegocio(CodigoError.VALIDACION, List.of(new ErrorCampo("archivo", "No se pudo leer el archivo."))); }
    }
    public record ErrorRespuesta(String codigo, String mensaje, List<ErrorCampo> errores) {}
    @ExceptionHandler(ExcepcionNegocio.class)
    public ResponseEntity<ErrorRespuesta> negocio(ExcepcionNegocio e) {
        return ResponseEntity.status(e.getCodigo() == CodigoError.DUPLICADO ? 409 : 400).cacheControl(CacheControl.noStore())
            .body(new ErrorRespuesta(e.getCodigo().name(), e.getMensajePublico(), e.getErrores()));
    }
    @ExceptionHandler(ExcepcionPersistencia.class)
    public ResponseEntity<ErrorRespuesta> persistencia(ExcepcionPersistencia e) {
        return ResponseEntity.status(e.getCodigo() == CodigoError.DUPLICADO ? 409 : 503).cacheControl(CacheControl.noStore())
            .body(new ErrorRespuesta(e.getCodigo().name(), e.getMensajePublico(), List.of()));
    }
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ErrorRespuesta> faltaArchivo() {
        return negocio(new ExcepcionNegocio(CodigoError.VALIDACION, List.of(new ErrorCampo("archivo", "Seleccione un archivo CSV."))));
    }
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorRespuesta> demasiadoGrande() {
        return ResponseEntity.status(413).cacheControl(CacheControl.noStore())
            .body(new ErrorRespuesta("VALIDACION", "El archivo supera el tamaño permitido.", List.of()));
    }
}
