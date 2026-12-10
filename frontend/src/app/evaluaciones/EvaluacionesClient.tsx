"use client";

import { useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import { apiFetch, apiJson, cuerpoJson } from "@/lib/api";
import { MarcoModulo, mensajeDeError } from "@/components/evaluaciones/MarcoModulo";
import marco from "@/components/evaluaciones/marco.module.css";
import styles from "./evaluaciones.module.css";

type Documento = "DNI" | "LE" | "LC" | "PP";

type CandidatoGestion = {
  nroCandidato: string;
  apellido: string;
  nombre: string;
  tipoDocumento: Documento;
  nroDocumento: string;
};

type CandidatoEvaluacion = CandidatoGestion & {
  claveAcceso: string;
};

type PuestoGestion = {
  codigo: string;
  nombre: string;
  descripcion: string;
  empresa: string;
};

type PuestoEvaluacion = {
  codigoPuesto: string;
  nombrePuesto: string;
  empresa: string;
  requisitos: {
    codigoCompetencia: string;
    nombreCompetencia: string;
    tipo: "TECNICA" | "ACTITUDINAL";
    puntajeMinimo: number;
  }[];
  competenciasNoEvaluables: string[];
};

type Preparacion = {
  id: string;
  candidatos: CandidatoEvaluacion[];
  puesto: string;
  requisitos: { nombre: string; puntaje: number }[];
};

const TITULOS_PASO: Record<1 | 2 | 3, string> = {
  1: "Paso 1 de 3 · Selección de candidatos",
  2: "Paso 2 de 3 · Selección del puesto",
  3: "Paso 3 de 3 · Candidatos y claves",
};

function extraerNombreArchivo(contentDisposition: string | null): string {
  if (!contentDisposition) return "Candidatos.xls";
  const utf8 = contentDisposition.match(/filename\*=UTF-8''([^;]+)/i);
  if (utf8) return decodeURIComponent(utf8[1]);
  const simple = contentDisposition.match(/filename="?([^";]+)"?/i);
  return simple ? simple[1] : "Candidatos.xls";
}

