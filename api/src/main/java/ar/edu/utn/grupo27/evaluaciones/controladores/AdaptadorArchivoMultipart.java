package ar.edu.utn.grupo27.evaluaciones.controladores;

import ar.edu.utn.grupo27.evaluaciones.servicios.ArchivoImportable;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import org.springframework.web.multipart.MultipartFile;

/** Adapter de Spring MultipartFile al puerto de entrada de importación. */
public final class AdaptadorArchivoMultipart implements ArchivoImportable {
    private final MultipartFile archivo;
    public AdaptadorArchivoMultipart(MultipartFile archivo) { this.archivo = Objects.requireNonNull(archivo); }
    @Override public String nombre() { return archivo.getOriginalFilename(); }
    @Override public byte[] contenido() {
        try { return archivo.getBytes(); }
        catch (IOException e) {
            throw new ExcepcionNegocio(CodigoError.VALIDACION,
                List.of(new ErrorCampo("archivo", "No se pudo leer el archivo.")));
        }
    }
}
