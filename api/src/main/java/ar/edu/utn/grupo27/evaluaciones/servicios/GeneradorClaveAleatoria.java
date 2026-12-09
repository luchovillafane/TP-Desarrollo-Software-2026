package ar.edu.utn.grupo27.evaluaciones.servicios;
import java.security.SecureRandom;
public final class GeneradorClaveAleatoria {
    private static final String ALFABETO="ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private final SecureRandom azar=new SecureRandom();
    public String generar(){String clave;do{var b=new StringBuilder(8);for(int i=0;i<8;i++)b.append(ALFABETO.charAt(azar.nextInt(ALFABETO.length())));clave=b.toString();}while(!valida(clave));return clave;}
    public static boolean valida(String c){return c!=null&&c.matches("[A-Z0-9]{8}")&&c.matches(".*[A-Z].*")&&c.matches(".*[0-9].*");}
}
