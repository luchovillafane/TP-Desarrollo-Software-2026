package ar.edu.utn.grupo27.evaluaciones.controladores;

import ar.edu.utn.grupo27.evaluaciones.configuracion.PrincipalConsultor;
import ar.edu.utn.grupo27.evaluaciones.configuracion.PrincipalCandidato;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioAutenticacionCandidato;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Map;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.util.HtmlUtils;

@Controller
public class AutenticacionController {
    @GetMapping("/api/auth/csrf") @ResponseBody
    public ResponseEntity<Map<String,String>> csrf(CsrfToken csrf) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of(
            "headerName",csrf.getHeaderName(),"parameterName",csrf.getParameterName(),"token",csrf.getToken()));
    }
    @GetMapping("/api/auth/sesion") @ResponseBody
    public ResponseEntity<Map<String,String>> sesion(Authentication auth) {
        if(auth.getPrincipal() instanceof PrincipalConsultor p) {
            var c=p.sesion().getConsultor();
            return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of(
                "rol","CONSULTOR","usuario",p.getName(),"nombre",c.getNombre()+" "+c.getApellido()));
        }
        if(auth.getPrincipal() instanceof PrincipalCandidato)
            return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("rol","CANDIDATO"));
        return ResponseEntity.status(401).cacheControl(CacheControl.noStore()).build();
    }
    @GetMapping("/") public String raiz(Authentication auth) { return auth!=null && auth.getPrincipal() instanceof PrincipalCandidato ? "redirect:/cuestionario" : "redirect:/inicio"; }

    @GetMapping(value="/login", produces="text/html;charset=UTF-8")
    public ResponseEntity<String> login(HttpServletRequest req, CsrfToken csrf, Authentication auth) throws IOException {
        if (auth != null && auth.getPrincipal() instanceof PrincipalConsultor)
            return ResponseEntity.status(302).header("Location", req.getContextPath()+"/inicio").build();
        if (auth != null && auth.getPrincipal() instanceof PrincipalCandidato)
            return ResponseEntity.status(302).header("Location", req.getContextPath()+"/cuestionario").build();
        String mensaje = req.getParameterMap().containsKey("errorCandidato") ? ServicioAutenticacionCandidato.MENSAJE_INVALIDO :
            req.getParameterMap().containsKey("servicioCandidato") ? "No se pudo iniciar sesión. Intentá nuevamente más tarde." :
            req.getParameterMap().containsKey("error") ? "El usuario o la contraseña no son válidos" :
            req.getParameterMap().containsKey("servicio") ? "No se pudo iniciar sesión. Intentá nuevamente más tarde." :
            req.getParameterMap().containsKey("salida") ? "Sesión finalizada." : "";
        return html(cargar("login",csrf).replace("@@MENSAJE@@",HtmlUtils.htmlEscape(mensaje)));
    }

    @GetMapping(value="/inicio", produces="text/html;charset=UTF-8")
    public ResponseEntity<String> inicio(CsrfToken csrf, Authentication auth) throws IOException {
        var c = ((PrincipalConsultor)auth.getPrincipal()).sesion().getConsultor();
        return html(cargar("inicio",csrf).replace("@@CONSULTOR@@",HtmlUtils.htmlEscape(c.getNombre()+" "+c.getApellido())));
    }

    // CU026: la vista carga su estado mediante API autenticada.
    @GetMapping(value="/cuestionario", produces="text/html;charset=UTF-8")
    public ResponseEntity<String> cuestionario(CsrfToken csrf) throws IOException {
        return html(cargar("cuestionario",csrf));
    }

    private String cargar(String vista, CsrfToken csrf) throws IOException {
        try (var in = new ClassPathResource("vistas/"+vista+".html").getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8)
                .replace("@@CSRF_HEADER@@",HtmlUtils.htmlEscape(csrf.getHeaderName()))
                .replace("@@CSRF_NOMBRE@@",HtmlUtils.htmlEscape(csrf.getParameterName()))
                .replace("@@CSRF_VALOR@@",HtmlUtils.htmlEscape(csrf.getToken()));
        }
    }
    private ResponseEntity<String> html(String contenido) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .contentType(new MediaType("text","html",StandardCharsets.UTF_8)).body(contenido);
    }
}