export function EvaluacionesClient() {
  const router = useRouter();
  const [paso, setPaso] = useState<1 | 2 | 3>(1);
  const [ocupado, setOcupado] = useState(false);
  const [aviso, setAviso] = useState<{ texto: string; tipo: "error" | "ok" } | null>(null);

  // Paso 1: búsqueda y selección de candidatos
  const [apellido, setApellido] = useState("");
  const [nombre, setNombre] = useState("");
  const [nroCandidato, setNroCandidato] = useState("");
  const [encontrados, setEncontrados] = useState<CandidatoGestion[]>([]);
  const [busquedaRealizada, setBusquedaRealizada] = useState(false);
  const [marcadosEncontrados, setMarcadosEncontrados] = useState<string[]>([]);
  const [seleccionados, setSeleccionados] = useState<CandidatoGestion[]>([]);
  const [marcadosSeleccionados, setMarcadosSeleccionados] = useState<string[]>([]);

  // Paso 2: selección de puesto
  const [puestos, setPuestos] = useState<PuestoGestion[]>([]);
  const [codigoPuesto, setCodigoPuesto] = useState("");
  const [detallePuesto, setDetallePuesto] = useState<PuestoEvaluacion | null>(null);
  const [noEvaluablesModal, setNoEvaluablesModal] = useState<string[]>([]);

  // Paso 3: preparación, confirmación y exportación
  const [preparacion, setPreparacion] = useState<Preparacion | null>(null);
  const [idConfirmado, setIdConfirmado] = useState<number | null>(null);
  const [confirmacionIncierta, setConfirmacionIncierta] = useState(false);
  const [textoBotonSalir, setTextoBotonSalir] = useState("Salir / No exportar");

  function mostrarError(texto: string) {
    setAviso({ texto, tipo: "error" });
  }

  function mostrarOk(texto: string) {
    setAviso({ texto, tipo: "ok" });
  }

  function alternarMarcado(lista: string[], valor: string, setter: (v: string[]) => void) {
    setter(lista.includes(valor) ? lista.filter((x) => x !== valor) : [...lista, valor]);
  }

  async function buscarCandidatos(e: FormEvent) {
    e.preventDefault();
    if (ocupado) return;
    if (!apellido.trim() && !nombre.trim() && !nroCandidato.trim()) {
      mostrarError("Ingrese al menos un filtro de búsqueda.");
      return;
    }
    const params = new URLSearchParams({
      apellido: apellido.trim(),
      nombre: nombre.trim(),
      nroCandidato: nroCandidato.trim(),
    });
    setOcupado(true);
    setAviso(null);
    try {
      const lista = await apiJson<CandidatoGestion[]>(`/api/evaluaciones/candidatos?${params}`);
      setEncontrados(lista);
      setMarcadosEncontrados([]);
      setBusquedaRealizada(true);
    } catch (err: unknown) {
      mostrarError(mensajeDeError(err, "No se pudo consultar la nómina de candidatos."));
    } finally {
      setOcupado(false);
    }
  }

  function limpiarFiltros() {
    setApellido("");
    setNombre("");
    setNroCandidato("");
    setEncontrados([]);
    setMarcadosEncontrados([]);
    setBusquedaRealizada(false);
    setAviso(null);
  }

  function agregarCandidatos() {
    if (marcadosEncontrados.length === 0) {
      mostrarError("Debe seleccionar uno o más candidatos de los resultados.");
      return;
    }
    const mapa = new Map(seleccionados.map((c) => [c.nroCandidato, c]));
    for (const c of encontrados) {
      if (marcadosEncontrados.includes(c.nroCandidato)) {
        mapa.set(c.nroCandidato, c);
      }
    }
    setSeleccionados([...mapa.values()]);
    setMarcadosEncontrados([]);
    setAviso(null);
  }

  function quitarCandidatos() {
    if (marcadosSeleccionados.length === 0) return;
    setSeleccionados((prev) => prev.filter((c) => !marcadosSeleccionados.includes(c.nroCandidato)));
    setMarcadosSeleccionados([]);
    setAviso(null);
  }

  async function avanzarAPaso2() {
    if (ocupado) return;
    if (seleccionados.length === 0) {
      mostrarError("Debe seleccionar uno o más candidatos.");
      return;
    }
    setOcupado(true);
    setAviso(null);
    try {
      const ids = seleccionados.map((c) => c.nroCandidato);
      const bloqueados = await apiJson<CandidatoGestion[]>("/api/evaluaciones/disponibilidad", {
        method: "POST",
        ...cuerpoJson({ candidatos: ids, codigoPuesto: "" }),
      });
      if (bloqueados.length > 0) {
        const detalle = bloqueados
          .map((c) => `${c.apellido}, ${c.nombre} (${c.nroCandidato})`)
          .join("\n");
        mostrarError(`Poseen cuestionario activo o en proceso:\n${detalle}`);
        return;
      }
      const listaPuestos = await apiJson<PuestoGestion[]>("/api/evaluaciones/puestos");
      setPuestos(listaPuestos);
      setCodigoPuesto("");
      setDetallePuesto(null);
      setPaso(2);
    } catch (err: unknown) {
      mostrarError(mensajeDeError(err, "No se pudo validar la disponibilidad."));
    } finally {
      setOcupado(false);
    }
  }

  async function cambiarPuesto(codigo: string) {
    setCodigoPuesto(codigo);
    setDetallePuesto(null);
    setAviso(null);
    if (!codigo) return;
    setOcupado(true);
    try {
      const params = new URLSearchParams({ codigo });
      const detalle = await apiJson<PuestoEvaluacion>(`/api/evaluaciones/puesto?${params}`);
      setDetallePuesto(detalle);
      if (detalle.competenciasNoEvaluables.length > 0) {
        setNoEvaluablesModal(detalle.competenciasNoEvaluables);
      }
    } catch (err: unknown) {
      mostrarError(mensajeDeError(err, "No se pudo cargar el detalle del puesto."));
    } finally {
      setOcupado(false);
    }
  }

  async function avanzarAPaso3() {
    if (ocupado) return;
    if (!detallePuesto || detallePuesto.codigoPuesto !== codigoPuesto) {
      mostrarError("Seleccione una función o puesto.");
      return;
    }
    if (detallePuesto.competenciasNoEvaluables.length > 0) {
      setNoEvaluablesModal(detallePuesto.competenciasNoEvaluables);
      return;
    }
    setOcupado(true);
    setAviso(null);
    try {
      const borrador = await apiJson<Preparacion>("/api/evaluaciones/preparar", {
        method: "POST",
        ...cuerpoJson({
          candidatos: seleccionados.map((c) => c.nroCandidato),
          codigoPuesto,
        }),
      });
      setPreparacion(borrador);
      setIdConfirmado(null);
      setConfirmacionIncierta(false);
      setTextoBotonSalir("Salir / No exportar");
      setPaso(3);
    } catch (err: unknown) {
      mostrarError(mensajeDeError(err, "No se pudo preparar la evaluación."));
    } finally {
      setOcupado(false);
    }
  }

  async function confirmarEvaluacion() {
    if (ocupado || !preparacion || confirmacionIncierta || idConfirmado !== null) return;
    if (!window.confirm("¿Confirma la evaluación de los candidatos seleccionados?")) return;
    setOcupado(true);
    setAviso(null);
    try {
      const res = await apiJson<{ idProcesoEvaluacion: number }>("/api/evaluaciones/confirmar", {
        method: "POST",
        ...cuerpoJson({ id: preparacion.id }),
      });
      setIdConfirmado(res.idProcesoEvaluacion);
      mostrarOk(`Evaluación guardada correctamente (#${res.idProcesoEvaluacion}).`);
    } catch (err: unknown) {
      setConfirmacionIncierta(true);
      mostrarError(
        `${mensajeDeError(err)}\nVerifique el estado antes de iniciar otra evaluación. No repita la confirmación.`,
      );
    } finally {
      setOcupado(false);
    }
  }

  async function descartarYSalir(pedirConfirmacion: boolean) {
    if (ocupado) return;
    if (pedirConfirmacion && !window.confirm("¿Salir de esta evaluación?")) return;
    setOcupado(true);
    setAviso(null);
    try {
      if (preparacion) {
        await apiJson<{ ok: boolean }>("/api/evaluaciones/descartar", {
          method: "POST",
          ...cuerpoJson({ id: preparacion.id }),
        });
      }
      setPreparacion(null);
      router.push("/");
    } catch (err: unknown) {
      mostrarError(mensajeDeError(err, "No se pudo descartar la preparación."));
    } finally {
      setOcupado(false);
    }
  }

  async function exportarExcel() {
    if (ocupado || !preparacion || idConfirmado === null) return;
    setOcupado(true);
    setAviso(null);
    try {
      const res = await apiFetch("/api/evaluaciones/exportar", {
        method: "POST",
        ...cuerpoJson({ id: preparacion.id }),
      });
      const nombreArchivo = extraerNombreArchivo(res.headers.get("content-disposition"));
      const blob = await res.blob();
      const url = URL.createObjectURL(blob);
      const enlace = document.createElement("a");
      enlace.href = url;
      enlace.download = nombreArchivo;
      document.body.append(enlace);
      enlace.click();
      enlace.remove();
      window.setTimeout(() => URL.revokeObjectURL(url), 60_000);
      setTextoBotonSalir("Volver al menú");
      mostrarOk(
        "Archivo generado. Verificá que se haya guardado antes de volver al menú. Si cancelaste la descarga, podés exportar nuevamente.",
      );
    } catch (err: unknown) {
      mostrarError(mensajeDeError(err, "No se pudo generar el archivo Excel."));
    } finally {
      setOcupado(false);
    }
  }

  return (
    <MarcoModulo rolRequerido="CONSULTOR" etiquetaCu="CU025" titulo="Evaluar candidatos">
      {() => (
        <>
          <p className={marco.eyebrow}>CU025</p>
          <h1 className={marco.titulo}>Evaluar candidatos</h1>
          <p className={marco.muted}>{TITULOS_PASO[paso]}</p>

          {aviso && (
            <p
              className={aviso.tipo === "error" ? marco.mensajeError : marco.mensajeOk}
              role="alert"
            >
              {aviso.texto}
            </p>
          )}

          {paso === 1 && (
            <section className={marco.panel}>
              <h2 className={styles.subtitulo}>Búsqueda de candidatos</h2>
              <form onSubmit={buscarCandidatos}>
                <div className={styles.filtros}>
                  <div>
                    <label className={marco.label} htmlFor="eval-apellido">
                      Apellido
                    </label>
                    <input
                      id="eval-apellido"
                      className={marco.input}
                      maxLength={100}
                      value={apellido}
                      onChange={(e) => setApellido(e.target.value.toUpperCase())}
                      disabled={ocupado}
                    />
                  </div>
                  <div>
                    <label className={marco.label} htmlFor="eval-nombre">
                      Nombre
                    </label>
                    <input
                      id="eval-nombre"
                      className={marco.input}
                      maxLength={150}
                      value={nombre}
                      onChange={(e) => setNombre(e.target.value.toUpperCase())}
                      disabled={ocupado}
                    />
                  </div>
                  <div>
                    <label className={marco.label} htmlFor="eval-nro">
                      Número de candidato
                    </label>
                    <input
                      id="eval-nro"
                      className={marco.input}
                      maxLength={50}
                      value={nroCandidato}
                      onChange={(e) => setNroCandidato(e.target.value.toUpperCase())}
                      disabled={ocupado}
                    />
                  </div>
                </div>
                <div className={marco.acciones}>
                  <button
                    type="button"
                    className={marco.btn}
                    onClick={limpiarFiltros}
                    disabled={ocupado}
                  >
                    Limpiar
                  </button>
                  <button type="submit" className={marco.btnPrimary} disabled={ocupado}>
                    {ocupado ? "Buscando..." : "Buscar"}
                  </button>
                </div>
              </form>

              {busquedaRealizada && (
                <p className={marco.muted}>{encontrados.length} candidatos encontrados.</p>
              )}

              <div className={styles.tablaWrap}>
                <table className={styles.tabla}>
                  <thead>
                    <tr>
                      <th>Sel.</th>
                      <th>Nro. candidato</th>
                      <th>Apellido</th>
                      <th>Nombre</th>
                    </tr>
                  </thead>
                  <tbody>
                    {encontrados.length === 0 ? (
                      <tr>
                        <td colSpan={4} className={marco.muted}>
                          {busquedaRealizada
                            ? "Sin coincidencias."
                            : "Ingresá criterios y presioná Buscar."}
                        </td>
                      </tr>
                    ) : (
                      encontrados.map((c) => (
                        <tr key={c.nroCandidato}>
                          <td>
                            <input
                              type="checkbox"
                              className={styles.checkbox}
                              checked={marcadosEncontrados.includes(c.nroCandidato)}
                              onChange={() =>
                                alternarMarcado(
                                  marcadosEncontrados,
                                  c.nroCandidato,
                                  setMarcadosEncontrados,
                                )
                              }
                              aria-label={`Seleccionar ${c.apellido} ${c.nombre}`}
                              disabled={ocupado}
                            />
                          </td>
                          <td>{c.nroCandidato}</td>
                          <td>{c.apellido}</td>
                          <td>{c.nombre}</td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>

              <div className={marco.acciones}>
                <button
                  type="button"
                  className={marco.btn}
                  onClick={agregarCandidatos}
                  disabled={ocupado || marcadosEncontrados.length === 0}
                >
                  Agregar
                </button>
              </div>

              <h2 className={styles.subtituloEspacio}>Candidatos a evaluar</h2>
              <div className={styles.tablaWrap}>
                <table className={styles.tabla}>
                  <thead>
                    <tr>
                      <th>Sel.</th>
                      <th>Nro. candidato</th>
                      <th>Apellido</th>
                      <th>Nombre</th>
                    </tr>
                  </thead>
                  <tbody>
                    {seleccionados.length === 0 ? (
                      <tr>
                        <td colSpan={4} className={marco.muted}>
                          Aún no agregaste candidatos.
                        </td>
                      </tr>
                    ) : (
                      seleccionados.map((c) => (
                        <tr key={c.nroCandidato}>
                          <td>
                            <input
                              type="checkbox"
                              className={styles.checkbox}
                              checked={marcadosSeleccionados.includes(c.nroCandidato)}
                              onChange={() =>
                                alternarMarcado(
                                  marcadosSeleccionados,
                                  c.nroCandidato,
                                  setMarcadosSeleccionados,
                                )
                              }
                              aria-label={`Quitar ${c.apellido} ${c.nombre}`}
                              disabled={ocupado}
                            />
                          </td>
                          <td>{c.nroCandidato}</td>
                          <td>{c.apellido}</td>
                          <td>{c.nombre}</td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
              <p className={marco.muted}>{seleccionados.length} candidatos seleccionados.</p>

              <div className={marco.acciones}>
                <button
                  type="button"
                  className={marco.btn}
                  onClick={quitarCandidatos}
                  disabled={ocupado || marcadosSeleccionados.length === 0}
                >
                  Quitar
                </button>
                <button
                  type="button"
                  className={marco.btn}
                  onClick={() => descartarYSalir(true)}
                  disabled={ocupado}
                >
                  Cancelar
                </button>
                <button
                  type="button"
                  className={marco.btnPrimary}
                  onClick={avanzarAPaso2}
                  disabled={ocupado}
                >
                  Siguiente
                </button>
              </div>
            </section>
          )}

          {paso === 2 && (
            <section className={marco.panel}>
              <h2 className={styles.subtitulo}>Evaluación de candidatos</h2>
              <label className={marco.label} htmlFor="eval-puesto">
                Función o puesto
              </label>
              <select
                id="eval-puesto"
                className={marco.select}
                value={codigoPuesto}
                onChange={(e) => cambiarPuesto(e.target.value)}
                disabled={ocupado}
              >
                <option value="">Seleccione una función</option>
                {puestos.map((p) => (
                  <option key={p.codigo} value={p.codigo}>
                    {p.nombre} · {p.empresa}
                  </option>
                ))}
              </select>

              <h3 className={styles.subtituloEspacio}>Competencias y ponderaciones requeridas</h3>
              <div className={styles.tablaWrap}>
                <table className={styles.tabla}>
                  <thead>
                    <tr>
                      <th>Código</th>
                      <th>Competencia</th>
                      <th>Ponderación requerida</th>
                    </tr>
                  </thead>
                  <tbody>
                    {!detallePuesto ? (
                      <tr>
                        <td colSpan={3} className={marco.muted}>
                          Seleccioná un puesto para consultar sus requisitos.
                        </td>
                      </tr>
                    ) : detallePuesto.requisitos.length === 0 ? (
                      <tr>
                        <td colSpan={3} className={marco.muted}>
                          El puesto no tiene competencias requeridas.
                        </td>
                      </tr>
                    ) : (
                      detallePuesto.requisitos.map((r) => (
                        <tr key={r.codigoCompetencia}>
                          <td>{r.codigoCompetencia}</td>
                          <td>{r.nombreCompetencia}</td>
                          <td>{r.puntajeMinimo}</td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>

              <div className={marco.acciones}>
                <button
                  type="button"
                  className={marco.btn}
                  onClick={() => {
                    setAviso(null);
                    setPaso(1);
                  }}
                  disabled={ocupado}
                >
                  Volver
                </button>
                <button
                  type="button"
                  className={marco.btn}
                  onClick={() => descartarYSalir(true)}
                  disabled={ocupado}
                >
                  Cancelar
                </button>
                <button
                  type="button"
                  className={marco.btnPrimary}
                  onClick={avanzarAPaso3}
                  disabled={ocupado}
                >
                  Siguiente
                </button>
              </div>
            </section>
          )}

          {paso === 3 && preparacion && (
            <section className={marco.panel}>
              <h2 className={styles.subtitulo}>Candidatos y claves de ingreso</h2>
              <p className={marco.muted}>{preparacion.puesto}</p>
              <p className={styles.resumenConfirmacion}>
                Competencias y mínimos:{" "}
                {preparacion.requisitos.map((r) => `${r.nombre} (${r.puntaje})`).join("; ")}
              </p>
              <p className={styles.resumenConfirmacion}>
                Las claves son confidenciales. La preparación vence a los 10 minutos; guardá el
                archivo antes de abandonar esta pantalla.
              </p>

              <div className={styles.tablaWrap}>
                <table className={styles.tabla}>
                  <thead>
                    <tr>
                      <th>Apellido</th>
                      <th>Nombre</th>
                      <th>Tipo documento</th>
                      <th>Nro. documento</th>
                      <th>Clave de ingreso</th>
                    </tr>
                  </thead>
                  <tbody>
                    {preparacion.candidatos.map((c) => (
                      <tr key={c.nroCandidato}>
                        <td>{c.apellido}</td>
                        <td>{c.nombre}</td>
                        <td>{c.tipoDocumento}</td>
                        <td>{c.nroDocumento}</td>
                        <td className={styles.clave}>{c.claveAcceso}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              {idConfirmado === null ? (
                <div className={marco.acciones}>
                  <button
                    type="button"
                    className={marco.btn}
                    onClick={() => descartarYSalir(true)}
                    disabled={ocupado}
                  >
                    Cancelar
                  </button>
                  <button
                    type="button"
                    className={marco.btnPrimary}
                    onClick={confirmarEvaluacion}
                    disabled={ocupado || confirmacionIncierta}
                  >
                    {ocupado ? "Confirmando..." : "Finalizar"}
                  </button>
                </div>
              ) : (
                <div>
                  <p className={styles.subtituloEspacio}>
                    ¿Desea exportar los candidatos y sus claves a Excel?
                  </p>
                  <div className={marco.acciones}>
                    <button
                      type="button"
                      className={marco.btn}
                      onClick={() => descartarYSalir(false)}
                      disabled={ocupado}
                    >
                      {textoBotonSalir}
                    </button>
                    <button
                      type="button"
                      className={marco.btnPrimary}
                      onClick={exportarExcel}
                      disabled={ocupado}
                    >
                      {ocupado ? "Generando..." : "Exportar Excel"}
                    </button>
                  </div>
                </div>
              )}
            </section>
          )}

          {noEvaluablesModal.length > 0 && (
            <div
              className={styles.modalFondo}
              role="dialog"
              aria-modal="true"
              aria-labelledby="titulo-no-evaluable"
            >
              <div className={styles.modal}>
                <h2 id="titulo-no-evaluable">Competencias no evaluables</h2>
                <p>No es posible evaluar este puesto porque faltan preguntas suficientes en:</p>
                <ul className={styles.listaErrores}>
                  {noEvaluablesModal.map((item) => (
                    <li key={item}>{item}</li>
                  ))}
                </ul>
                <div className={marco.acciones}>
                  <button
                    type="button"
                    className={marco.btnPrimary}
                    onClick={() => {
                      setNoEvaluablesModal([]);
                      router.push("/");
                    }}
                  >
                    Aceptar
                  </button>
                </div>
              </div>
            </div>
          )}
        </>
      )}
    </MarcoModulo>
  );
}