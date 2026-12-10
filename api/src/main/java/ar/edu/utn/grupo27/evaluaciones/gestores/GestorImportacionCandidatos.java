package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.dto.ImportacionCandidatosDTO;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.servicios.LectorCsvCandidatos;
import ar.edu.utn.grupo27.evaluaciones.servicios.ArchivoImportable;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;

/** CU006: importar por número de candidato, conservar identificadores e historial. */
@Service
public class GestorImportacionCandidatos {
    private final CandidatoDAO candidatos;
    private final ImportacionCandidatosDAO importaciones;
    private final LectorCsvCandidatos lector;
    private final EjecutorTransaccional tx;
    public GestorImportacionCandidatos(CandidatoDAO candidatos, ImportacionCandidatosDAO importaciones,
                                      LectorCsvCandidatos lector, EjecutorTransaccional tx) {
        this.candidatos = candidatos; this.importaciones = importaciones; this.lector = lector; this.tx = tx;
    }
    public ImportacionCandidatosDTO importar(ArchivoImportable archivo) {
        Objects.requireNonNull(archivo);
        return importar(archivo.nombre(), archivo.contenido());
    }
    public ImportacionCandidatosDTO importar(String nombreArchivo, byte[] contenido) {
        String nombre = nombreArchivo == null ? "" : nombreArchivo.replace('\\', '/');
        nombre = nombre.substring(nombre.lastIndexOf('/') + 1).strip();
        if (nombre.isBlank() || nombre.codePointCount(0, nombre.length()) > 255 || nombre.codePoints().anyMatch(Character::isISOControl)
                || !nombre.toLowerCase(Locale.ROOT).endsWith(".csv"))
            throw new ExcepcionNegocio(CodigoError.VALIDACION, List.of(new ErrorCampo("archivo", "Seleccione un archivo CSV válido.")));
        var filas = lector.leer(contenido);
        String archivo = nombre;
        var frecuencias = new HashMap<String, Integer>();
        for (var fila : filas) if (!fila.campos().isEmpty()) frecuencias.merge(fila.campos().getFirst().strip(), 1, Integer::sum);
        return tx.escribir(() -> {
            var importacion = new ImportacionCandidatos(0, OffsetDateTime.now(ZoneOffset.UTC), archivo);
            var detalles = new ArrayList<DetalleImportacionCandidato>();
            for (var fila : filas) {
                var f = fila.campos().stream().map(String::strip).toList();
                Candidato datos;
                String nro;
                boolean baja;
                // Solo errores de contenido se tratan por fila; nunca se capturan errores SQL aquí.
                try {
                    if (f.size() != 11) throw new IllegalArgumentException("Se requieren 11 columnas.");
                    nro = texto(f.get(0), 50, true, "Nro candidato");
                    if (frecuencias.getOrDefault(nro, 0) > 1) throw new IllegalArgumentException("Número de candidato repetido en el archivo.");
                    if (!f.get(10).equalsIgnoreCase("true") && !f.get(10).equalsIgnoreCase("false"))
                        throw new IllegalArgumentException("Eliminado debe ser True o False.");
                    baja = Boolean.parseBoolean(f.get(10));
                    datos = baja ? null : candidato(f, 0);
                } catch (IllegalArgumentException e) {
                    detalles.add(detalle(importacion, fila.nroFila(), ResultadoImportacion.RECHAZADO, e.getMessage(), null));
                    continue;
                }
                Candidato existente = candidatos.buscarPorNroCandidato(nro);
                if (baja) {
                    if (existente == null || existente.isEliminado()) {
                        detalles.add(detalle(importacion, fila.nroFila(), ResultadoImportacion.RECHAZADO, "No existe un candidato activo para dar de baja.", existente));
                    } else {
                        candidatos.eliminar(existente);
                        detalles.add(detalle(importacion, fila.nroFila(), ResultadoImportacion.ELIMINADO, null, existente));
                    }
                    continue;
                }
                Candidato porDocumento = candidatos.buscarPorDocumento(datos.getTipoDocumento(), datos.getNroDocumento());
                if (porDocumento != null && (existente == null || existente.getIdCandidato() != porDocumento.getIdCandidato())) {
                    detalles.add(detalle(importacion, fila.nroFila(), ResultadoImportacion.RECHAZADO, "El documento pertenece a otro candidato.", existente));
                    continue;
                }
                if (existente == null) {
                    candidatos.guardar(datos);
                    detalles.add(detalle(importacion, fila.nroFila(), ResultadoImportacion.CREADO, null, datos));
                } else {
                    // La entidad tiene campos finales: reconstruir con el mismo ID, sin reemplazar el registro.
                    Candidato actualizado = candidato(f, existente.getIdCandidato());
                    candidatos.actualizar(actualizado);
                    detalles.add(detalle(importacion, fila.nroFila(), ResultadoImportacion.ACTUALIZADO, null, actualizado));
                }
            }
            importacion.cargarDetalles(detalles);
            importaciones.guardar(importacion);
            var rechazos = detalles.stream().filter(d -> d.getResultado() == ResultadoImportacion.RECHAZADO)
                .map(d -> new ImportacionCandidatosDTO.Rechazo(d.getNroFila(), d.getObservacion())).toList();
            return new ImportacionCandidatosDTO(importacion.getIdImportacion(), importacion.getCantidadCreados(),
                importacion.getCantidadActualizados(), importacion.getCantidadEliminados(), importacion.getCantidadRechazados(), rechazos);
        });
    }
    private static Candidato candidato(List<String> f, int id) {
        TipoDocumento tipo;
        Genero genero;
        LocalDate fecha;
        try { tipo = TipoDocumento.valueOf(f.get(4).toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException e) { throw new IllegalArgumentException("Tipo documento debe ser DNI, LE, LC o PP."); }
        try { genero = f.get(6).isEmpty() ? null : Genero.valueOf(f.get(6).toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException e) { throw new IllegalArgumentException("Género debe ser H o M."); }
        try {
            if (!f.get(5).isEmpty() && !f.get(5).matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))
                throw new IllegalArgumentException("Fecha de nacimiento inválida (aaaa-mm-dd).");
            fecha = f.get(5).isEmpty() ? null : LocalDate.parse(f.get(5));
            if (fecha != null && fecha.getYear() == 0) throw new IllegalArgumentException("Fecha de nacimiento inválida.");
        }
        catch (java.time.format.DateTimeParseException e) { throw new IllegalArgumentException("Fecha de nacimiento inválida (aaaa-mm-dd)."); }
        return new Candidato(id, texto(f.get(0),50,true,"Nro candidato"), texto(f.get(1),100,true,"Apellido"),
            texto(f.get(2),150,true,"Nombre"), tipo, texto(f.get(3),32,true,"Nro documento"), fecha, genero,
            texto(f.get(7),100,false,"Nacionalidad"), texto(f.get(8),254,false,"Email"), texto(f.get(9),100,false,"Escolaridad"), false);
    }
    private static String texto(String s, int max, boolean requerido, String campo) {
        if (s.isBlank()) { if (requerido) throw new IllegalArgumentException(campo + " es obligatorio."); return null; }
        if (s.codePointCount(0,s.length()) > max) throw new IllegalArgumentException(campo + " supera la longitud permitida.");
        return s;
    }
    private static DetalleImportacionCandidato detalle(ImportacionCandidatos i, int fila, ResultadoImportacion r, String motivo, Candidato c) {
        return new DetalleImportacionCandidato(0, fila, r, motivo, i, c);
    }
}
