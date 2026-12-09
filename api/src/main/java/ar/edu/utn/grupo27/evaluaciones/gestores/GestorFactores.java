package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.dto.FactorAltaDTO;
import ar.edu.utn.grupo27.evaluaciones.entidades.Factor;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import java.util.*;
import org.springframework.stereotype.Service;

/** CU017: alta y consulta de órdenes ocupados. */
@Service
public class GestorFactores {
    private final FactorDAO factores;
    private final CompetenciaDAO competencias;
    private final EjecutorTransaccional tx;

    public GestorFactores(FactorDAO factores, CompetenciaDAO competencias, EjecutorTransaccional tx) {
        this.factores = factores;
        this.competencias = competencias;
        this.tx = tx;
    }

    public FactorAltaDTO crear(FactorAltaDTO datos) {
        var errores = new ArrayList<ErrorCampo>();
        String codigo = validar(datos == null ? null : datos.codigo(), "codigo", 50, errores);
        String nombre = validar(datos == null ? null : datos.nombre(), "nombre", 150, errores);
        String descripcion = validar(datos == null ? null : datos.descripcion(), "descripcion", 0, errores);
        String codigoCompetencia = validar(datos == null ? null : datos.codigoCompetencia(), "codigoCompetencia", 50, errores);
        Integer orden = datos == null ? null : datos.nroOrden();
        if (orden == null || orden <= 0) errores.add(new ErrorCampo("nroOrden", "El orden debe ser un entero positivo."));
        if (!errores.isEmpty()) throw new ExcepcionNegocio(CodigoError.VALIDACION, errores);
        return tx.escribir(() -> {
            var competencia = competencias.buscarPorCodigo(codigoCompetencia);
            if (competencia == null || competencia.isEliminado())
                throw new ExcepcionNegocio(CodigoError.VALIDACION, List.of(new ErrorCampo("codigoCompetencia", "La competencia no está disponible.")));
            var vigentes = factores.buscar("", "");
            var duplicados = new ArrayList<ErrorCampo>();
            if (vigentes.stream().anyMatch(f -> normalizar(f.getCodigo()).equals(codigo)))
                duplicados.add(new ErrorCampo("codigo", "El código ya existe."));
            if (vigentes.stream().anyMatch(f -> normalizar(f.getNombre()).equals(nombre)))
                duplicados.add(new ErrorCampo("nombre", "El nombre ya existe."));
            if (factores.buscarPorCompetencia(competencia).stream().anyMatch(f -> f.getNroOrden() == orden))
                duplicados.add(new ErrorCampo("nroOrden", "El orden ya existe para la competencia seleccionada."));
            if (!duplicados.isEmpty()) throw new ExcepcionNegocio(CodigoError.DUPLICADO, duplicados);
            var factor = new Factor(0, codigo, nombre, descripcion, orden, false, competencia);
            factores.guardar(factor);
            return new FactorAltaDTO(factor.getCodigo(), factor.getNombre(), factor.getDescripcion(),
                    factor.getNroOrden(), competencia.getCodigo());
        });
    }

    public record Ordenes(List<Integer> ocupados, Integer sugerido) {}

    public Ordenes consultarOrdenes(String codigoCompetencia) {
        var errores = new ArrayList<ErrorCampo>();
        String codigo = validar(codigoCompetencia, "codigoCompetencia", 50, errores);
        if (!errores.isEmpty()) throw new ExcepcionNegocio(CodigoError.VALIDACION, errores);
        return tx.leerReporte(() -> {
            var competencia = competencias.buscarPorCodigo(codigo);
            if (competencia == null || competencia.isEliminado()) throw new ExcepcionNegocio(CodigoError.NO_ENCONTRADO);
            var ocupados = factores.buscarPorCompetencia(competencia).stream().map(Factor::getNroOrden).distinct().sorted().toList();
            long siguiente = 1;
            for (int orden : ocupados) {
                if (orden == siguiente) siguiente++;
                else if (orden > siguiente) break;
            }
            return new Ordenes(ocupados, siguiente <= Integer.MAX_VALUE ? (int) siguiente : null);
        });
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
