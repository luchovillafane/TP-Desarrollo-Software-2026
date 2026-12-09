package ar.edu.utn.grupo27.evaluaciones.servicios;

import java.util.*;

/** Datos no confiables del proveedor: validar antes de presentar al consultor. */
public record PropuestaIA(String nombre, String enunciado, String descripcion, int idOpcionRespuesta) {
    public record Opcion(int id, String nombre, String descripcion, List<String> items) {}
    public record Contexto(String codigoCompetencia, String competencia, String descripcionCompetencia,
                           String codigoFactor, String factor, String descripcionFactor, List<Opcion> opciones) {}
    public PropuestaIA validar(Contexto c) {
        String n = texto(nombre, 100, true), e = texto(enunciado, 500, true), d = texto(descripcion, 500, false);
        if (c.opciones().stream().noneMatch(o -> o.id() == idOpcionRespuesta))
            throw new IllegalArgumentException("Opción fuera del catálogo permitido");
        return new PropuestaIA(n, e, d, idOpcionRespuesta);
    }
    private static String texto(String v, int max, boolean obligatorio) {
        String s = v == null ? "" : v.strip().toUpperCase(Locale.ROOT);
        if ((obligatorio && s.isBlank()) || s.codePointCount(0,s.length()) > max || s.codePoints().anyMatch(ch -> ch == 0 || (Character.isISOControl(ch) && ch != '\n' && ch != '\t')))
            throw new IllegalArgumentException("Texto generado inválido");
        return s;
    }
    public static PropuestaIA simular(Contexto c) {
        if (c.opciones().isEmpty()) throw new IllegalArgumentException("Sin opciones vigentes");
        // Preferir una escala de frecuencia cuando exista; si no, adaptar a una afirmación.
        var o = c.opciones().stream().filter(x -> x.nombre().toUpperCase(Locale.ROOT).contains("FRECUENCIA")).findFirst().orElse(c.opciones().getFirst());
        String f = c.factor().strip();
        String n = "CONDUCTA OBSERVABLE: " + f;
        if(n.codePointCount(0,n.length())>100) n=n.substring(0,n.offsetByCodePoints(0,100));
        return new PropuestaIA(n,"DEMUESTRA CONDUCTAS OBSERVABLES RELACIONADAS CON " + f + " EN SITUACIONES DE TRABAJO.",
            "PROPUESTA SIMULADA PARA EVALUAR EL FACTOR " + f + ". REVISAR SU ADECUACIÓN A LA OPCIÓN DE RESPUESTA.",o.id()).validar(c);
    }
}
