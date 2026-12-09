package ar.edu.utn.grupo27.evaluaciones.servicios;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.dao.ConsultorDAO;
import ar.edu.utn.grupo27.evaluaciones.dao.SesionDAO;
import ar.edu.utn.grupo27.evaluaciones.entidades.Consultor;
import ar.edu.utn.grupo27.evaluaciones.entidades.Sesion;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class ServicioAutenticacion {
    public static final String MENSAJE_INVALIDO = "El usuario o la contraseña no son válidos";
    private final ServicioLDAP ldap;
    private final ConsultorDAO consultores;
    private final SesionDAO sesiones;
    private final EjecutorTransaccional tx;

    public ServicioAutenticacion(ServicioLDAP ldap, ConsultorDAO consultores, SesionDAO sesiones, EjecutorTransaccional tx) {
        this.ldap = ldap; this.consultores = consultores; this.sesiones = sesiones; this.tx = tx;
    }

    public Sesion autenticarConsultor(String usuario, String contrasenia) {
        String visible = usuario == null ? "" : usuario.strip().toUpperCase(Locale.ROOT);
        if (visible.isBlank() || visible.length() > 15 || contrasenia == null || contrasenia.isEmpty() || contrasenia.length() > 20)
            throw new BadCredentialsException(MENSAJE_INVALIDO);
        // El catálogo demo y el DN LDAP utilizan uid en minúsculas.
        String uid = visible.toLowerCase(Locale.ROOT);
        // Nunca abrir una transacción SQL durante una llamada LDAP.
        if (!ldap.validarCredenciales(uid, contrasenia)) throw new BadCredentialsException(MENSAJE_INVALIDO);
        return tx.escribir(() -> {
            Consultor c = consultores.buscarPorUsuario(uid);
            if (c == null || !c.estaActivo()) throw new BadCredentialsException(MENSAJE_INVALIDO);
            Sesion s = new Sesion(0, OffsetDateTime.now(ZoneOffset.UTC), null, true, c);
            sesiones.guardar(s);
            return s;
        });
    }

    public void cerrarSesion(Sesion sesion) {
        if (sesion == null) return;
        synchronized (sesion) {
            if (!sesion.isActiva()) return;
            OffsetDateTime fin = OffsetDateTime.now(ZoneOffset.UTC);
            if (fin.isBefore(sesion.getFechaHoraInicio())) fin = sesion.getFechaHoraInicio();
            Sesion cerrada = new Sesion(sesion.getIdSesion(), sesion.getFechaHoraInicio(), fin, false, sesion.getConsultor());
            tx.escribir(() -> { sesiones.actualizar(cerrada); return null; });
            sesion.cerrar(fin);
        }
    }
    // El ingreso de candidatos se realiza en ServicioAutenticacionCandidato (sin LDAP).
}
