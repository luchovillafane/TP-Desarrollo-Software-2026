package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.dao.CompetenciaDAO;
import ar.edu.utn.grupo27.evaluaciones.dto.CompetenciaGestionDTO;
import ar.edu.utn.grupo27.evaluaciones.entidades.Competencia;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

/** CU013: alta de competencia. */
@Service
public class GestorCompetencias {
    private final CompetenciaDAO competencias;
    private final EjecutorTransaccional tx;

    public GestorCompetencias(CompetenciaDAO competencias, EjecutorTransaccional tx) {
        this.competencias = competencias;
        this.tx = tx;
    }

    public CompetenciaGestionDTO crear(CompetenciaGestionDTO datos) {
        var errores = new ArrayList<ErrorCampo>();
        String codigo = validar(datos == null ? null : datos.getCodigo(), "codigo", 50, errores);
        String nombre = validar(datos == null ? null : datos.getNombre(), "nombre", 150, errores);
        String descripcion = validar(datos == null ? null : datos.getDescripcion(), "descripcion", 0, errores);
        var tipo = datos == null ? null : datos.getTipo();
        if (tipo == null) errores.add(new ErrorCampo("tipo", "El tipo de competencia es obligatorio."));
        if (!errores.isEmpty()) throw new ExcepcionNegocio(CodigoError.VALIDACION, errores);

        return tx.escribir(() -> {
            var vigentes = competencias.listarActivas();
            var duplicados = new ArrayList<ErrorCampo>();
            if (vigentes.stream().anyMatch(c -> normalizar(c.getCodigo()).equals(codigo)))
                duplicados.add(new ErrorCampo("codigo", "El código ya existe."));
            if (vigentes.stream().anyMatch(c -> normalizar(c.getNombre()).equals(nombre)))
                duplicados.add(new ErrorCampo("nombre", "El nombre ya existe."));
            if (!duplicados.isEmpty()) throw new ExcepcionNegocio(CodigoError.DUPLICADO, duplicados);
            // Los índices únicos también protegen las altas concurrentes y las bajas históricas.
            var competencia = new Competencia(0, codigo, nombre, descripcion, tipo, false);
            competencias.guardar(competencia);
            return new CompetenciaGestionDTO(competencia.getCodigo(), competencia.getNombre(),
                    competencia.getDescripcion(), competencia.getTipo());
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
