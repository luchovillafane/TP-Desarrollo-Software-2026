package ar.edu.utn.grupo27.evaluaciones.controladores;

import ar.edu.utn.grupo27.evaluaciones.configuracion.PrincipalConsultor;
import ar.edu.utn.grupo27.evaluaciones.dto.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GeneradorReportes;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.HtmlUtils;

@Controller
public class OrdenMeritoController {
    private final GeneradorReportes generador;
    public OrdenMeritoController(GeneradorReportes generador){this.generador=generador;}
    @GetMapping(value="/orden-merito",produces="text/html;charset=UTF-8")
    public ResponseEntity<String> pantalla(Authentication auth) throws IOException {
        var c=((PrincipalConsultor)auth.getPrincipal()).sesion().getConsultor();
        try(var in=new ClassPathResource("vistas/orden-merito.html").getInputStream()){
            return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(new MediaType("text","html",StandardCharsets.UTF_8))
                .body(new String(in.readAllBytes(),StandardCharsets.UTF_8).replace("@@CONSULTOR@@",HtmlUtils.htmlEscape(c.getNombre()+" "+c.getApellido())));
        }
    }
    @GetMapping(value="/api/orden-merito/puestos",produces=MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody public ResponseEntity<List<PuestoOrdenMeritoDTO>> puestos(@RequestParam(name="codigo",defaultValue="") String codigo,
        @RequestParam(name="nombre",defaultValue="") String nombre,@RequestParam(name="empresa",defaultValue="") String empresa){
        return sinCache(generador.buscarPuestos(codigo,nombre,empresa));
    }
    @GetMapping(value="/api/orden-merito/puestos/{id}/evaluaciones",produces=MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody public ResponseEntity<List<EvaluacionOrdenMeritoDTO>> evaluaciones(@PathVariable("id") int id){return sinCache(generador.obtenerEvaluaciones(id));}
    @GetMapping(value="/api/orden-merito/puestos/{id}/reporte",produces=MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody public ResponseEntity<OrdenMeritoDTO> reporte(@PathVariable("id") int id,@RequestParam(name="evaluaciones",required=false) List<Integer> ids){return sinCache(generador.generarOrdenMerito(id,ids));}
    private static <T> ResponseEntity<T> sinCache(T v){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(v);}
    public record ErrorRespuesta(String codigo,String mensaje,List<ErrorCampo> errores){}
    @ExceptionHandler(ExcepcionNegocio.class) @ResponseBody public ResponseEntity<ErrorRespuesta> negocio(ExcepcionNegocio e){
        int status=e.getCodigo()==CodigoError.NO_ENCONTRADO?404:e.getCodigo()==CodigoError.CONSISTENCIA?409:400;
        return ResponseEntity.status(status).cacheControl(CacheControl.noStore()).body(new ErrorRespuesta(e.getCodigo().name(),e.getMensajePublico(),e.getErrores()));
    }
    @ExceptionHandler(ExcepcionPersistencia.class) @ResponseBody public ResponseEntity<ErrorRespuesta> persistencia(ExcepcionPersistencia e){
        return ResponseEntity.status(503).cacheControl(CacheControl.noStore()).body(new ErrorRespuesta(e.getCodigo().name(),e.getMensajePublico(),List.of()));
    }
}
