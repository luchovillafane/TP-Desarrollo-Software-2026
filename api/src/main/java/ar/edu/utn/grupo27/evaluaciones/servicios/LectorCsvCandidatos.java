package ar.edu.utn.grupo27.evaluaciones.servicios;

import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import java.nio.ByteBuffer;
import java.nio.charset.*;
import java.text.Normalizer;
import java.util.*;
import org.springframework.stereotype.Component;

/** CSV delimitado por punto y coma, UTF-8, con comillas dobles y escape de comillas. */
@Component
public class LectorCsvCandidatos {
    public static final int MAX_BYTES = 1024 * 1024;
    private static final List<String> CABECERA = List.of("nro candidato", "apellido", "nombre",
        "nro documento", "tipo documento", "fecha de nacimiento", "genero", "nacionalidad",
        "email", "escolaridad", "eliminado");
    public record Fila(int nroFila, List<String> campos) {}

    public List<Fila> leer(byte[] bytes) {
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_BYTES)
            throw fallo("El archivo debe contener datos y pesar como máximo 1 MiB.");
        String texto;
        try { texto = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString(); }
        catch (CharacterCodingException e) { throw fallo("El archivo debe estar codificado en UTF-8."); }
        if (texto.startsWith("\uFEFF")) texto = texto.substring(1);
        if (texto.indexOf(0) >= 0) throw fallo("El archivo contiene caracteres inválidos.");
        texto = texto.replace("\r\n", "\n").replace('\r', '\n');
        var filas = new ArrayList<Fila>();
        var campos = new ArrayList<String>();
        var campo = new StringBuilder();
        boolean entreComillas = false, cerradas = false;
        int linea = 1, inicio = 1;
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (entreComillas) {
                if (c == '"') {
                    if (i + 1 < texto.length() && texto.charAt(i + 1) == '"') { campo.append('"'); i++; }
                    else { entreComillas = false; cerradas = true; }
                } else { campo.append(c); if (c == '\n') linea++; }
            } else if (c == ';' || c == '\n') {
                campos.add(campo.toString()); campo.setLength(0); cerradas = false;
                if (c == '\n') {
                    filas.add(new Fila(inicio, List.copyOf(campos))); campos.clear();
                    inicio = ++linea;
                }
            } else if (c == '"' && campo.length() == 0 && !cerradas) {
                entreComillas = true;
            } else {
                if (cerradas || c == '"') throw fallo("Comillas CSV inválidas en la fila " + inicio + ".");
                campo.append(c);
            }
        }
        if (entreComillas) throw fallo("Comillas sin cerrar en la fila " + inicio + ".");
        if (!campos.isEmpty() || campo.length() > 0 || cerradas) {
            campos.add(campo.toString()); filas.add(new Fila(inicio, List.copyOf(campos)));
        }
        if (filas.isEmpty() || !filas.getFirst().campos().stream().map(LectorCsvCandidatos::normalizarCabecera).toList().equals(CABECERA))
            throw fallo("La cabecera debe contener las 11 columnas del CU006 en el orden indicado, separadas por punto y coma.");
        var datos = filas.subList(1, filas.size()).stream()
            .filter(f -> f.campos().size() != 1 || !f.campos().getFirst().isBlank()).toList();
        if (datos.isEmpty()) throw fallo("El archivo no contiene filas de candidatos.");
        return datos;
    }
    private static String normalizarCabecera(String s) {
        return Normalizer.normalize(s.strip(), Normalizer.Form.NFD).replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
    private static ExcepcionNegocio fallo(String mensaje) {
        return new ExcepcionNegocio(CodigoError.VALIDACION, List.of(new ErrorCampo("archivo", mensaje)));
    }
}
