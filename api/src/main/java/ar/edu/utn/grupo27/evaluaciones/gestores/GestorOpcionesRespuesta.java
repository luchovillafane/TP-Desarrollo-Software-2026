package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.dao.OpcionRespuestaDAO;
import ar.edu.utn.grupo27.evaluaciones.dto.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import java.util.*;
import org.springframework.stereotype.Service;

/** CU029: alta transaccional. CU024: consulta del catálogo vigente. */
@Service
public class GestorOpcionesRespuesta {
    private final OpcionRespuestaDAO opciones;
    private final EjecutorTransaccional tx;

    public GestorOpcionesRespuesta(OpcionRespuestaDAO opciones, EjecutorTransaccional tx) {
        this.opciones = opciones;
        this.tx = tx;
    }

    public OpcionRespuestaDetalleDTO crear(OpcionRespuestaAltaDTO datos) {
        var errores = new ArrayList<ErrorCampo>();
        String nombre = validar(datos == null ? null : datos.nombre(), "nombre", 150, errores);
        String descripcion = validar(datos == null ? null : datos.descripcion(), "descripcion", 0, errores);
        var items = datos == null || datos.items() == null ? List.<OpcionRespuestaAltaDTO.Item>of() : datos.items();
        if (items.size() < 2) errores.add(new ErrorCampo("items", "Debe indicar al menos dos ítems."));
        var ordenes = new HashSet<Integer>();
        var descripciones = new HashSet<String>();
        var normalizados = new ArrayList<OpcionRespuestaAltaDTO.Item>();
        for (int i = 0; i < items.size(); i++) {
            var item = items.get(i);
            String campo = "items[" + i + "]";
            Integer orden = item == null ? null : item.ordenVisualizacion();
            String texto = validar(item == null ? null : item.descripcion(), campo + ".descripcion", 0, errores);
            if (orden == null || orden <= 0) {
                errores.add(new ErrorCampo(campo + ".ordenVisualizacion", "El orden debe ser un entero positivo."));
            } else if (!ordenes.add(orden) || orden > items.size()) {
                errores.add(new ErrorCampo(campo + ".ordenVisualizacion", "Los órdenes deben ser consecutivos desde 1 y no repetirse."));
            }
            if (!texto.isBlank() && !descripciones.add(texto))
                errores.add(new ErrorCampo(campo + ".descripcion", "La descripción está repetida."));
            normalizados.add(new OpcionRespuestaAltaDTO.Item(orden, texto));
        }
        if (!errores.isEmpty()) throw new ExcepcionNegocio(CodigoError.VALIDACION, errores);
        return tx.escribir(() -> {
            if (opciones.listarActivas().stream().anyMatch(o -> normalizar(o.getNombre()).equals(nombre)))
                throw new ExcepcionNegocio(CodigoError.DUPLICADO, List.of(new ErrorCampo("nombre", "El nombre ya existe.")));
            var opcion = new OpcionRespuesta(0, nombre, descripcion, false);
            opcion.cargarItems(normalizados.stream().map(i -> new ItemOpcionRespuesta(0,
                    i.ordenVisualizacion(), i.descripcion(), opcion)).toList());
            opciones.guardar(opcion);
            return detalle(opcion);
        });
    }

    public List<OpcionRespuestaGestionDTO> buscar(String nombre) {
        String filtro = nombre == null ? "" : nombre.strip();
        if (filtro.indexOf(0) >= 0) throw new ExcepcionNegocio(CodigoError.VALIDACION,
                List.of(new ErrorCampo("nombre", "El filtro contiene caracteres inválidos.")));
        return tx.leerReporte(() -> (filtro.isBlank() ? opciones.listarActivas() : opciones.buscarPorNombre(filtro))
                .stream().map(o -> new OpcionRespuestaGestionDTO(o.getIdOpcionRespuesta(), o.getNombre(), o.getDescripcion())).toList());
    }

    public OpcionRespuestaDetalleDTO obtener(int id) {
        if (id <= 0) throw new ExcepcionNegocio(CodigoError.VALIDACION,
                List.of(new ErrorCampo("idOpcionRespuesta", "El identificador debe ser positivo.")));
        return tx.leerReporte(() -> {
            var opcion = opciones.buscarPorId(id);
            if (opcion == null || opcion.isEliminado()) throw new ExcepcionNegocio(CodigoError.NO_ENCONTRADO);
            return detalle(opcion);
        });
    }

    private static OpcionRespuestaDetalleDTO detalle(OpcionRespuesta opcion) {
        return new OpcionRespuestaDetalleDTO(opcion.getIdOpcionRespuesta(), opcion.getNombre(), opcion.getDescripcion(),
                opcion.obtenerItems().stream().map(i -> new ItemRespuestaDTO(i.getIdItem(), i.getDescripcion(), i.getOrdenVisualizacion())).toList());
    }

    private static String normalizar(String valor) {
        return valor == null ? "" : valor.strip().toUpperCase(Locale.ROOT);
    }

    private static String validar(String valor, String campo, int maximo, List<ErrorCampo> errores) {
        String texto = normalizar(valor);
        if (texto.isBlank()) errores.add(new ErrorCampo(campo, "El campo es obligatorio."));
        else if (texto.indexOf(0) >= 0) errores.add(new ErrorCampo(campo, "El campo contiene caracteres inválidos."));
        else if (maximo > 0 && texto.codePointCount(0, texto.length()) > maximo)
            errores.add(new ErrorCampo(campo, "La longitud máxima es " + maximo + " caracteres."));
        return texto;
    }
}
