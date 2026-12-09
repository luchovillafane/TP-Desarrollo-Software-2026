package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.dto.PuestoAltaDTO;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Service;

/** CU009: alta atomica de puesto, empresa si corresponde y requisitos. */
@Service
public class GestorPuestos {
    private final PuestoDAO puestos;
    private final EmpresaDAO empresas;
    private final CompetenciaDAO competencias;
    private final EjecutorTransaccional tx;

    public GestorPuestos(PuestoDAO puestos, EmpresaDAO empresas, CompetenciaDAO competencias,
                         EjecutorTransaccional tx) {
        this.puestos = puestos;
        this.empresas = empresas;
        this.competencias = competencias;
        this.tx = tx;
    }

    public List<String> listarEmpresas() {
        return tx.leerReporte(() -> empresas.listar().stream().filter(Empresa::isActiva)
            .map(Empresa::getNombre).sorted().toList());
    }

    public PuestoAltaDTO crear(PuestoAltaDTO datos) {
        var errores = new ArrayList<ErrorCampo>();
        String codigo = validar(datos == null ? null : datos.codigo(), "codigo", 50, errores);
        String nombre = validar(datos == null ? null : datos.nombre(), "nombre", 150, errores);
        String descripcion = validar(datos == null ? null : datos.descripcion(), "descripcion", 0, errores);
        String empresa = validar(datos == null ? null : datos.empresa(), "empresa", 150, errores);
        var requisitos = new ArrayList<PuestoAltaDTO.Requisito>();
        var vistos = new HashSet<String>();
        if (datos == null || datos.requisitos() == null || datos.requisitos().isEmpty()) {
            errores.add(new ErrorCampo("requisitos", "Debe indicar al menos una competencia."));
        } else {
            for (int i = 0; i < datos.requisitos().size(); i++) {
                var r = datos.requisitos().get(i);
                String campo = "requisitos[" + i + "]";
                String c = validar(r == null ? null : r.codigoCompetencia(), campo + ".codigoCompetencia", 50, errores);
                var p = r == null ? null : r.puntajeMinimo();
                if (!c.isBlank() && !vistos.add(c))
                    errores.add(new ErrorCampo(campo + ".codigoCompetencia", "La competencia está repetida."));
                if (p == null || p.signum() < 0 || p.compareTo(BigDecimal.TEN) > 0 || p.stripTrailingZeros().scale() > 4)
                    errores.add(new ErrorCampo(campo + ".puntajeMinimo", "Debe ser un valor entre 0 y 10, con hasta 4 decimales."));
                requisitos.add(new PuestoAltaDTO.Requisito(c, p));
            }
        }
        if (!errores.isEmpty()) throw new ExcepcionNegocio(CodigoError.VALIDACION, errores);
        return tx.escribir(() -> {
            var vigentes = puestos.listarActivos();
            var duplicados = new ArrayList<ErrorCampo>();
            if (vigentes.stream().anyMatch(p -> normalizar(p.getCodigo()).equals(codigo)))
                duplicados.add(new ErrorCampo("codigo", "El código ya existe."));
            if (vigentes.stream().anyMatch(p -> normalizar(p.getNombre()).equals(nombre)))
                duplicados.add(new ErrorCampo("nombre", "El nombre ya existe."));
            if (!duplicados.isEmpty()) throw new ExcepcionNegocio(CodigoError.DUPLICADO, duplicados);

            var e = empresas.buscarPorNombre(empresa);
            var invalidos = new ArrayList<ErrorCampo>();
            if (e != null && !e.isActiva()) invalidos.add(new ErrorCampo("empresa", "La empresa no está activa."));
            var seleccionadas = new ArrayList<Competencia>();
            var ids = new HashSet<Integer>();
            for (int i = 0; i < requisitos.size(); i++) {
                var c = competencias.buscarPorCodigo(requisitos.get(i).codigoCompetencia());
                if (c == null || c.isEliminado())
                    invalidos.add(new ErrorCampo("requisitos[" + i + "].codigoCompetencia", "La competencia no está disponible."));
                else if (!ids.add(c.getIdCompetencia()))
                    invalidos.add(new ErrorCampo("requisitos[" + i + "].codigoCompetencia", "La competencia está repetida."));
                seleccionadas.add(c);
            }
            if (!invalidos.isEmpty()) throw new ExcepcionNegocio(CodigoError.VALIDACION, invalidos);
            if (e == null) {
                e = new Empresa(0, empresa, true);
                empresas.guardar(e);
            }
            var puesto = new Puesto(0, codigo, nombre, descripcion, false, e);
            puesto.cargarRequisitos(List.of());
            for (int i = 0; i < requisitos.size(); i++)
                puesto.agregarCompetencia(seleccionadas.get(i), requisitos.get(i).puntajeMinimo());
            // El DAO ya inserta el puesto y todos sus requisitos en la transacción del llamador.
            puestos.guardar(puesto);
            return new PuestoAltaDTO(puesto.getCodigo(), puesto.getNombre(), puesto.getDescripcion(),
                e.getNombre(), List.copyOf(requisitos));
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
