package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

/** Validaciones comunes; sin dependencias de persistencia. */
final class Dominio {
    private Dominio() {}
    static int id(int v) { if(v<0) throw new IllegalArgumentException("Id negativo"); return v; }
    static int positivo(int v,String campo) { if(v<=0) throw new IllegalArgumentException(campo+" debe ser positivo"); return v; }
    static String texto(String v,int max,boolean requerido,String campo) {
        if (requerido && (v==null || v.isBlank())) throw new IllegalArgumentException(campo+" obligatorio");
        if (v!=null && (v.indexOf(0)>=0 || (max>0 && v.codePointCount(0,v.length())>max))) throw new IllegalArgumentException(campo+" invalido o demasiado largo"); return v;
    }
    static boolean puntajeValido(BigDecimal v) { return v!=null && v.signum()>=0 && v.compareTo(BigDecimal.TEN)<=0 && v.stripTrailingZeros().scale()<=4; }
    static BigDecimal puntaje(BigDecimal v) { if(!puntajeValido(v)) throw new IllegalArgumentException("Puntaje entre 0 y 10, hasta 4 decimales"); return v; }
    static boolean mismo(Object a,Object b,int ida,int idb) { return a==b || (a!=null && b!=null && ida>0 && ida==idb); }
    static <T> List<T> cargada(List<T> v,String nombre) { if(v==null) throw new IllegalStateException("Coleccion no cargada: "+nombre); return v; }
    static void fechas(OffsetDateTime inicio,OffsetDateTime fin) { if(fin!=null && (inicio==null || fin.isBefore(inicio))) throw new IllegalArgumentException("Fechas inconsistentes"); }
}
