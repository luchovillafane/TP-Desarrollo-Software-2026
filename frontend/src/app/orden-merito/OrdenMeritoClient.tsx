"use client";

import { useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import { apiJson } from "@/lib/api";
import { MarcoModulo, mensajeDeError } from "@/components/evaluaciones/MarcoModulo";
import marco from "@/components/evaluaciones/marco.module.css";
import styles from "./orden-merito.module.css";

type Documento = "DNI" | "LE" | "LC" | "PP";

type PuestoOrdenMerito = {
  idPuesto: number;
  codigo: string;
  nombre: string;
  empresa: string;
  cantidadCandidatos: number;
  evaluacionesCompletas: number;
};

type EvaluacionOrdenMerito = {
  idProcesoEvaluacion: number;
  nombreEvaluacion: string;
  fechaInicio: string;
  fechaCierre: string | null;
  cantidadCandidatos: number;
};

type FilaOrdenMerito = {
  posicion: number | null;
  apellidoNombre: string;
  documento: string;
  tipoDocumento: Documento;
  nroDocumento: string;
  puntajeTotal: number | null;
  estado: "APROBADO" | "NO_APROBADO" | "SIN_COMPLETAR";
  estadoCuestionario: string;
  fechaInicio: string | null;
  fechaFinalizacion: string | null;
  ultimoAcceso: string | null;
  cantidadAccesos: number;
  idCuestionario: number;
  idProcesoEvaluacion: number;
  nombreEvaluacion: string;
};

type OrdenMerito = {
  puesto: string;
  empresa: string;
  fechaHoraEmision: string;
  emitidoPor: string;
  cantidadAprobados: number;
  cantidadNoAprobados: number;
  cantidadSinCompletar: number;
  aprobados: FilaOrdenMerito[];
  noAprobados: FilaOrdenMerito[];
  sinCompletar: FilaOrdenMerito[];
  advertencias: string[];
};

type Paso = "puestos" | "evaluaciones" | "reporte";

const ETIQUETAS_ESTADO: Record<string, string> = {
  ACTIVO: "Activo",
  EN_PROCESO: "En proceso",
  INCOMPLETO: "Incompleto",
  SIN_CONTESTAR: "Sin contestar",
  CANCELADO: "Cancelado",
  COMPLETO: "Completo",
};

const FORMATO_FECHA = new Intl.DateTimeFormat("es-AR", {
  dateStyle: "short",
  timeStyle: "short",
});

const FORMATO_PUNTAJE = new Intl.NumberFormat("es-AR", {
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
});

function formatearFecha(iso: string | null | undefined): string {
  if (!iso) return "-";
  const fecha = new Date(iso);
  return Number.isNaN(fecha.getTime()) ? iso : FORMATO_FECHA.format(fecha);
}

function formatearPuntaje(valor: number | null | undefined): string {
  if (valor === null || valor === undefined) return "-";
  return FORMATO_PUNTAJE.format(valor);
}

function etiquetaEstado(estado: string): string {
  return ETIQUETAS_ESTADO[estado] || estado;
}

function escaparCsv(valor: string | number | null | undefined): string {
  const texto = valor === null || valor === undefined ? "" : String(valor);
  if (/[;"\r\n]/.test(texto)) {
    return `"${texto.replace(/"/g, '""')}"`;
  }
  return texto;
}

function nombreArchivoCsv(reporte: OrdenMerito): string {
  const d = new Date(reporte.fechaHoraEmision);
  const pad = (n: number) => String(n).padStart(2, "0");
  const sello = Number.isNaN(d.getTime())
    ? "orden-merito"
    : `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}-${pad(d.getHours())}-${pad(d.getMinutes())}`;
  const seguro =
    reporte.puesto
      .replace(/[\\/:*?"<>|]/g, "_")
      .trim()
      .slice(0, 80) || "Puesto";
  return `${sello}-OrdenMerito-${seguro}.csv`;
}

function TablaGrupo({
  filas,
  modo,
}: {
  filas: FilaOrdenMerito[];
  modo: "aprobados" | "no-aprobados" | "sin-completar";
}) {
  const esAprobados = modo === "aprobados";
  const esSinCompletar = modo === "sin-completar";
  const totalColumnas = esAprobados ? 9 : 8;

  return (
    <div className={styles.tablaWrap}>
      <table className={styles.tabla}>
        <thead>
          <tr>
            {esAprobados && <th scope="col">Pos.</th>}
            <th scope="col">Tipo doc.</th>
            <th scope="col">Nro. documento</th>
            <th scope="col">Apellido y nombre</th>
            <th scope="col">Evaluación</th>
            {esSinCompletar ? (
              <>
                <th scope="col">Estado</th>
                <th scope="col">Fecha inicio</th>
                <th scope="col">Último ingreso</th>
              </>
            ) : (
              <>
                <th scope="col" className={styles.numDerecha}>
                  Puntaje
                </th>
                <th scope="col">Fecha inicio</th>
                <th scope="col">Fecha fin</th>
              </>
            )}
            <th scope="col" className={styles.numDerecha}>
              Accesos
            </th>
          </tr>
        </thead>
        <tbody>
          {filas.length === 0 ? (
            <tr>
              <td colSpan={totalColumnas} className={marco.muted}>
                Sin registros.
              </td>
            </tr>
          ) : (
            filas.map((f) => (
              <tr key={`${f.idProcesoEvaluacion}-${f.idCuestionario}`}>
                {esAprobados && <td className={styles.posicion}>{f.posicion ?? "-"}</td>}
                <td>{f.tipoDocumento}</td>
                <td>{f.nroDocumento}</td>
                <td>{f.apellidoNombre}</td>
                <td>
                  {f.nombreEvaluacion} (#{f.idProcesoEvaluacion})
                </td>
                {esSinCompletar ? (
                  <>
                    <td>{etiquetaEstado(f.estadoCuestionario)}</td>
                    <td>{formatearFecha(f.fechaInicio)}</td>
                    <td>{formatearFecha(f.ultimoAcceso)}</td>
                  </>
                ) : (
                  <>
                    <td className={styles.numDerecha}>{formatearPuntaje(f.puntajeTotal)}</td>
                    <td>{formatearFecha(f.fechaInicio)}</td>
                    <td>{formatearFecha(f.fechaFinalizacion)}</td>
                  </>
                )}
                <td className={styles.numDerecha}>{f.cantidadAccesos}</td>
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
}

export function OrdenMeritoClient() {
  const router = useRouter();
  const [paso, setPaso] = useState<Paso>("puestos");
  const [ocupado, setOcupado] = useState(false);
  const [aviso, setAviso] = useState<{ texto: string; tipo: "error" | "ok" } | null>(null);

  // Paso 1: búsqueda y selección de puesto
  const [codigo, setCodigo] = useState("");
  const [nombre, setNombre] = useState("");
  const [empresa, setEmpresa] = useState("");
  const [puestos, setPuestos] = useState<PuestoOrdenMerito[]>([]);
  const [busquedaRealizada, setBusquedaRealizada] = useState(false);
  const [idPuestoSeleccionado, setIdPuestoSeleccionado] = useState<number | null>(null);

  // Paso 2: selección de evaluaciones
  const [puestoActual, setPuestoActual] = useState<PuestoOrdenMerito | null>(null);
  const [evaluaciones, setEvaluaciones] = useState<EvaluacionOrdenMerito[]>([]);
  const [idsEvaluaciones, setIdsEvaluaciones] = useState<number[]>([]);

  // Paso 3: reporte emitido
  const [reporte, setReporte] = useState<OrdenMerito | null>(null);
  const [evaluacionesEmitidas, setEvaluacionesEmitidas] = useState<EvaluacionOrdenMerito[]>([]);

  function mostrarError(texto: string) {
    setAviso({ texto, tipo: "error" });
  }

  function mostrarOk(texto: string) {
    setAviso({ texto, tipo: "ok" });
  }

  async function buscarPuestos(e: FormEvent) {
    e.preventDefault();
    if (ocupado) return;
    if (!codigo.trim() && !nombre.trim() && !empresa.trim()) {
      mostrarError("Ingresá al menos un criterio de búsqueda.");
      return;
    }

    const params = new URLSearchParams({
      codigo: codigo.trim(),
      nombre: nombre.trim(),
      empresa: empresa.trim(),
    });

    setOcupado(true);
    setAviso(null);
    try {
      const lista = await apiJson<PuestoOrdenMerito[]>(`/api/orden-merito/puestos?${params}`);
      setPuestos(lista);
      setIdPuestoSeleccionado(null);
      setBusquedaRealizada(true);
    } catch (err: unknown) {
      mostrarError(mensajeDeError(err, "No se pudo consultar la lista de puestos."));
    } finally {
      setOcupado(false);
    }
  }

  function limpiarFiltros() {
    setCodigo("");
    setNombre("");
    setEmpresa("");
    setPuestos([]);
    setIdPuestoSeleccionado(null);
    setBusquedaRealizada(false);
    setAviso(null);
  }

  async function emitirParaPuesto() {
    if (ocupado) return;
    const elegido = puestos.find((p) => p.idPuesto === idPuestoSeleccionado);
    if (!elegido) {
      mostrarError("Seleccioná un puesto de la grilla.");
      return;
    }

    setOcupado(true);
    setAviso(null);
    try {
      const lista = await apiJson<EvaluacionOrdenMerito[]>(
        `/api/orden-merito/puestos/${elegido.idPuesto}/evaluaciones`,
      );
      if (lista.length === 0) {
        mostrarError("El puesto seleccionado no posee evaluaciones.");
        return;
      }
      setPuestoActual(elegido);
      setEvaluaciones(lista);
      setIdsEvaluaciones([]);
      setPaso("evaluaciones");
    } catch (err: unknown) {
      mostrarError(mensajeDeError(err, "No se pudieron obtener las evaluaciones del puesto."));
    } finally {
      setOcupado(false);
    }
  }

  const todasSeleccionadas =
    evaluaciones.length > 0 && idsEvaluaciones.length === evaluaciones.length;

  function alternarTodas() {
    if (todasSeleccionadas) {
      setIdsEvaluaciones([]);
    } else {
      setIdsEvaluaciones(evaluaciones.map((ev) => ev.idProcesoEvaluacion));
    }
  }

  function alternarEvaluacion(idProceso: number) {
    setIdsEvaluaciones((prev) =>
      prev.includes(idProceso) ? prev.filter((id) => id !== idProceso) : [...prev, idProceso],
    );
  }

  async function generarReporte(e: FormEvent) {
    e.preventDefault();
    if (ocupado || !puestoActual) return;
    if (idsEvaluaciones.length === 0) {
      mostrarError("Seleccioná al menos una evaluación.");
      return;
    }

    const params = new URLSearchParams();
    for (const id of idsEvaluaciones) {
      params.append("evaluaciones", String(id));
    }

    setOcupado(true);
    setAviso(null);
    try {
      const resultado = await apiJson<OrdenMerito>(
        `/api/orden-merito/puestos/${puestoActual.idPuesto}/reporte?${params}`,
      );
      setReporte(resultado);
      setEvaluacionesEmitidas(
        evaluaciones.filter((ev) => idsEvaluaciones.includes(ev.idProcesoEvaluacion)),
      );
      setPaso("reporte");
    } catch (err: unknown) {
      mostrarError(mensajeDeError(err, "No se pudo emitir el orden de mérito."));
    } finally {
      setOcupado(false);
    }
  }

  function exportarCsv() {
    if (!reporte) return;
    const encabezados = [
      "Clasificacion",
      "Posicion",
      "TipoDocumento",
      "NroDocumento",
      "ApellidoNombre",
      "IdEvaluacion",
      "Evaluacion",
      "EstadoCuestionario",
      "PuntajeTotal",
      "FechaInicio",
      "FechaFinalizacion",
      "UltimoAcceso",
      "CantidadAccesos",
    ];

    const secciones: [string, FilaOrdenMerito[]][] = [
      ["APROBADO", reporte.aprobados],
      ["NO_APROBADO", reporte.noAprobados],
      ["SIN_COMPLETAR", reporte.sinCompletar],
    ];

    const lineas: string[] = [
      `Puesto;${escaparCsv(reporte.puesto)}`,
      `Empresa;${escaparCsv(reporte.empresa)}`,
      `FechaEmision;${escaparCsv(formatearFecha(reporte.fechaHoraEmision))}`,
      `EmitidoPor;${escaparCsv(reporte.emitidoPor)}`,
      "",
      encabezados.join(";"),
    ];

    for (const [grupo, filas] of secciones) {
      for (const f of filas) {
        const celdas = [
          grupo,
          f.posicion ?? "",
          f.tipoDocumento,
          f.nroDocumento,
          f.apellidoNombre,
          f.idProcesoEvaluacion,
          f.nombreEvaluacion,
          etiquetaEstado(f.estadoCuestionario),
          f.puntajeTotal !== null && f.puntajeTotal !== undefined ? f.puntajeTotal.toFixed(2) : "",
          formatearFecha(f.fechaInicio),
          formatearFecha(f.fechaFinalizacion),
          formatearFecha(f.ultimoAcceso),
          f.cantidadAccesos,
        ];
        lineas.push(celdas.map(escaparCsv).join(";"));
      }
    }

    const contenido = `\uFEFF${lineas.join("\r\n")}`;
    const blob = new Blob([contenido], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const enlace = document.createElement("a");
    enlace.href = url;
    enlace.download = nombreArchivoCsv(reporte);
    document.body.append(enlace);
    enlace.click();
    enlace.remove();
    window.setTimeout(() => URL.revokeObjectURL(url), 60_000);
    mostrarOk("Archivo CSV exportado correctamente.");
  }

  const estadosSinCompletar = reporte
    ? [...new Set(reporte.sinCompletar.map((f) => f.estadoCuestionario))]
    : [];

  return (
    <MarcoModulo rolRequerido="CONSULTOR" etiquetaCu="CU028" titulo="Emitir orden de mérito">
      {() => (
        <>
          <div className={styles.noImprimir}>
            <div>
              <p className={marco.eyebrow}>CU028</p>
              <h1 className={marco.titulo}>Emitir orden de mérito</h1>
            </div>
          </div>

          {aviso && (
            <p
              className={`${aviso.tipo === "error" ? marco.mensajeError : marco.mensajeOk} ${styles.noImprimir}`}
              role="alert"
            >
              {aviso.texto}
            </p>
          )}

          {paso === "puestos" && (
            <section className={marco.panel}>
              <h2 className={styles.subtitulo}>Paso 1 de 3 · Búsqueda de puesto</h2>
              <form onSubmit={buscarPuestos}>
                <div className={styles.filtros}>
                  <div>
                    <label className={marco.label} htmlFor="om-codigo">
                      Código
                    </label>
                    <input
                      id="om-codigo"
                      className={marco.input}
                      maxLength={50}
                      value={codigo}
                      onChange={(e) => setCodigo(e.target.value.toUpperCase())}
                      disabled={ocupado}
                    />
                  </div>
                  <div>
                    <label className={marco.label} htmlFor="om-nombre">
                      Nombre del puesto
                    </label>
                    <input
                      id="om-nombre"
                      className={marco.input}
                      maxLength={150}
                      value={nombre}
                      onChange={(e) => setNombre(e.target.value.toUpperCase())}
                      disabled={ocupado}
                    />
                  </div>
                  <div>
                    <label className={marco.label} htmlFor="om-empresa">
                      Empresa
                    </label>
                    <input
                      id="om-empresa"
                      className={marco.input}
                      maxLength={150}
                      value={empresa}
                      onChange={(e) => setEmpresa(e.target.value.toUpperCase())}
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
                <p className={marco.muted}>{puestos.length} puestos encontrados.</p>
              )}

              <div className={styles.tablaWrap}>
                <table className={styles.tabla}>
                  <thead>
                    <tr>
                      <th scope="col">Sel.</th>
                      <th scope="col">Código</th>
                      <th scope="col">Nombre del puesto</th>
                      <th scope="col">Empresa</th>
                      <th scope="col" className={styles.numDerecha}>
                        Candidatos
                      </th>
                      <th scope="col" className={styles.numDerecha}>
                        Evaluaciones completas
                      </th>
                    </tr>
                  </thead>
                  <tbody>
                    {puestos.length === 0 ? (
                      <tr>
                        <td colSpan={6} className={marco.muted}>
                          {busquedaRealizada
                            ? "No se encontraron puestos para los criterios ingresados."
                            : "Ingresá al menos un criterio y presioná Buscar."}
                        </td>
                      </tr>
                    ) : (
                      puestos.map((p) => {
                        const activo = idPuestoSeleccionado === p.idPuesto;
                        return (
                          <tr
                            key={p.idPuesto}
                            className={`${styles.filaSeleccionable} ${activo ? styles.filaActiva : ""}`}
                            onClick={() => !ocupado && setIdPuestoSeleccionado(p.idPuesto)}
                          >
                            <td>
                              <input
                                type="radio"
                                name="puesto-om"
                                className={styles.controlSel}
                                checked={activo}
                                onChange={() => setIdPuestoSeleccionado(p.idPuesto)}
                                aria-label={`Seleccionar puesto ${p.nombre}`}
                                disabled={ocupado}
                              />
                            </td>
                            <td>{p.codigo}</td>
                            <td>{p.nombre}</td>
                            <td>{p.empresa}</td>
                            <td className={styles.numDerecha}>{p.cantidadCandidatos}</td>
                            <td className={styles.numDerecha}>{p.evaluacionesCompletas}</td>
                          </tr>
                        );
                      })
                    )}
                  </tbody>
                </table>
              </div>

              <div className={marco.acciones}>
                <button
                  type="button"
                  className={marco.btn}
                  onClick={() => router.push("/")}
                  disabled={ocupado}
                >
                  Cancelar
                </button>
                <button
                  type="button"
                  className={marco.btnPrimary}
                  onClick={emitirParaPuesto}
                  disabled={ocupado || idPuestoSeleccionado === null}
                >
                  {ocupado ? "Consultando..." : "Emitir el orden de mérito"}
                </button>
              </div>
            </section>
          )}

          {paso === "evaluaciones" && puestoActual && (
            <section className={marco.panel}>
              <h2 className={styles.subtitulo}>Paso 2 de 3 · Selección de evaluaciones</h2>
              <p className={marco.muted}>
                Puesto: <strong>{puestoActual.nombre}</strong> · {puestoActual.empresa} (
                {puestoActual.codigo})
              </p>

              <form onSubmit={generarReporte}>
                <label className={styles.barraTodas}>
                  <input
                    type="checkbox"
                    className={styles.controlSel}
                    checked={todasSeleccionadas}
                    onChange={alternarTodas}
                    disabled={ocupado}
                  />
                  <span>Seleccionar todas ({evaluaciones.length})</span>
                </label>

                <div className={styles.tablaWrap}>
                  <table className={styles.tabla}>
                    <thead>
                      <tr>
                        <th scope="col">Sel.</th>
                        <th scope="col">Evaluación</th>
                        <th scope="col">Fecha inicio</th>
                        <th scope="col">Fecha cierre</th>
                        <th scope="col" className={styles.numDerecha}>
                          Candidatos
                        </th>
                      </tr>
                    </thead>
                    <tbody>
                      {evaluaciones.map((ev) => {
                        const marcada = idsEvaluaciones.includes(ev.idProcesoEvaluacion);
                        return (
                          <tr
                            key={ev.idProcesoEvaluacion}
                            className={`${styles.filaSeleccionable} ${marcada ? styles.filaActiva : ""}`}
                            onClick={() =>
                              !ocupado && alternarEvaluacion(ev.idProcesoEvaluacion)
                            }
                          >
                            <td onClick={(e) => e.stopPropagation()}>
                              <input
                                type="checkbox"
                                className={styles.controlSel}
                                checked={marcada}
                                onChange={() => alternarEvaluacion(ev.idProcesoEvaluacion)}
                                aria-label={`Seleccionar ${ev.nombreEvaluacion}`}
                                disabled={ocupado}
                              />
                            </td>
                            <td>
                              {ev.nombreEvaluacion} (#{ev.idProcesoEvaluacion})
                            </td>
                            <td>{formatearFecha(ev.fechaInicio)}</td>
                            <td>{formatearFecha(ev.fechaCierre)}</td>
                            <td className={styles.numDerecha}>{ev.cantidadCandidatos}</td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>

                <div className={marco.acciones}>
                  <button
                    type="button"
                    className={marco.btn}
                    onClick={() => {
                      setAviso(null);
                      setPaso("puestos");
                    }}
                    disabled={ocupado}
                  >
                    Volver
                  </button>
                  <button
                    type="button"
                    className={marco.btn}
                    onClick={() => router.push("/")}
                    disabled={ocupado}
                  >
                    Cancelar
                  </button>
                  <button
                    type="submit"
                    className={marco.btnPrimary}
                    disabled={ocupado || idsEvaluaciones.length === 0}
                  >
                    {ocupado ? "Generando..." : "Generar orden de mérito"}
                  </button>
                </div>
              </form>
            </section>
          )}

          {paso === "reporte" && reporte && (
            <section className={marco.panel}>
              <div className={styles.cabeceraReporte}>
                <h2 className={styles.subtitulo}>Orden de mérito</h2>
                <div className={styles.metaGrid}>
                  <div className={styles.metaItem}>
                    <small>Puesto</small>
                    <strong>{reporte.puesto}</strong>
                  </div>
                  <div className={styles.metaItem}>
                    <small>Empresa</small>
                    <strong>{reporte.empresa}</strong>
                  </div>
                  <div className={styles.metaItem}>
                    <small>Fecha de emisión</small>
                    <strong>{formatearFecha(reporte.fechaHoraEmision)}</strong>
                  </div>
                  <div className={styles.metaItem}>
                    <small>Emitido por</small>
                    <strong>{reporte.emitidoPor}</strong>
                  </div>
                </div>
                <p className={styles.evaluacionesIncluidas}>
                  Evaluaciones:{" "}
                  {evaluacionesEmitidas
                    .map((ev) => `${ev.nombreEvaluacion} (#${ev.idProcesoEvaluacion})`)
                    .join("; ")}
                </p>
                <div className={styles.resumenContadores}>
                  <span className={styles.badgeAprobados}>
                    Aprobados: {reporte.cantidadAprobados}
                  </span>
                  <span className={styles.badgeNoAprobados}>
                    No aprobados: {reporte.cantidadNoAprobados}
                  </span>
                  <span className={styles.badgeSinCompletar}>
                    Sin completar: {reporte.cantidadSinCompletar}
                  </span>
                </div>
              </div>

              {reporte.advertencias.length > 0 && (
                <div className={styles.advertencias} role="status">
                  <strong>Advertencias de comparabilidad y criterios</strong>
                  <ul>
                    {reporte.advertencias.map((texto, idx) => (
                      <li key={idx}>{texto}</li>
                    ))}
                  </ul>
                </div>
              )}

              <section className={styles.grupoReporte}>
                <h3 className={styles.tituloGrupo}>
                  Candidatos aprobados ({reporte.aprobados.length})
                </h3>
                <TablaGrupo filas={reporte.aprobados} modo="aprobados" />
              </section>

              <section className={styles.grupoReporte}>
                <h3 className={styles.tituloGrupo}>
                  Candidatos no aprobados ({reporte.noAprobados.length})
                </h3>
                <TablaGrupo filas={reporte.noAprobados} modo="no-aprobados" />
              </section>

              <section className={styles.grupoReporte}>
                <h3 className={styles.tituloGrupo}>
                  Candidatos con cuestionarios sin completar ({reporte.sinCompletar.length})
                </h3>
                {estadosSinCompletar.length === 0 ? (
                  <TablaGrupo filas={[]} modo="sin-completar" />
                ) : (
                  estadosSinCompletar.map((estado) => (
                    <div key={estado}>
                      <h4 className={styles.subtituloEstado}>{etiquetaEstado(estado)}</h4>
                      <TablaGrupo
                        filas={reporte.sinCompletar.filter(
                          (f) => f.estadoCuestionario === estado,
                        )}
                        modo="sin-completar"
                      />
                    </div>
                  ))
                )}
              </section>

              <div className={`${marco.acciones} ${styles.noImprimir}`}>
                <button
                  type="button"
                  className={marco.btn}
                  onClick={() => {
                    setAviso(null);
                    setPaso("evaluaciones");
                  }}
                >
                  Volver a evaluaciones
                </button>
                <button
                  type="button"
                  className={marco.btn}
                  onClick={() => {
                    setAviso(null);
                    setPaso("puestos");
                  }}
                >
                  Cambiar puesto
                </button>
                <button type="button" className={marco.btn} onClick={exportarCsv}>
                  Exportar CSV
                </button>
                <button
                  type="button"
                  className={marco.btnPrimary}
                  onClick={() => window.print()}
                >
                  Imprimir
                </button>
              </div>
            </section>
          )}
        </>
      )}
    </MarcoModulo>
  );
}