package ar.edu.utn.grupo27.evaluaciones.controladores;
import ar.edu.utn.grupo27.evaluaciones.configuracion.PrincipalConsultor;
import ar.edu.utn.grupo27.evaluaciones.dto.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorEvaluaciones;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorEvaluaciones.Borrador;
import ar.edu.utn.grupo27.evaluaciones.gestores.ExportadorClavesExcel;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.HtmlUtils;
import org.springframework.web.util.WebUtils;
@Controller
public class EvaluacionesController {
    private static final String BORRADOR="g27.e8.borrador";
    private final GestorEvaluaciones gestor;private final ExportadorClavesExcel excel;
    public EvaluacionesController(GestorEvaluaciones gestor,ExportadorClavesExcel excel){this.gestor=gestor;this.excel=excel;}
    public record Seleccion(List<String> candidatos,String codigoPuesto){}
    public record Identificador(UUID id){}
    public record Minimo(String nombre,java.math.BigDecimal puntaje){}
    public record Preparacion(UUID id,List<CandidatoEvaluacionDTO> candidatos,String puesto,List<Minimo> requisitos){}
    public record Confirmacion(int idProcesoEvaluacion){}
    public record ErrorRespuesta(String codigo,String mensaje,List<ErrorCampo> errores){}
    private static <T> ResponseEntity<T> ok(T v){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(v);}
    private static ExcepcionNegocio invalido(){return new ExcepcionNegocio(CodigoError.VALIDACION,List.of(new ErrorCampo("evaluacion","La preparación no está disponible. Iniciá una evaluación nueva.")));}
    private static Borrador obtener(HttpSession s,UUID id){var b=(Borrador)s.getAttribute(BORRADOR);if(b==null||!b.id().equals(id))throw invalido();if(b.vencido()){s.removeAttribute(BORRADOR);throw invalido();}return b;}
    @GetMapping(value="/evaluaciones",produces="text/html;charset=UTF-8")
    public ResponseEntity<String> pantalla(Authentication auth,CsrfToken csrf,HttpSession s) throws IOException {
        var c=((PrincipalConsultor)auth.getPrincipal()).sesion().getConsultor();
        synchronized(WebUtils.getSessionMutex(s)){s.removeAttribute(BORRADOR);}
        try(var in=new ClassPathResource("vistas/evaluaciones.html").getInputStream()){
            return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(new MediaType("text","html",StandardCharsets.UTF_8)).body(new String(in.readAllBytes(),StandardCharsets.UTF_8).replace("@@CONSULTOR@@",HtmlUtils.htmlEscape(c.getNombre()+" "+c.getApellido())).replace("@@CSRF_HEADER@@",HtmlUtils.htmlEscape(csrf.getHeaderName())).replace("@@CSRF_VALOR@@",HtmlUtils.htmlEscape(csrf.getToken())));
        }
    }
    @GetMapping("/api/evaluaciones/candidatos") @ResponseBody
    public ResponseEntity<List<CandidatoGestionDTO>> buscar(@RequestParam(name="apellido",defaultValue="") String a,@RequestParam(name="nombre",defaultValue="") String n,@RequestParam(name="nroCandidato",defaultValue="") String nro){return ok(gestor.buscarCandidatos(a,n,nro));}
    @PostMapping("/api/evaluaciones/disponibilidad") @ResponseBody
    public ResponseEntity<List<CandidatoGestionDTO>> disponibilidad(@RequestBody Seleccion s){return ok(gestor.validarDisponibilidad(s.candidatos()));}
    @GetMapping("/api/evaluaciones/puestos") @ResponseBody
    public ResponseEntity<List<PuestoGestionDTO>> puestos(){return ok(gestor.listarPuestos());}
    @GetMapping("/api/evaluaciones/puesto") @ResponseBody
    public ResponseEntity<PuestoEvaluacionDTO> puesto(@RequestParam("codigo") String codigo){return ok(gestor.seleccionarPuesto(codigo));}
    @PostMapping("/api/evaluaciones/preparar") @ResponseBody
    public ResponseEntity<Preparacion> preparar(@RequestBody Seleccion req,HttpSession s){synchronized(WebUtils.getSessionMutex(s)){
        var anterior=(Borrador)s.getAttribute(BORRADOR);if(anterior!=null&&!anterior.vencido())throw invalido();s.removeAttribute(BORRADOR);
        var b=gestor.prepararEvaluacion(req.candidatos(),req.codigoPuesto());s.setAttribute(BORRADOR,b);return ok(new Preparacion(b.id(),b.filas(),b.nombre(),b.competencias().stream().map(c->new Minimo(c.nombre(),c.puntajeMinimo())).toList()));}}
    @PostMapping("/api/evaluaciones/confirmar") @ResponseBody
    public ResponseEntity<Confirmacion> confirmar(@RequestBody Identificador req,HttpSession s){synchronized(WebUtils.getSessionMutex(s)){return ok(new Confirmacion(gestor.confirmarEvaluacion(obtener(s,req.id()))));}}
    @PostMapping("/api/evaluaciones/descartar") @ResponseBody
    public ResponseEntity<Map<String,Boolean>> descartar(@RequestBody Identificador req,HttpSession s){synchronized(WebUtils.getSessionMutex(s)){var b=(Borrador)s.getAttribute(BORRADOR);
        if(b!=null){if(!b.id().equals(req.id()))throw invalido();s.removeAttribute(BORRADOR);}
        return ok(Map.of("ok",true));}}
    @PostMapping("/api/evaluaciones/exportar") @ResponseBody
    public ResponseEntity<byte[]> exportar(@RequestBody Identificador req,HttpSession s) throws IOException {synchronized(WebUtils.getSessionMutex(s)){
        var b=(Borrador)s.getAttribute(BORRADOR);
        if(b==null||!b.id().equals(req.id())||b.vencido()){
            if(b!=null&&b.id().equals(req.id())&&b.vencido())s.removeAttribute(BORRADOR);
            throw new ExcepcionNegocio(CodigoError.VALIDACION,List.of(new ErrorCampo("exportacion","La exportaci\u00f3n ya no est\u00e1 disponible. Si la evaluaci\u00f3n fue confirmada, permanece guardada. Puede salir sin repetirla.")));
        }
        if(b.confirmado()==null)throw invalido();var a=excel.exportarClaves(b.filas(),b.nombre(),OffsetDateTime.now());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.parseMediaType("application/vnd.ms-excel")).header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(a.nombre(),StandardCharsets.UTF_8).build().toString()).body(a.contenido());}}
    @ExceptionHandler(ExcepcionNegocio.class) @ResponseBody public ResponseEntity<ErrorRespuesta> negocio(ExcepcionNegocio e){return ResponseEntity.badRequest().cacheControl(CacheControl.noStore()).body(new ErrorRespuesta(e.getCodigo().name(),e.getMensajePublico(),e.getErrores()));}
    @ExceptionHandler(ExcepcionPersistencia.class) @ResponseBody public ResponseEntity<ErrorRespuesta> persistencia(ExcepcionPersistencia e){return ResponseEntity.status(503).cacheControl(CacheControl.noStore()).body(new ErrorRespuesta(e.getCodigo().name(),e.getMensajePublico(),List.of()));}
    @ExceptionHandler(IOException.class) @ResponseBody public ResponseEntity<ErrorRespuesta> archivo(IOException e){return ResponseEntity.status(500).cacheControl(CacheControl.noStore()).body(new ErrorRespuesta("ARCHIVO","No se pudo generar el archivo. Si la evaluación ya se confirmó, permanece guardada.",List.of()));}
}
