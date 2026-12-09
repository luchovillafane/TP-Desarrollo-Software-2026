package ar.edu.utn.grupo27.evaluaciones.servicios;

import java.util.Hashtable;
import javax.naming.AuthenticationException;
import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.ldap.InitialLdapContext;
import javax.naming.ldap.Rdn;
import org.springframework.stereotype.Service;

/** Bind LDAPS de la organización de desarrollo. Usa el truststore JVM existente. */
@Service
public class ServicioLDAP {
    public boolean validarCredenciales(String usuario, String contrasenia) {
        if (usuario == null || usuario.isBlank() || contrasenia == null || contrasenia.isEmpty()) return false;
        try {
            String dn = new Rdn("uid", usuario) + ",ou=people,dc=grupo27,dc=local";
            Hashtable<String,Object> env = new Hashtable<>();
            env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
            env.put(Context.PROVIDER_URL, "ldaps://localhost:1636");
            env.put(Context.SECURITY_AUTHENTICATION, "simple");
            env.put(Context.SECURITY_PRINCIPAL, dn);
            env.put(Context.SECURITY_CREDENTIALS, contrasenia);
            env.put(Context.REFERRAL, "throw");
            env.put("com.sun.jndi.ldap.connect.timeout", "5000");
            env.put("com.sun.jndi.ldap.read.timeout", "5000");
            InitialLdapContext ldap = new InitialLdapContext(env, null);
            try {
                ldap.getAttributes(dn, new String[]{"uid"});
                return true;
            } finally { ldap.close(); }
        } catch (AuthenticationException e) {
            return false;
        } catch (NamingException e) {
            // No registrar DN, contraseña ni respuestas del servidor en mensajes públicos.
            throw new IllegalStateException("Servicio de autenticación no disponible", e);
        }
    }
}
