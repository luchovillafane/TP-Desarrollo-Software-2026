package ar.edu.utn.grupo27.evaluaciones.controladores;

import ar.edu.utn.grupo27.evaluaciones.entidades.ResultadoGeneracionIA;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorGeneracionPreguntas;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioGenAI;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/preguntas/ia")
public class GeneracionPreguntasController {
    private static final String PENDIENTE="g27.ia.pendiente";
    private final GestorGeneracionPreguntas gestor;
    public GeneracionPreguntasController(GestorGeneracionPreguntas gestor){this.gestor=gestor;}
    public record Solicitud(String codigoCompetencia,String codigoFactor) {}
    public record Respuesta(int idResultado,String codigoCompetencia,String codigoFactor,String nombre,String enunciado,String descripcion,int idOpcionRespuesta,boolean simulada) {}
    @PostMapping(produces=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Respuesta> generar(@RequestBody Solicitud s,HttpSession sesion){
        sesion.removeAttribute(PENDIENTE);
        var g=gestor.generar(s==null?null:s.codigoCompetencia(),s==null?null:s.codigoFactor());
        var p=g.propuesta(); sesion.setAttribute(PENDIENTE,g.resultado());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new Respuesta(g.resultado().getIdResultado(),g.codigoCompetencia(),g.codigoFactor(),p.nombre(),p.enunciado(),p.descripcion(),p.idOpcionRespuesta(),g.simulada()));
    }
    @PostMapping("/{id}/aceptar")
    public ResponseEntity<Void> aceptar(@PathVariable("id") int id,HttpSession sesion){
        // El resultado pertenece a esta sesión; no se acepta un ID arbitrario enviado por el navegador.
        if(!(sesion.getAttribute(PENDIENTE) instanceof ResultadoGeneracionIA r) || r.getIdResultado()!=id)throw new ExcepcionNegocio(CodigoError.NO_ENCONTRADO);
        gestor.aceptar(r);sesion.removeAttribute(PENDIENTE);
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }
    @ExceptionHandler(ServicioGenAI.FalloIA.class)
    public ResponseEntity<PreguntasController.ErrorRespuesta> ia(){return ResponseEntity.status(503).cacheControl(CacheControl.noStore()).body(new PreguntasController.ErrorRespuesta("IA_NO_DISPONIBLE",ServicioGenAI.ERROR,List.of()));}
    @ExceptionHandler(ExcepcionNegocio.class)
    public ResponseEntity<PreguntasController.ErrorRespuesta> negocio(ExcepcionNegocio e){return ResponseEntity.status(e.getCodigo()==CodigoError.NO_ENCONTRADO?404:400).cacheControl(CacheControl.noStore()).body(new PreguntasController.ErrorRespuesta(e.getCodigo().name(),e.getMensajePublico(),e.getErrores()));}
    @ExceptionHandler(ExcepcionPersistencia.class)
    public ResponseEntity<PreguntasController.ErrorRespuesta> persistencia(ExcepcionPersistencia e){return ResponseEntity.status(503).cacheControl(CacheControl.noStore()).body(new PreguntasController.ErrorRespuesta(e.getCodigo().name(),e.getMensajePublico(),List.of()));}
}
