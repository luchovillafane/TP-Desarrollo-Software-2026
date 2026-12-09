package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class VerificarEntidades {
    static int pruebas;
    static BigDecimal bd(String v){return new BigDecimal(v);}
    static void ok(String n, boolean v){if(!v)throw new AssertionError(n); pruebas++; System.out.println("OK: "+n);}
    static void rechazo(String n, Runnable r, Class<? extends RuntimeException> tipo){try{r.run();}catch(RuntimeException e){if(!tipo.isInstance(e))throw e;ok(n,true);return;}throw new AssertionError(n);}
    static final OffsetDateTime ahora=OffsetDateTime.parse("2026-11-25T12:00:00Z");
    public static void main(String[] args){
        var comp=new Competencia(1,"C1","Comunicacion",null,TipoCompetencia.TECNICA,false);
        var comp2=new Competencia(2,"C2","Analisis",null,TipoCompetencia.TECNICA,false);
        var factor=new Factor(1,"F1","Escucha",null,1,false,comp);
        var op=new OpcionRespuesta(1,"Escala",null,false);
        var i1=new ItemOpcionRespuesta(1,1,"No",op); var i2=new ItemOpcionRespuesta(2,2,"Si",op);
        op.cargarItems(List.of(i2,i1));
        ok("Items ordenados",op.obtenerItems().equals(List.of(i1,i2)) && op.validarOrdenConsecutivo());
        var p=new Pregunta("Nombre","Texto",null,factor,op);
        ok("Alta incompleta no valida",!p.validarPonderaciones());
        p.agregarPonderacion(i1,bd("0"));
        ok("Falta item",!p.validarPonderaciones());
        p.agregarPonderacion(i2,bd("10.0000"));
        ok("Suma exacta 10 y peso cero",p.validarPonderaciones());
        rechazo("Item repetido",()->p.agregarPonderacion(i1,bd("0")),IllegalArgumentException.class);
        var op2=new OpcionRespuesta(2,"Otra",null,false); var i3=new ItemOpcionRespuesta(3,1,"No",op2); var i4=new ItemOpcionRespuesta(4,2,"Si",op2); op2.cargarItems(List.of(i3,i4));
        rechazo("Item de otra opcion",()->p.agregarPonderacion(i3,bd("0")),IllegalArgumentException.class);
        p.limpiarPonderaciones();
        rechazo("Peso negativo",()->p.agregarPonderacion(i1,bd("-1")),IllegalArgumentException.class);
        rechazo("Escala superior a 4",()->p.agregarPonderacion(i1,bd("1.00001")),IllegalArgumentException.class);
        p.agregarPonderacion(i1,bd("3")); p.agregarPonderacion(i2,bd("6")); ok("Suma 9",!p.validarPonderaciones());
        p.limpiarPonderaciones();p.agregarPonderacion(i1,bd("4"));p.agregarPonderacion(i2,bd("7"));ok("Suma 11",!p.validarPonderaciones());
        p.cambiarOpcionRespuesta(op2);ok("Cambio de opcion limpia pesos",p.getPonderaciones().isEmpty());
        p.agregarPonderacion(i3,bd("4.1234"));p.agregarPonderacion(i4,bd("5.8766"));ok("Cuatro decimales exactos",p.validarPonderaciones());
        rechazo("Nombre vacio",()->p.modificarDatos("  ","X",null),IllegalArgumentException.class);
        ok("Modificacion invalida no altera nombre",p.getNombre().equals("Nombre"));
        p.modificarDatos("Nuevo","😀".repeat(2000),null); ok("2000 caracteres Unicode",p.getEnunciado().codePointCount(0,p.getEnunciado().length())==2000);
        rechazo("2001 caracteres Unicode",()->p.modificarDatos("Nuevo","😀".repeat(2001),null),IllegalArgumentException.class);
        p.asignarId(42); rechazo("Identificador inmutable tras asignacion",()->p.asignarId(43),IllegalStateException.class);
        p.eliminarLogicamente();ok("Baja conserva ponderaciones",p.isEliminado()&&p.getPonderaciones().size()==2&&p.getFactor()==factor);
        rechazo("Coleccion no cargada no se confunde con vacia",factor::getPreguntas,IllegalStateException.class);
        factor.cargarPreguntas(List.of(p,new Pregunta(43,"A","AA",null,false,factor,op),new Pregunta(44,"B","BB",null,false,factor,op)));
        comp.cargarFactores(List.of(factor));ok("Minimo dos preguntas vigentes",factor.tieneMinimoPreguntas()&&comp.tieneFactoresEvaluables());
        var empresa=new Empresa(1,"Demo",true);var puesto=new Puesto(1,"P1","Analista",null,false,empresa);
        puesto.cargarRequisitos(List.of());puesto.agregarCompetencia(comp,bd("6"));puesto.agregarCompetencia(comp2,bd("5"));
        rechazo("Requisito duplicado",()->puesto.agregarCompetencia(comp,bd("7")),IllegalArgumentException.class);
        var eval=new ProcesoEvaluacion(1,ahora,"Demo",ahora,null,EstadoProcesoEvaluacion.EN_CURSO,null,puesto);
        List<FilaOrdenMerito> filas=new ArrayList<>(); String[][] pts={{"9","9"},{"8","7"},{"7","8"},{"6","6"},{"9","4"}};
        for(int j=0;j<6;j++){
            var c=new Candidato(j+1,"D"+j,"Apellido","Nombre",TipoDocumento.DNI,"100"+j,null,null,null,null,null,false);
            var q=new Cuestionario(j+1,"hash-demo",j==5?EstadoCuestionario.CANCELADO:EstadoCuestionario.COMPLETO,ahora,ahora,j==5?null:ahora.plusHours(1),ahora,3,4,eval,c);
            q.cargarAccesos(List.of(new AccesoCuestionario(1,ahora,null,q),new AccesoCuestionario(2,ahora.plusMinutes(2),null,q)));
            if(j==0)ok("Accesos derivados",q.getCantidadAccesos()==2&&q.getFechaUltimoAcceso().equals(ahora.plusMinutes(2)));
            var resultados=j==5?List.<ResultadoCompetencia>of():List.of(new ResultadoCompetencia(j*2+1,bd("6"),bd(pts[j][0]),q,comp),new ResultadoCompetencia(j*2+2,bd("5"),bd(pts[j][1]),q,comp2));
            filas.add(new FilaOrdenMerito(q,resultados));
        }
        Collections.reverse(filas);var orden=new OrdenMerito(puesto,ahora,"Orden demo",filas);orden.agruparPorEstado();orden.ordenarCandidatos();
        ok("Posiciones 1,2,2,4",orden.getAprobados().stream().map(FilaOrdenMerito::getPosicion).toList().equals(List.of(1,2,2,4)));
        ok("No aprobado con promedio 6.50 sin posicion",orden.getNoAprobados().size()==1&&orden.getNoAprobados().getFirst().getPuntajeTotal().compareTo(bd("6.5"))==0&&orden.getNoAprobados().getFirst().getPosicion()==null);
        ok("Cancelado conserva estado y sin puntaje",orden.getSinCompletar().getFirst().getEstadoCuestionario()==EstadoCuestionario.CANCELADO&&orden.getSinCompletar().getFirst().getPuntajeTotal()==null&&orden.getSinCompletar().getFirst().getPosicion()==null);
        var primera=orden.getAprobados().getFirst(); var qPrimera=primera.getCuestionario();
        rechazo("No emitir reporte con competencia faltante",()->new OrdenMerito(puesto,ahora,"Invalido",List.of(new FilaOrdenMerito(qPrimera,List.of(primera.getResultados().getFirst())))),IllegalArgumentException.class);
        rechazo("No emitir reporte con minimo historico distinto",()->new OrdenMerito(puesto,ahora,"Invalido",List.of(new FilaOrdenMerito(qPrimera,List.of(new ResultadoCompetencia(90,bd("5"),bd("9"),qPrimera,comp),primera.getResultados().get(1))))),IllegalArgumentException.class);
        var r=orden.getNoAprobados().getFirst().getResultados().get(1);ok("Diferencia y aprobacion derivados",r.calcularDiferencia().compareTo(bd("-1"))==0&&!r.determinarAprobacion());
        var imp=new ImportacionCandidatos(1,ahora,"demo.csv");imp.cargarDetalles(List.of(new DetalleImportacionCandidato(1,1,ResultadoImportacion.RECHAZADO,"Demo",imp,null)));ok("Conteos derivados",imp.getCantidadRechazados()==1&&imp.getCantidadCreados()==0&&imp.getCantidadEliminados()==0&&imp.getCantidadActualizados()==0);
        var consultor=new Consultor(1,"demo","Apellido","Nombre",null,true);var sesion=new Sesion(1,ahora,null,true,consultor);sesion.cerrar(ahora.plusMinutes(1));ok("Cierre de sesion",!sesion.isActiva()&&sesion.getFechaHoraFin().equals(ahora.plusMinutes(1)));
        System.out.println("ENTIDADES OK: "+pruebas+" comprobaciones");
    }
}
