package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.dto.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import org.springframework.stereotype.Service;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioAuditoria;
import java.util.*;
import java.math.BigDecimal;

/** CU020, CU021, CU022 y CU023. */
@Service
public class GestorPreguntas {
    private final PreguntaDAO preguntas;
    private final CompetenciaDAO competencias;
    private final FactorDAO factores;
    private final EjecutorTransaccional tx;
    private final OpcionRespuestaDAO opciones;
    private final ServicioAuditoria auditoria;

    public GestorPreguntas(PreguntaDAO preguntas, CompetenciaDAO competencias,
                           FactorDAO factores, EjecutorTransaccional tx, OpcionRespuestaDAO opciones, ServicioAuditoria auditoria) {
        this.preguntas = Objects.requireNonNull(preguntas);
        this.competencias = Objects.requireNonNull(competencias);
        this.factores = Objects.requireNonNull(factores);
        this.tx = Objects.requireNonNull(tx);
        this.opciones = Objects.requireNonNull(opciones);
        this.auditoria = Objects.requireNonNull(auditoria);
    }

    public List<PreguntaGestionDTO> buscar(String competencia, String factor, String nombrePregunta) {
        String c = normalizar(competencia), f = normalizar(factor), n = normalizar(nombrePregunta);
        var errores = new ArrayList<ErrorCampo>();
        if (c.isEmpty() && f.isEmpty() && n.isEmpty()) {
            errores.add(new ErrorCampo("criterios", "Debe ingresar al menos un criterio de búsqueda"));
        }
        longitud(c, "competencia", 150, errores);
        longitud(f, "factor", 150, errores);
        longitud(n, "nombrePregunta", 100, errores);
        if (!errores.isEmpty()) throw new ExcepcionNegocio(CodigoError.VALIDACION, errores);
        return tx.leerReporte(() -> preguntas.buscar(c, f, n).stream()
                .filter(p -> !p.isEliminado())
                .map(GestorPreguntas::mapearPregunta).toList());
    }

    public List<CompetenciaGestionDTO> listarCompetencias() {
        return tx.leerReporte(() -> competencias.listarActivas().stream()
                .map(c -> new CompetenciaGestionDTO(c.getCodigo(), c.getNombre(), c.getDescripcion(), c.getTipo()))
                .toList());
    }

    /** Sin código devuelve los factores vigentes de todas las competencias. */
    public List<FactorGestionDTO> listarFactores(String codigoCompetencia) {
        String codigo = normalizar(codigoCompetencia);
        if (codigo.codePointCount(0, codigo.length()) > 50)
            throw new ExcepcionNegocio(CodigoError.VALIDACION,
                List.of(new ErrorCampo("codigoCompetencia", "Código demasiado largo.")));
        return tx.leerReporte(() -> {
            List<Factor> lista;
            if (codigo.isEmpty()) lista = factores.buscar("", "");
            else {
                Competencia c = competencias.buscarPorCodigo(codigo);
                if (c == null || c.isEliminado()) throw new ExcepcionNegocio(CodigoError.NO_ENCONTRADO);
                lista = factores.buscarPorCompetencia(c);
            }
            return lista.stream().map(f -> new FactorGestionDTO(f.getCodigo(), f.getNombre(),
                f.getDescripcion(), f.getNroOrden(), f.getCompetencia().getNombre())).toList();
        });
    }

