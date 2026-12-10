package ar.edu.utn.grupo27.evaluaciones.servicios;

import ar.edu.utn.grupo27.evaluaciones.configuracion.PrincipalCandidato;
import ar.edu.utn.grupo27.evaluaciones.configuracion.FabricaPrincipal;
import ar.edu.utn.grupo27.evaluaciones.configuracion.FabricaPrincipalCandidato;
import ar.edu.utn.grupo27.evaluaciones.dao.CredencialCandidatoDAO;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoDocumento;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class ServicioAutenticacionCandidato {
    public static final String MENSAJE_INVALIDO="Los datos ingresados no son válidos o no existe un cuestionario para el Candidato";
    private final CredencialCandidatoDAO credenciales;
    private final FabricaPrincipal<FabricaPrincipalCandidato.Identidad, PrincipalCandidato> fabrica = new FabricaPrincipalCandidato();
    private final ServicioClavesAcceso claves;
    private final String hashFicticio;
    public ServicioAutenticacionCandidato(CredencialCandidatoDAO credenciales,ServicioClavesAcceso claves){
        this.credenciales=credenciales;this.claves=claves;
        // BCrypt también cuando la identidad no existe; sin conservar la clave ficticia.
        this.hashFicticio=claves.proteger(claves.generarClaveAcceso());
    }
    public PrincipalCandidato autenticarCandidato(String tipo,String documento,String clave){
        TipoDocumento t;
        try{t=TipoDocumento.valueOf(tipo==null?"":tipo);}catch(IllegalArgumentException e){throw invalido();}
        String nro=documento==null?"":documento.strip();
        if(nro.isEmpty()||nro.length()>32||!ServicioClavesAcceso.valida(clave))throw invalido();
        var c=credenciales.buscarVigente(t,nro);
        boolean valido=claves.verificar(clave,c==null?hashFicticio:c.hash());
        if(c==null||!valido)throw invalido();
        // CU001 solo autentica. CU026 revalidará estado, plazo, propiedad y accesos bajo bloqueo.
        return fabrica.crearPrincipal(new FabricaPrincipalCandidato.Identidad(c.idCandidato(), c.idCuestionario()));
    }
    private static BadCredentialsException invalido(){return new BadCredentialsException(MENSAJE_INVALIDO);}
}
