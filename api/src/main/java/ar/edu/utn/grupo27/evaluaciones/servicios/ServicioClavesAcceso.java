package ar.edu.utn.grupo27.evaluaciones.servicios;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
@Service
public class ServicioClavesAcceso {
    private final GeneradorClaveAleatoria azar=new GeneradorClaveAleatoria();
    private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder(12);
    public String generarClaveAcceso(){return azar.generar();}
    public static boolean valida(String c){return GeneradorClaveAleatoria.valida(c);}
    public String proteger(String clave){if(!valida(clave))throw new IllegalArgumentException("Clave inválida");return encoder.encode(clave);}
    public boolean verificar(String clave,String hash){return valida(clave)&&hash!=null&&encoder.matches(clave,hash);}
}