    public List<OpcionRespuestaGestionDTO> listarOpcionesRespuesta() {
        return tx.leerReporte(() -> opciones.listarActivas().stream().filter(o -> !o.isEliminado())
            .map(o -> new OpcionRespuestaGestionDTO(o.getIdOpcionRespuesta(), o.getNombre(), o.getDescripcion())).toList());
    }
    public List<ItemPonderacionDTO> obtenerItemsOpcionRespuesta(int idOpcionRespuesta) {
        return tx.leerReporte(() -> opcionVigente(idOpcionRespuesta).obtenerItems().stream()
            .map(i -> new ItemPonderacionDTO(i.getIdItem(), i.getOrdenVisualizacion(), i.getDescripcion(), null)).toList());
    }
    private OpcionRespuesta opcionVigente(int id) {
        OpcionRespuesta o = id > 0 ? opciones.buscarPorId(id) : null;
        if (o == null || o.isEliminado()) throw fallo("idOpcionRespuesta", "La opción de respuesta no está disponible.");
        return o;
    }
    public PreguntaGestionDTO crear(PreguntaAltaDTO datos) {
        if (datos == null) throw new ExcepcionNegocio(CodigoError.VALIDACION);
        String c = normalizar(datos.getCodigoCompetencia()), f = normalizar(datos.getCodigoFactor());
        String n = literal(datos.getNombre()), e = literal(datos.getEnunciado()), d = literal(datos.getDescripcion());
        var errores = new ArrayList<ErrorCampo>();
        validarTexto(c, "codigoCompetencia", 50, true, errores);
        validarTexto(f, "codigoFactor", 50, true, errores);
        validarTexto(n, "nombre", 100, true, errores);
        validarTexto(e, "enunciado", 500, true, errores);
        validarTexto(d, "descripcion", 500, false, errores);
        if (datos.getIdOpcionRespuesta() <= 0) errores.add(new ErrorCampo("idOpcionRespuesta", "Seleccione una opción de respuesta."));
        var pesos = validarPesos(datos.getPonderaciones(), errores);
        if (!errores.isEmpty()) throw new ExcepcionNegocio(CodigoError.VALIDACION, errores);
        return tx.escribir(() -> {
            Competencia competencia = competencias.buscarPorCodigo(c);
            Factor factor = factores.buscarPorCodigo(f);
            var relaciones = new ArrayList<ErrorCampo>();
            if (competencia == null || competencia.isEliminado()) relaciones.add(new ErrorCampo("codigoCompetencia", "La competencia no está disponible."));
            if (factor == null || factor.isEliminado()) relaciones.add(new ErrorCampo("codigoFactor", "El factor no está disponible."));
            else if (competencia != null && !competencia.isEliminado() && (factor.getCompetencia().getIdCompetencia() != competencia.getIdCompetencia() || factores.buscarPorCompetencia(competencia).stream().noneMatch(x -> !x.isEliminado() && x.getIdFactor() == factor.getIdFactor()))) relaciones.add(new ErrorCampo("codigoFactor", "El factor no pertenece a la competencia seleccionada."));
            if (!relaciones.isEmpty()) throw new ExcepcionNegocio(CodigoError.VALIDACION, relaciones);
            var duplicados = new ArrayList<ErrorCampo>();
            if (preguntas.existePorNombreEnFactor(factor, n)) duplicados.add(new ErrorCampo("nombre", CodigoError.NOMBRE_DUPLICADO.getMensaje()));
            if (preguntas.existePorEnunciadoEnFactor(factor, e)) duplicados.add(new ErrorCampo("enunciado", CodigoError.ENUNCIADO_DUPLICADO.getMensaje()));
            if (!duplicados.isEmpty()) throw new ExcepcionNegocio(CodigoError.DUPLICADO, duplicados);
            OpcionRespuesta o = opcionVigente(datos.getIdOpcionRespuesta());
            var items = o.obtenerItems();
            if (items.size() < 2 || items.size() != pesos.size() || items.stream().anyMatch(i -> !pesos.containsKey(i.getIdItem()))) throw fallo("ponderaciones", "Debe ingresar exactamente una ponderación por cada ítem de la opción seleccionada.");
            Pregunta p = new Pregunta(n, e, d.isEmpty() ? null : d, factor, o);
            for (var i : items) p.agregarPonderacion(i, pesos.get(i.getIdItem()));
            if (!p.validarPonderaciones()) throw fallo("ponderaciones", CodigoError.PONDERACIONES_INVALIDAS.getMensaje());
            preguntas.guardar(p);
            return mapearPregunta(p);
        }); // el ejecutor confirma antes de devolver el DTO
    }
    public PreguntaModificacionDTO obtenerPregunta(int idPregunta) {
        return tx.leerReporte(() -> {
            Pregunta p = preguntaVigente(idPregunta);
            var pesos = p.getPonderaciones().stream()
                .sorted(Comparator.comparingInt(w -> w.getItem().getOrdenVisualizacion()))
                .map(w -> new ItemPonderacionDTO(w.getItem().getIdItem(), w.getItem().getOrdenVisualizacion(), w.getItem().getDescripcion(), w.getPonderacion())).toList();
            return new PreguntaModificacionDTO(p.getIdPregunta(), p.getFactor().getCompetencia().getCodigo(),
                p.getFactor().getCodigo(), p.getNombre(), p.getEnunciado(), p.getDescripcion(),
                p.getOpcionRespuesta().getIdOpcionRespuesta(), pesos);
        });
    }
    private Pregunta preguntaVigente(int id) {
        Pregunta p = id > 0 ? preguntas.buscarPorId(id) : null;
        if (p == null || p.isEliminado()) throw new ExcepcionNegocio(CodigoError.NO_ENCONTRADO);
        return p;
    }
    public void modificar(PreguntaModificacionDTO datos) {
        if (datos == null) throw new ExcepcionNegocio(CodigoError.VALIDACION);
        String c = normalizar(datos.getCodigoCompetencia()), f = normalizar(datos.getCodigoFactor());
        String n = literal(datos.getNombre()), e = literal(datos.getEnunciado()), d = literal(datos.getDescripcion());
        var errores = new ArrayList<ErrorCampo>();
        if (datos.getIdPregunta() <= 0) errores.add(new ErrorCampo("idPregunta", "Identificador inválido."));
        validarTexto(c, "codigoCompetencia", 50, true, errores);
        validarTexto(f, "codigoFactor", 50, true, errores);
        validarTexto(n, "nombre", 100, true, errores);
        validarTexto(e, "enunciado", 500, true, errores);
        validarTexto(d, "descripcion", 500, false, errores);
        if (datos.getIdOpcionRespuesta() <= 0) errores.add(new ErrorCampo("idOpcionRespuesta", "Seleccione una opción de respuesta."));
        var pesos = validarPesos(datos.getPonderaciones(), errores);
        if (!errores.isEmpty()) throw new ExcepcionNegocio(CodigoError.VALIDACION, errores);
        tx.escribir(() -> {
            Pregunta p = preguntaVigente(datos.getIdPregunta());
            Factor factor = p.getFactor();
            Competencia competencia = factor.getCompetencia();
            var relaciones = new ArrayList<ErrorCampo>();
            if (!competencia.getCodigo().equals(c) || competencia.isEliminado()) relaciones.add(new ErrorCampo("codigoCompetencia", "La competencia no puede modificarse o no está vigente."));
            if (!factor.getCodigo().equals(f) || factor.isEliminado()) relaciones.add(new ErrorCampo("codigoFactor", "El factor no puede modificarse o no está vigente."));
            if (!relaciones.isEmpty()) throw new ExcepcionNegocio(CodigoError.VALIDACION, relaciones);
            var duplicados = new ArrayList<ErrorCampo>();
            if (preguntas.existeOtroPorNombreEnFactor(factor, n, p.getIdPregunta())) duplicados.add(new ErrorCampo("nombre", CodigoError.NOMBRE_DUPLICADO.getMensaje()));
            if (preguntas.existeOtroPorEnunciadoEnFactor(factor, e, p.getIdPregunta())) duplicados.add(new ErrorCampo("enunciado", CodigoError.ENUNCIADO_DUPLICADO.getMensaje()));
            if (!duplicados.isEmpty()) throw new ExcepcionNegocio(CodigoError.DUPLICADO, duplicados);
            OpcionRespuesta o = opcionVigente(datos.getIdOpcionRespuesta());
            var items = o.obtenerItems();
            if (items.size() < 2 || items.size() != pesos.size() || items.stream().anyMatch(i -> !pesos.containsKey(i.getIdItem()))) throw fallo("ponderaciones", "Debe ingresar exactamente una ponderación por cada ítem de la opción seleccionada.");
            p.modificarDatos(n, e, d.isEmpty() ? null : d);
            p.cambiarOpcionRespuesta(o);
            p.limpiarPonderaciones();
            for (var i : items) p.agregarPonderacion(i, pesos.get(i.getIdItem()));
            if (!p.validarPonderaciones()) throw fallo("ponderaciones", CodigoError.PONDERACIONES_INVALIDAS.getMensaje());
            preguntas.actualizar(p);
            return null;
        });
    }
    /** La baja y su auditoría comparten la misma transacción. */
    public void eliminar(int idPregunta, Consultor consultor) {
        if (consultor == null || consultor.getIdConsultor() <= 0 || !consultor.estaActivo())
            throw new ExcepcionNegocio(CodigoError.VALIDACION);
        tx.escribir(() -> {
            Pregunta p = preguntaVigente(idPregunta);
            preguntas.eliminar(p);
            auditoria.registrarBajaLogica("Pregunta", p.getIdPregunta(), consultor);
            return null;
        });
    }
    private static String literal(String v) { return normalizar(v).toUpperCase(Locale.ROOT); }
    private static void validarTexto(String v, String campo, int max, boolean obligatorio, List<ErrorCampo> errores) {
        if (obligatorio && v.isBlank()) errores.add(new ErrorCampo(campo, "Campo obligatorio."));
        else if (v.indexOf(0) >= 0 || v.codePointCount(0,v.length()) > max) errores.add(new ErrorCampo(campo, "Texto inválido o superior a " + max + " caracteres."));
    }
    private static Map<Integer, BigDecimal> validarPesos(List<ItemPonderacionDTO> items, List<ErrorCampo> errores) {
        var pesos = new HashMap<Integer, BigDecimal>();
        if (items == null || items.isEmpty()) { errores.add(new ErrorCampo("ponderaciones", "Ingrese las ponderaciones de todos los ítems.")); return pesos; }
        boolean invalidos = false;
        for (var i : items) {
            if (i == null || i.getIdItem() <= 0 || i.getPonderacion() == null || i.getPonderacion().signum() < 0 || i.getPonderacion().compareTo(BigDecimal.TEN) > 0 || i.getPonderacion().stripTrailingZeros().scale() > 4 || pesos.putIfAbsent(i.getIdItem(), i.getPonderacion()) != null) invalidos = true;
        }
        if (invalidos) errores.add(new ErrorCampo("ponderaciones", "Hay ítems repetidos o ponderaciones ausentes o inválidas (0 a 10, hasta 4 decimales)."));
        if (pesos.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add).compareTo(BigDecimal.TEN) != 0) errores.add(new ErrorCampo("ponderaciones", "La suma de las ponderaciones debe ser exactamente 10."));
        return pesos;
    }
    private static ExcepcionNegocio fallo(String campo, String mensaje) {
        return new ExcepcionNegocio(CodigoError.VALIDACION, List.of(new ErrorCampo(campo, mensaje)));
    }
    private static String normalizar(String valor) { return valor == null ? "" : valor.strip(); }
    private static void longitud(String v, String campo, int max, List<ErrorCampo> errores) {
        if (v.codePointCount(0, v.length()) > max)
            errores.add(new ErrorCampo(campo, "El criterio no puede superar los " + max + " caracteres."));
    }
    private static PreguntaGestionDTO mapearPregunta(Pregunta p) {
        return new PreguntaGestionDTO(p.getIdPregunta(), p.getNombre(), p.getEnunciado(), p.getDescripcion(),
                p.getFactor().getCompetencia().getNombre(), p.getFactor().getNombre());
    }
}
