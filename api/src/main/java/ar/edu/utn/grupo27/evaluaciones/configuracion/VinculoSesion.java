package ar.edu.utn.grupo27.evaluaciones.configuracion;

import ar.edu.utn.grupo27.evaluaciones.entidades.Sesion;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioAutenticacion;
import jakarta.servlet.http.HttpSessionBindingEvent;
import jakarta.servlet.http.HttpSessionBindingListener;
import org.slf4j.LoggerFactory;

/** Cierre al invalidar o expirar la sesión HTTP (almacenamiento local, no distribuido). */
public final class VinculoSesion implements HttpSessionBindingListener {
    private final ServicioAutenticacion servicio;
    private final Sesion sesion;
    public VinculoSesion(ServicioAutenticacion servicio, Sesion sesion) { this.servicio=servicio; this.sesion=sesion; }
    @Override public void valueUnbound(HttpSessionBindingEvent evento) {
        try { servicio.cerrarSesion(sesion); }
        catch (RuntimeException e) {
            // La sesión HTTP debe quedar invalidada incluso si PostgreSQL falla.
            LoggerFactory.getLogger(VinculoSesion.class).warn("No se pudo registrar el cierre de la sesión de negocio {}", sesion.getIdSesion());
        }
    }
}
