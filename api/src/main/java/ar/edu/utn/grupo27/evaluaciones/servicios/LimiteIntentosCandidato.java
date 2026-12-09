package ar.edu.utn.grupo27.evaluaciones.servicios;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Límite local, por ventana fija. No guarda documentos ni credenciales.
 * Solo para un servidor local; una instalación distribuida requiere un límite compartido. */
public final class LimiteIntentosCandidato {
    private final Clock reloj;
    private final Map<String,Integer> porOrigen=new HashMap<>();
    private long ventana=Long.MIN_VALUE;
    private int total;
    public LimiteIntentosCandidato(Clock reloj){this.reloj=Objects.requireNonNull(reloj);}
    public synchronized boolean permitir(String origen){
        long actual=Math.floorDiv(reloj.millis(),60_000L);
        if(actual>ventana){ventana=actual;porOrigen.clear();total=0;}
        String ip=origen==null?"desconocido":origen;
        int n=porOrigen.getOrDefault(ip,0);
        if(total>=60||n>=10)return false;
        porOrigen.put(ip,n+1);total++;return true;
    }
}
