package ar.edu.utn.grupo27.evaluaciones.controladores;
import ar.edu.utn.grupo27.evaluaciones.configuracion.PrincipalCandidato;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorCuestionarios;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorCuestionarios.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import jakarta.servlet.http.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.WebUtils;
@RestController @RequestMapping("/api/cuestionario")
public class CuestionariosController {
    private static final String ACCESO="g27.e8.acceso";
    private final GestorCuestionarios gestor;
    public CuestionariosController(GestorCuestionarios gestor){this.gestor=gestor;}
    private static PrincipalCandidato p(Authentication a){return (PrincipalCandidato)a.getPrincipal();}
    private static Integer acceso(HttpSession s){return (Integer)s.getAttribute(ACCESO);}
    private static <T> ResponseEntity<T> ok(T v){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(v);}
    // POST con CSRF incluso para consultar: la consulta puede registrar el vencimiento.
    @PostMapping("/estado") public ResponseEntity<Vista> estado(Authentication a,HttpSession s){synchronized(WebUtils.getSessionMutex(s)){return ok(gestor.obtenerCuestionario(p(a),acceso(s)));}}
    @PostMapping("/iniciar") public ResponseEntity<Vista> iniciar(Authentication a,HttpSession s,HttpServletRequest req){synchronized(WebUtils.getSessionMutex(s)){
        var r=gestor.iniciarOReanudar(p(a),acceso(s),req.getRemoteAddr());if(r.acceso()!=null)s.setAttribute(ACCESO,r.acceso());return ok(r.vista());}}
    @PostMapping("/confirmar") public ResponseEntity<Vista> confirmar(Authentication a,HttpSession s,@RequestBody Envio e){synchronized(WebUtils.getSessionMutex(s)){return ok(gestor.confirmarBloque(p(a),acceso(s),e));}}
    @PostMapping("/guardar-salir") public ResponseEntity<Vista> guardarSalir(Authentication a,HttpSession s,@RequestBody Envio e){synchronized(WebUtils.getSessionMutex(s)){
        var v=gestor.guardarRespuestasParciales(p(a),acceso(s),e);
        if("Progreso guardado.".equals(v.mensaje())){s.invalidate();SecurityContextHolder.clearContext();}return ok(v);}}
    public record ErrorRespuesta(String mensaje,List<ErrorCampo> errores){}
    @ExceptionHandler(ExcepcionNegocio.class) public ResponseEntity<ErrorRespuesta> negocio(ExcepcionNegocio e){return ResponseEntity.badRequest().cacheControl(CacheControl.noStore()).body(new ErrorRespuesta(e.getMensajePublico(),e.getErrores()));}
    @ExceptionHandler(ExcepcionPersistencia.class) public ResponseEntity<ErrorRespuesta> persistencia(ExcepcionPersistencia e){return ResponseEntity.status(503).cacheControl(CacheControl.noStore()).body(new ErrorRespuesta(e.getMensajePublico(),List.of()));}
}
