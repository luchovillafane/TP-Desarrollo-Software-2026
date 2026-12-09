package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.dto.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;
import java.lang.reflect.*;

public class VerificarDTO {
    static int clases, atributos, escenarios;
    static void check(boolean ok, String msg) { if (!ok) throw new AssertionError(msg); }
    static String tipo(Type t) { return t.getTypeName().replace("java.lang.", "").replace("java.math.", "").replace("java.time.", "").replace("java.util.", "").replace("ar.edu.utn.grupo27.evaluaciones.dto.", "").replace("ar.edu.utn.grupo27.evaluaciones.enumeraciones.", ""); }
    static Object valor(Class<?> t) {
        if(t==int.class || t==Integer.class) return 17;
        if(t==boolean.class) return true;
        if(t==String.class) return "Prueba ñ";
        if(t==BigDecimal.class) return new BigDecimal("7.5000");
        if(t==LocalDate.class) return LocalDate.of(2000,1,1);
        if(t==OffsetDateTime.class) return OffsetDateTime.parse("2026-11-25T12:00:00Z");
        if(t==List.class) return new ArrayList<>();
        if(t.isEnum()) return t.getEnumConstants()[0];
        throw new AssertionError(t);
    }
    static void verificar(Class<?> c, String... esperado) throws Exception {
        check(c.getDeclaredFields().length==esperado.length,c.getName()+" cantidad de campos");
        var bean=c.getConstructor().newInstance();
        Class<?>[] tipos=new Class<?>[esperado.length]; Object[] valores=new Object[esperado.length]; Method[] getters=new Method[esperado.length];
        for(int i=0;i<esperado.length;i++){
            String[] p=esperado[i].split(":",2); Field f=c.getDeclaredField(p[0]);
            check(Modifier.isPrivate(f.getModifiers())&&!Modifier.isStatic(f.getModifiers()),p[0]);
            check(tipo(f.getGenericType()).equals(p[1]),c.getSimpleName()+"."+p[0]+" tipo "+tipo(f.getGenericType()));
            tipos[i]=f.getType(); valores[i]=valor(tipos[i]);
            String cap=Character.toUpperCase(p[0].charAt(0))+p[0].substring(1);
            getters[i]=c.getMethod((tipos[i]==boolean.class?"is":"get")+cap);
            check(getters[i].getGenericReturnType().equals(f.getGenericType()),p[0]+" getter");
            var setter=c.getMethod("set"+cap,tipos[i]);
            check(setter.getGenericParameterTypes()[0].equals(f.getGenericType())&&setter.getReturnType()==void.class,p[0]+" setter");
            setter.invoke(bean,valores[i]); check(Objects.equals(getters[i].invoke(bean),valores[i]),p[0]+" ida y vuelta"); atributos++;
        }
        Object completo=c.getConstructor(tipos).newInstance(valores);
        for(int i=0;i<getters.length;i++) check(Objects.equals(getters[i].invoke(completo),valores[i]),esperado[i]+" constructor");
        clases++;
    }
    static void escenario(boolean ok,String msg){check(ok,msg);escenarios++;System.out.println("OK: "+msg);}
    public static void main(String[] args) throws Exception {
        verificar(CandidatoGestionDTO.class, "nroCandidato:String", "apellido:String", "nombre:String", "tipoDocumento:TipoDocumento", "nroDocumento:String", "fechaNacimiento:LocalDate", "genero:Genero", "nacionalidad:String", "email:String", "escolaridad:String");
        verificar(CandidatoEvaluacionDTO.class, "nroCandidato:String", "apellido:String", "nombre:String", "tipoDocumento:TipoDocumento", "nroDocumento:String", "claveAcceso:String");
        verificar(CandidatoCuestionarioDTO.class, "nroCandidato:String", "apellido:String", "nombre:String", "tipoDocumento:TipoDocumento", "nroDocumento:String", "claveAcceso:String", "estadoCuestionario:EstadoCuestionario");
        verificar(PuestoGestionDTO.class, "codigo:String", "nombre:String", "descripcion:String", "empresa:String");
        verificar(RequisitoCompetenciaDTO.class, "codigoCompetencia:String", "nombreCompetencia:String", "tipo:TipoCompetencia", "puntajeMinimo:BigDecimal");
        verificar(PuestoEvaluacionDTO.class, "codigoPuesto:String", "nombrePuesto:String", "empresa:String", "requisitos:List<RequisitoCompetenciaDTO>", "competenciasNoEvaluables:List<String>");
        verificar(CompetenciaGestionDTO.class, "codigo:String", "nombre:String", "descripcion:String", "tipo:TipoCompetencia");
        verificar(FactorGestionDTO.class, "codigo:String", "nombre:String", "descripcion:String", "nroOrden:int", "competencia:String");
        verificar(PreguntaGestionDTO.class, "idPregunta:int", "nombre:String", "enunciado:String", "descripcion:String", "competencia:String", "factor:String");
        verificar(OpcionRespuestaGestionDTO.class, "idOpcionRespuesta:int", "nombre:String", "descripcion:String");
        verificar(PreguntaAltaDTO.class, "codigoCompetencia:String", "codigoFactor:String", "nombre:String", "enunciado:String", "descripcion:String", "idOpcionRespuesta:int", "ponderaciones:List<ItemPonderacionDTO>");
        verificar(PreguntaModificacionDTO.class, "idPregunta:int", "codigoCompetencia:String", "codigoFactor:String", "nombre:String", "enunciado:String", "descripcion:String", "idOpcionRespuesta:int", "ponderaciones:List<ItemPonderacionDTO>");
        verificar(ItemPonderacionDTO.class, "idItem:int", "ordenVisualizacion:int", "descripcion:String", "ponderacion:BigDecimal");
        verificar(CuestionarioCandidatoDTO.class, "idCuestionario:int", "estado:EstadoCuestionario", "numeroBloqueActual:int", "cantidadPreguntasPorBloque:int", "fechaUltimoAcceso:OffsetDateTime");
        verificar(PreguntaCuestionarioDTO.class, "idPreguntaCuestionario:int", "enunciado:String", "ordenGlobal:int", "ordenEnBloque:int", "respondida:boolean", "opciones:List<ItemRespuestaDTO>", "idItemSeleccionado:Integer");
        verificar(ItemRespuestaDTO.class, "idItem:int", "descripcion:String", "ordenVisualizacion:int");
        verificar(RespuestaSeleccionadaDTO.class, "idPreguntaCuestionario:int", "idItem:int");
        verificar(ReporteComparativoDTO.class, "puesto:String", "empresa:String", "candidato:String", "documento:String", "resultadoGeneral:String");
        verificar(ResultadoCompetenciaDTO.class, "competencia:String", "puntajeRequerido:BigDecimal", "puntajeObtenido:BigDecimal", "diferencia:BigDecimal", "aprobado:boolean");
        verificar(FilaOrdenMeritoDTO.class, "posicion:Integer", "apellidoNombre:String", "documento:String", "tipoDocumento:TipoDocumento", "nroDocumento:String", "puntajeTotal:BigDecimal", "estado:EstadoCandidatoOrdenMerito", "estadoCuestionario:EstadoCuestionario", "fechaInicio:OffsetDateTime", "fechaFinalizacion:OffsetDateTime", "ultimoAcceso:OffsetDateTime", "cantidadAccesos:int", "idCuestionario:int", "idProcesoEvaluacion:int", "nombreEvaluacion:String");
        verificar(OrdenMeritoDTO.class, "puesto:String", "empresa:String", "fechaHoraEmision:OffsetDateTime", "emitidoPor:String", "cantidadAprobados:int", "cantidadNoAprobados:int", "cantidadSinCompletar:int", "aprobados:List<FilaOrdenMeritoDTO>", "noAprobados:List<FilaOrdenMeritoDTO>", "sinCompletar:List<FilaOrdenMeritoDTO>", "advertencias:List<String>");
        verificar(PuestoOrdenMeritoDTO.class, "idPuesto:int", "codigo:String", "nombre:String", "empresa:String", "cantidadCandidatos:int", "evaluacionesCompletas:int");
        verificar(EvaluacionOrdenMeritoDTO.class, "idProcesoEvaluacion:int", "nombreEvaluacion:String", "fechaInicio:OffsetDateTime", "fechaCierre:OffsetDateTime", "cantidadCandidatos:int");
        verificar(ExportacionResultadoDTO.class, "nroCandidato:String", "apellido:String", "nombre:String", "tipoDocumento:TipoDocumento", "nroDocumento:String", "codigoCompetencia:String", "resultado:BigDecimal", "nombrePuesto:String", "codigoPuesto:String", "fechaFinalizacion:OffsetDateTime");
        var item=new ItemPonderacionDTO(1,1,"Nunca",null);
        var lista=new ArrayList<ItemPonderacionDTO>(); lista.add(item);
        var alta=new PreguntaAltaDTO("C01","F01","Nombre","Enunciado",null,1,lista);
        lista.clear(); escenario(alta.getPonderaciones().size()==1,"Copia de estructura de lista en alta");
        escenario(alta.getPonderaciones().get(0).getPonderacion()==null,"Peso ausente conservado para validacion del gestor");
        try { alta.getPonderaciones().clear(); throw new AssertionError("Lista modificable"); } catch(UnsupportedOperationException e) { escenario(true,"Lista protegida contra cambios estructurales"); }
        alta.setPonderaciones(null); escenario(alta.getPonderaciones()==null,"Lista ausente diferenciada de lista vacia");
        alta.setPonderaciones(List.of()); escenario(alta.getPonderaciones().isEmpty(),"Lista vacia conservada");
        var invalida=new ArrayList<ItemPonderacionDTO>(); invalida.add(null); alta.setPonderaciones(invalida);
        escenario(alta.getPonderaciones().get(0)==null,"Item nulo transportado para rechazo posterior");
        var fila=new FilaOrdenMeritoDTO(); fila.setEstado(EstadoCandidatoOrdenMerito.SIN_COMPLETAR); fila.setEstadoCuestionario(EstadoCuestionario.CANCELADO);
        escenario(fila.getPosicion()==null&&fila.getPuntajeTotal()==null,"Posicion y puntaje ausentes no se convierten en cero");
        fila.setPuntajeTotal(new BigDecimal("0.0000")); escenario(fila.getPuntajeTotal().compareTo(BigDecimal.ZERO)==0,"Cero distinguible de ausencia");
        var pc=new PreguntaCuestionarioDTO(); escenario(pc.getIdItemSeleccionado()==null,"Respuesta no seleccionada se conserva nula");
        var reporte=new OrdenMeritoDTO(); reporte.setSinCompletar(List.of(fila));
        escenario(reporte.getSinCompletar().get(0)==fila,"DTO de reporte contiene filas DTO, no entidades");
        escenario(reporte.getAdvertencias().isEmpty(),"Advertencias vacias por defecto");
        var avisos=new ArrayList<String>(List.of("Modelos diferentes"));
        reporte.setAdvertencias(avisos); avisos.clear();
        escenario(reporte.getAdvertencias().equals(List.of("Modelos diferentes")),"Copia defensiva de advertencias");
        try { reporte.getAdvertencias().clear(); throw new AssertionError("Advertencias modificables"); }
        catch(UnsupportedOperationException e) { escenario(true,"Advertencias inmutables"); }
        var anterior=new OrdenMeritoDTO("P","E",OffsetDateTime.now(),"C",0,0,0,List.of(),List.of(),List.of());
        escenario(anterior.getAdvertencias().isEmpty(),"Constructor anterior compatible");
        var ce=new CandidatoEvaluacionDTO(); ce.setClaveAcceso("secreto-de-prueba"); escenario(!ce.toString().contains("secreto-de-prueba"),"Sin toString que exponga la clave de acceso");
        escenario(new PreguntaAltaDTO().getIdOpcionRespuesta()==0,"Identificador primitivo ausente queda en cero para rechazo del gestor");
        System.out.printf("DTO: %d; atributos: %d; escenarios adicionales: %d; TODO OK%n",clases,atributos,escenarios);
    }
}
