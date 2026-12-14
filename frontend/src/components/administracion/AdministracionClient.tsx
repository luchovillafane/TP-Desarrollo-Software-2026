"use client";

import { useEffect, useMemo, useState, type FormEvent, type ReactNode } from "react";
import { apiFetch, apiJson, cuerpoJson } from "@/lib/api";
import { mensajeDeError } from "@/components/evaluaciones/MarcoModulo";
import styles from "./administracion.module.css";

type Seccion = "candidatos" | "puestos" | "preguntas" | "opciones-respuesta";
type Competencia = { codigo: string; nombre: string; descripcion: string; tipo: "TECNICA" | "ACTITUDINAL" };
type Factor = { codigo: string; nombre: string; descripcion: string; nroOrden: number; competencia: string };
type Opcion = { idOpcionRespuesta: number; nombre: string; descripcion: string };
type Item = { idItem: number; ordenVisualizacion: number; descripcion: string; ponderacion?: number | null };
type Pregunta = { idPregunta: number; nombre: string; enunciado: string; descripcion: string | null; competencia: string; factor: string };
type PreguntaDetalle = { idPregunta: number; codigoCompetencia: string; codigoFactor: string; nombre: string; enunciado: string; descripcion: string | null; idOpcionRespuesta: number; ponderaciones: Item[] };
type OpcionDetalle = Opcion & { items: { idItem: number; ordenVisualizacion: number; descripcion: string }[] };
type Props = { seccion: Seccion };

const titulos: Record<Seccion, { titulo: string; bajada: string; codigo: string }> = {
  candidatos: { titulo: "Importación de candidatos", bajada: "Incorporá y actualizá candidatos mediante un archivo CSV.", codigo: "CU006" },
  puestos: { titulo: "Alta de puestos", bajada: "Registrá puestos laborales y sus competencias requeridas.", codigo: "CU009" },
  preguntas: { titulo: "Gestión de preguntas", bajada: "Buscá, creá, modificá y eliminá preguntas del catálogo.", codigo: "CU020–CU023" },
  "opciones-respuesta": { titulo: "Opciones de respuesta", bajada: "Consultá opciones existentes y creá nuevas opciones con sus ítems.", codigo: "CU024 · CU029" },
};

function Layout({ seccion, children }: { seccion: Seccion; children: ReactNode }) {
  const info = titulos[seccion];
  return <div className={styles.layout}>
    <div className={styles.main}>
      <div className={styles.cabecera}><div><span className={styles.eyebrow}>{info.codigo} · ADMINISTRACIÓN</span><h1>{info.titulo}</h1><p>{info.bajada}</p></div><span className={styles.grupo}>Grupo 27</span></div>
      {children}
    </div>
  </div>;
}

function Aviso({ tipo = "error", children }: { tipo?: "error" | "exito" | "info"; children: ReactNode }) {
  return <div className={`${styles.aviso} ${styles[tipo]}`} role={tipo === "error" ? "alert" : "status"}>{children}</div>;
}

function useCatalogos() {
  const [competencias, setCompetencias] = useState<Competencia[]>([]);
  const [opciones, setOpciones] = useState<Opcion[]>([]);
  const [error, setError] = useState("");
  useEffect(() => {
    let vigente = true;
    Promise.all([
      apiJson<Competencia[]>("/api/preguntas/competencias"),
      apiJson<Opcion[]>("/api/preguntas/opciones-respuesta"),
    ]).then(([cs, os]) => { if (vigente) { setCompetencias(cs); setOpciones(os); } })
      .catch((e: unknown) => { if (vigente) setError(mensajeDeError(e, "No se pudieron cargar los catálogos.")); });
    return () => { vigente = false; };
  }, []);
  return { competencias, opciones, error };
}

export default function AdministracionClient({ seccion }: Props) {
  return <Layout seccion={seccion}>
    {seccion === "candidatos" && <ImportarCandidatos />}
    {seccion === "puestos" && <AltaPuesto />}
    {seccion === "preguntas" && <GestionPreguntas />}
    {seccion === "opciones-respuesta" && <GestionOpciones />}
  </Layout>;
}

function ImportarCandidatos() {
  const [archivo, setArchivo] = useState<File | null>(null);
  const [cargando, setCargando] = useState(false);
  const [error, setError] = useState("");
  const [resultado, setResultado] = useState<null | { idImportacion: number; cantidadCreados: number; cantidadActualizados: number; cantidadEliminados: number; cantidadRechazados: number; rechazos: { nroFila: number; motivo: string }[] }>(null);
  async function enviar(e: FormEvent) {
    e.preventDefault(); setError(""); setResultado(null);
    if (!archivo) { setError("Seleccioná un archivo CSV."); return; }
    if (!archivo.name.toLowerCase().endsWith(".csv")) { setError("El archivo debe tener extensión .csv."); return; }
    if (archivo.size > 1024 * 1024) { setError("El archivo no puede superar 1 MiB."); return; }
    const form = new FormData(); form.append("archivo", archivo); setCargando(true);
    try { setResultado(await apiJson<{ idImportacion: number; cantidadCreados: number; cantidadActualizados: number; cantidadEliminados: number; cantidadRechazados: number; rechazos: { nroFila: number; motivo: string }[] }>("/api/candidatos/importar", { method: "POST", body: form })); setArchivo(null); const input = document.getElementById("archivo-candidatos") as HTMLInputElement | null; if (input) input.value = ""; }
    catch (e: unknown) { setError(mensajeDeError(e, "No se pudo importar el archivo.")); }
    finally { setCargando(false); }
  }
  return <section className={styles.panel}>
    <div className={styles.panelTitulo}><div><h2>Importar archivo CSV</h2><p>El sistema procesa altas, actualizaciones y bajas lógicas.</p></div><span className={styles.pildora}>CSV · UTF-8</span></div>
    <div className={styles.detalle}><strong>Formato requerido</strong><p>Separador punto y coma (;), 11 columnas, máximo 1 MiB. No utilices datos personales reales para las pruebas.</p><code>Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado</code></div>
    <form onSubmit={enviar} className={styles.formulario}>
      <label className={styles.label} htmlFor="archivo-candidatos">Archivo de candidatos</label>
      <input id="archivo-candidatos" className={styles.inputArchivo} type="file" accept=".csv,text/csv" onChange={e => setArchivo(e.target.files?.[0] ?? null)} />
      {archivo && <p className={styles.ayuda}>Seleccionado: {archivo.name} · {(archivo.size / 1024).toFixed(1)} KB</p>}
      {error && <Aviso>{error}</Aviso>}
      <button className={styles.botonPrimario} disabled={cargando || !archivo}>{cargando ? "Procesando archivo…" : "Importar candidatos"}</button>
    </form>
    {resultado && <div className={styles.resultado}><Aviso tipo="exito">Importación procesada. Identificador: {resultado.idImportacion}.</Aviso>
      <div className={styles.metricas}><Metrica label="Creados" valor={resultado.cantidadCreados}/><Metrica label="Actualizados" valor={resultado.cantidadActualizados}/><Metrica label="Eliminados" valor={resultado.cantidadEliminados}/><Metrica label="Rechazados" valor={resultado.cantidadRechazados}/></div>
      {resultado.rechazos?.length > 0 && <div className={styles.tablaWrap}><h3>Filas rechazadas</h3><table><thead><tr><th>Fila</th><th>Motivo</th></tr></thead><tbody>{resultado.rechazos.map((r, i) => <tr key={`${r.nroFila}-${i}`}><td>{r.nroFila}</td><td>{r.motivo}</td></tr>)}</tbody></table></div>}
    </div>}
  </section>;
}

function Metrica({ label, valor }: { label: string; valor: number }) { return <div className={styles.metrica}><strong>{valor}</strong><span>{label}</span></div>; }

function AltaPuesto() {
  const { competencias, error: errorCatalogo } = useCatalogos();
  const [codigo, setCodigo] = useState(""); const [nombre, setNombre] = useState(""); const [descripcion, setDescripcion] = useState(""); const [empresa, setEmpresa] = useState("");
  const [requisitos, setRequisitos] = useState<{ codigoCompetencia: string; puntajeMinimo: string }[]>([{ codigoCompetencia: "", puntajeMinimo: "" }]);
  const [guardando, setGuardando] = useState(false); const [error, setError] = useState(""); const [exito, setExito] = useState("");
  function cambiarReq(i: number, campo: "codigoCompetencia" | "puntajeMinimo", valor: string) { setRequisitos(prev => prev.map((r, n) => n === i ? { ...r, [campo]: valor } : r)); }
  function agregarReq() { setRequisitos(prev => [...prev, { codigoCompetencia: "", puntajeMinimo: "" }]); }
  async function enviar(e: FormEvent) {
    e.preventDefault(); setError(""); setExito("");
    if (requisitos.some(r => !r.codigoCompetencia || r.puntajeMinimo === "" || Number(r.puntajeMinimo) < 0 || Number(r.puntajeMinimo) > 10)) { setError("Completá cada competencia y asigná un puntaje mínimo entre 0 y 10."); return; }
    if (new Set(requisitos.map(r => r.codigoCompetencia)).size !== requisitos.length) { setError("No podés repetir una competencia en los requisitos."); return; }
    setGuardando(true);
    try { await apiJson("/api/puestos", { method: "POST", ...cuerpoJson({ codigo: codigo.trim(), nombre: nombre.trim(), descripcion: descripcion.trim(), empresa: empresa.trim(), requisitos: requisitos.map(r => ({ codigoCompetencia: r.codigoCompetencia, puntajeMinimo: Number(r.puntajeMinimo) })) }) }); setExito(`El puesto ${codigo.trim()} se registró correctamente.`); setCodigo(""); setNombre(""); setDescripcion(""); setEmpresa(""); setRequisitos([{ codigoCompetencia: "", puntajeMinimo: "" }]); }
    catch (e: unknown) { setError(mensajeDeError(e, "No se pudo registrar el puesto.")); }
    finally { setGuardando(false); }
  }
  return <section className={styles.panel}><div className={styles.panelTitulo}><div><h2>Datos del puesto</h2><p>Todos los campos son obligatorios. Debés asociar al menos una competencia vigente.</p></div></div>
    {errorCatalogo && <Aviso>{errorCatalogo}</Aviso>}
    <form onSubmit={enviar} className={styles.formulario}>
      <div className={styles.grilla}><Campo label="Código" value={codigo} onChange={setCodigo} maxLength={50} required/><Campo label="Nombre" value={nombre} onChange={setNombre} maxLength={100} required/><Campo label="Empresa" value={empresa} onChange={setEmpresa} maxLength={100} required/><label className={styles.campo}><span>Descripción</span><textarea value={descripcion} onChange={e => setDescripcion(e.target.value)} maxLength={500} required rows={3}/></label></div>
      <div className={styles.subtituloSeccion}><div><h3>Competencias requeridas</h3><p>Indicá el puntaje mínimo para cada competencia.</p></div><button type="button" className={styles.botonSecundario} onClick={agregarReq}>+ Agregar competencia</button></div>
      {requisitos.map((r, i) => <div className={styles.filaRequisito} key={i}><label className={styles.campo}><span>Competencia</span><select value={r.codigoCompetencia} onChange={e => cambiarReq(i, "codigoCompetencia", e.target.value)} required><option value="">Seleccionar…</option>{competencias.map(c => <option key={c.codigo} value={c.codigo}>{c.nombre} ({c.codigo})</option>)}</select></label><Campo label="Puntaje mínimo (0–10)" value={r.puntajeMinimo} onChange={v => cambiarReq(i, "puntajeMinimo", v)} type="number" min="0" max="10" step="0.0001" required/><button type="button" className={styles.botonTexto} disabled={requisitos.length === 1} onClick={() => setRequisitos(prev => prev.filter((_, n) => n !== i))}>Quitar</button></div>)}
      {error && <Aviso>{error}</Aviso>}{exito && <Aviso tipo="exito">{exito}</Aviso>}
      <div className={styles.acciones}><button className={styles.botonPrimario} disabled={guardando || competencias.length === 0}>{guardando ? "Guardando…" : "Registrar puesto"}</button></div>
    </form>
  </section>;
}

function Campo({ label, value, onChange, type = "text", required = false, maxLength, min, max, step }: { label: string; value: string; onChange: (v: string) => void; type?: string; required?: boolean; maxLength?: number; min?: string; max?: string; step?: string }) { return <label className={styles.campo}><span>{label}</span><input type={type} value={value} onChange={e => onChange(e.target.value)} required={required} maxLength={maxLength} min={min} max={max} step={step}/></label>; }

function GestionPreguntas() {
  const { competencias, opciones, error: errorCatalogo } = useCatalogos();
  const [fCompetencia, setFCompetencia] = useState(""); const [fFactor, setFFactor] = useState(""); const [fNombre, setFNombre] = useState("");
  const [factores, setFactores] = useState<Factor[]>([]); const [preguntas, setPreguntas] = useState<Pregunta[]>([]); const [busco, setBusco] = useState(false); const [error, setError] = useState("");
  const [modo, setModo] = useState<"nuevo" | "editar" | null>(null); const [detalle, setDetalle] = useState<PreguntaDetalle | null>(null); const [guardando, setGuardando] = useState(false); const [mensaje, setMensaje] = useState("");
  const [codigoCompetencia, setCodigoCompetencia] = useState(""); const [codigoFactor, setCodigoFactor] = useState(""); const [nombre, setNombre] = useState(""); const [enunciado, setEnunciado] = useState(""); const [descripcion, setDescripcion] = useState(""); const [idOpcion, setIdOpcion] = useState(""); const [items, setItems] = useState<Item[]>([]); const [ponderaciones, setPonderaciones] = useState<Record<number, string>>({});
  const factoresFormulario = useMemo(() => factores, [factores]);

  async function cargarFactores(codigo: string) { setCodigoCompetencia(codigo); setCodigoFactor(""); setItems([]); setPonderaciones({}); if (!codigo) { setFactores([]); return; } try { setFactores(await apiJson<Factor[]>(`/api/preguntas/factores?${new URLSearchParams({ codigoCompetencia: codigo })}`)); } catch (e: unknown) { setError(mensajeDeError(e)); } }
  async function buscar(e: FormEvent) { e.preventDefault(); setError(""); setMensaje(""); if (!fCompetencia.trim() && !fFactor.trim() && !fNombre.trim()) { setError("Ingresá al menos un filtro para buscar preguntas."); return; } setBusco(true); try { const q = new URLSearchParams({ competencia: fCompetencia, factor: fFactor, nombrePregunta: fNombre }); setPreguntas(await apiJson<Pregunta[]>(`/api/preguntas?${q}`)); } catch (e: unknown) { setError(mensajeDeError(e)); } finally { setBusco(false); } }
  function limpiarFormulario() { setModo(null); setDetalle(null); setCodigoCompetencia(""); setCodigoFactor(""); setNombre(""); setEnunciado(""); setDescripcion(""); setIdOpcion(""); setItems([]); setPonderaciones({}); setError(""); }
  async function iniciarEdicion(id: number) { setError(""); setMensaje(""); try { const d = await apiJson<PreguntaDetalle>(`/api/preguntas/${id}`); setDetalle(d); setModo("editar"); setCodigoCompetencia(d.codigoCompetencia); setCodigoFactor(d.codigoFactor); setNombre(d.nombre); setEnunciado(d.enunciado); setDescripcion(d.descripcion ?? ""); setIdOpcion(String(d.idOpcionRespuesta)); const is = await apiJson<Item[]>(`/api/preguntas/opciones-respuesta/${d.idOpcionRespuesta}/items`); setItems(is); setPonderaciones(Object.fromEntries(d.ponderaciones.map(p => [p.idItem, String(p.ponderacion ?? "")]))); const fs = await apiJson<Factor[]>(`/api/preguntas/factores?${new URLSearchParams({ codigoCompetencia: d.codigoCompetencia })}`); setFactores(fs); } catch (e: unknown) { setError(mensajeDeError(e, "No se pudo cargar la pregunta.")); } }
  async function seleccionarOpcion(id: string) { setIdOpcion(id); setPonderaciones({}); if (!id) { setItems([]); return; } try { const is = await apiJson<Item[]>(`/api/preguntas/opciones-respuesta/${id}/items`); setItems(is); } catch (e: unknown) { setError(mensajeDeError(e)); } }
  async function guardar(e: FormEvent) { e.preventDefault(); setError(""); setMensaje(""); const valores = items.map(i => Number(ponderaciones[i.idItem])); if (items.length === 0 || valores.some(v => !Number.isFinite(v) || v < 0 || v > 10) || Math.abs(valores.reduce((a, b) => a + b, 0) - 10) > 0.0000001) { setError("Asigná una ponderación entre 0 y 10 a cada ítem. La suma debe ser exactamente 10."); return; } setGuardando(true); const base = { codigoCompetencia, codigoFactor, nombre: nombre.trim(), enunciado: enunciado.trim(), descripcion: descripcion.trim() || null, idOpcionRespuesta: Number(idOpcion), ponderaciones: items.map(i => ({ idItem: i.idItem, ponderacion: Number(ponderaciones[i.idItem]) })) }; try { if (modo === "editar" && detalle) { await apiFetch(`/api/preguntas/${detalle.idPregunta}`, { method: "PUT", ...cuerpoJson({ ...base, idPregunta: detalle.idPregunta }) }); setMensaje("La pregunta se modificó correctamente."); } else { await apiJson("/api/preguntas", { method: "POST", ...cuerpoJson(base) }); setMensaje("La pregunta se creó correctamente."); } limpiarFormulario(); } catch (e: unknown) { setError(mensajeDeError(e, "No se pudo guardar la pregunta.")); } finally { setGuardando(false); } }
  async function eliminar(id: number) { if (!window.confirm("¿Querés eliminar esta pregunta? Esta acción no se puede deshacer.")) return; setError(""); try { await apiFetch(`/api/preguntas/${id}`, { method: "DELETE" }); setPreguntas(prev => prev.filter(p => p.idPregunta !== id)); setMensaje("La pregunta se eliminó correctamente."); } catch (e: unknown) { setError(mensajeDeError(e)); } }
  return <div className={styles.apilado}>
    <section className={styles.panel}><div className={styles.panelTitulo}><div><h2>Buscar preguntas</h2><p>Completá al menos uno de los filtros.</p></div></div>
      {errorCatalogo && <Aviso>{errorCatalogo}</Aviso>}
      <form onSubmit={buscar} className={styles.formulario}><div className={styles.grillaTres}><label className={styles.campo}><span>Competencia</span><input value={fCompetencia} onChange={e => setFCompetencia(e.target.value)} maxLength={150} placeholder="Nombre o código"/></label><label className={styles.campo}><span>Factor</span><input value={fFactor} onChange={e => setFFactor(e.target.value)} maxLength={150} placeholder="Nombre o código"/></label><label className={styles.campo}><span>Nombre de pregunta</span><input value={fNombre} onChange={e => setFNombre(e.target.value)} maxLength={100} placeholder="Buscar por nombre"/></label></div>
        {error && <Aviso>{error}</Aviso>}{mensaje && <Aviso tipo="exito">{mensaje}</Aviso>}
        <div className={styles.acciones}><button className={styles.botonPrimario} disabled={busco}>{busco ? "Buscando…" : "Buscar"}</button><button type="button" className={styles.botonSecundario} onClick={() => { setFCompetencia(""); setFFactor(""); setFNombre(""); setPreguntas([]); }}>Limpiar</button><button type="button" className={styles.botonSecundario} onClick={() => { limpiarFormulario(); setModo("nuevo"); }}>+ Nueva pregunta</button></div>
      </form>
      {preguntas.length > 0 ? <TablaPreguntas preguntas={preguntas} editar={iniciarEdicion} eliminar={eliminar}/> : <p className={styles.vacio}>No hay resultados para mostrar. Realizá una búsqueda para consultar el catálogo.</p>}
    </section>
    {modo && <section className={styles.panel}><div className={styles.panelTitulo}><div><h2>{modo === "nuevo" ? "Crear pregunta" : `Modificar pregunta #${detalle?.idPregunta}`}</h2><p>Las ponderaciones de todos los ítems deben sumar 10 puntos.</p></div><button className={styles.botonTexto} type="button" onClick={limpiarFormulario}>Cerrar</button></div>
      <form onSubmit={guardar} className={styles.formulario}><div className={styles.grilla}><label className={styles.campo}><span>Competencia</span><select value={codigoCompetencia} onChange={e => cargarFactores(e.target.value)} disabled={modo === "editar"} required><option value="">Seleccionar…</option>{competencias.map(c => <option key={c.codigo} value={c.codigo}>{c.nombre}</option>)}</select></label><label className={styles.campo}><span>Factor</span><select value={codigoFactor} onChange={e => setCodigoFactor(e.target.value)} disabled={modo === "editar"} required><option value="">Seleccionar…</option>{factoresFormulario.map(f => <option key={f.codigo} value={f.codigo}>{f.nombre}</option>)}</select></label><Campo label="Nombre" value={nombre} onChange={setNombre} maxLength={100} required/><label className={styles.campo}><span>Enunciado</span><textarea value={enunciado} onChange={e => setEnunciado(e.target.value)} maxLength={500} required rows={3}/></label><label className={styles.campo}><span>Descripción (opcional)</span><textarea value={descripcion} onChange={e => setDescripcion(e.target.value)} maxLength={500} rows={2}/></label><label className={styles.campo}><span>Opción de respuesta</span><select value={idOpcion} onChange={e => seleccionarOpcion(e.target.value)} required><option value="">Seleccionar…</option>{opciones.map(o => <option key={o.idOpcionRespuesta} value={o.idOpcionRespuesta}>{o.nombre}</option>)}</select></label></div>
        {items.length > 0 && <div className={styles.detalle}><strong>Ponderación por respuesta</strong><p>La suma debe ser exactamente 10. Se admiten hasta cuatro decimales.</p>{items.map(item => <div className={styles.filaPonderacion} key={item.idItem}><span>{item.descripcion}</span><label className={styles.campo}><span>Puntos</span><input type="number" min="0" max="10" step="0.0001" value={ponderaciones[item.idItem] ?? ""} onChange={e => setPonderaciones(prev => ({ ...prev, [item.idItem]: e.target.value }))} required/></label></div>)}<p className={styles.total}>Total: {items.reduce((s, i) => s + (Number(ponderaciones[i.idItem]) || 0), 0).toFixed(4)} / 10</p></div>}
        {error && <Aviso>{error}</Aviso>}<div className={styles.acciones}><button className={styles.botonPrimario} disabled={guardando || !items.length}>{guardando ? "Guardando…" : "Guardar pregunta"}</button><button type="button" className={styles.botonSecundario} onClick={limpiarFormulario}>Cancelar</button></div>
      </form>
    </section>}
  </div>;
}

function TablaPreguntas({ preguntas, editar, eliminar }: { preguntas: Pregunta[]; editar: (id: number) => void; eliminar: (id: number) => void }) { return <div className={styles.tablaWrap}><table><thead><tr><th>Nombre</th><th>Enunciado</th><th>Competencia</th><th>Factor</th><th>Acciones</th></tr></thead><tbody>{preguntas.map(p => <tr key={p.idPregunta}><td>{p.nombre}</td><td>{p.enunciado}</td><td>{p.competencia}</td><td>{p.factor}</td><td><div className={styles.accionesTabla}><button type="button" className={styles.botonTexto} onClick={() => editar(p.idPregunta)}>Editar</button><button type="button" className={styles.botonPeligro} onClick={() => eliminar(p.idPregunta)}>Eliminar</button></div></td></tr>)}</tbody></table></div>; }

function GestionOpciones() {
  const [nombreFiltro, setNombreFiltro] = useState(""); const [opciones, setOpciones] = useState<Opcion[]>([]); const [detalle, setDetalle] = useState<OpcionDetalle | null>(null); const [error, setError] = useState(""); const [mensaje, setMensaje] = useState(""); const [cargando, setCargando] = useState(false); const [modoAlta, setModoAlta] = useState(false);
  const [errorAlta, setErrorAlta] = useState("");
  const [nombre, setNombre] = useState(""); const [descripcion, setDescripcion] = useState(""); const [items, setItems] = useState(["", ""]); const [guardando, setGuardando] = useState(false);
  async function buscar(e?: FormEvent) { e?.preventDefault(); setError(""); setCargando(true); try { setOpciones(await apiJson<Opcion[]>(`/api/opciones-respuesta?${new URLSearchParams({ nombre: nombreFiltro })}`)); setDetalle(null); } catch (e: unknown) { setError(mensajeDeError(e)); } finally { setCargando(false); } }
  async function verDetalle(id: number) { setError(""); try { setDetalle(await apiJson<OpcionDetalle>(`/api/opciones-respuesta/${id}`)); } catch (e: unknown) { setError(mensajeDeError(e)); } }
  async function crear(e: FormEvent) { e.preventDefault(); setErrorAlta(""); setMensaje(""); const textos = items.map(i => i.trim()); if (textos.length < 2 || textos.some(i => !i) || new Set(textos.map(i => i.toLocaleLowerCase())).size !== textos.length) { setErrorAlta("Ingresá al menos dos ítems, sin descripciones vacías ni repetidas."); return; } setGuardando(true); try { const nueva = await apiJson<OpcionDetalle>("/api/opciones-respuesta", { method: "POST", ...cuerpoJson({ nombre: nombre.trim(), descripcion: descripcion.trim(), items: textos.map((descripcion, i) => ({ ordenVisualizacion: i + 1, descripcion })) }) }); setMensaje(`La opción “${nueva.nombre}” se creó correctamente.`); setModoAlta(false); setNombre(""); setDescripcion(""); setItems(["", ""]); await buscar(); setDetalle(nueva); } catch (e: unknown) { setErrorAlta(mensajeDeError(e)); } finally { setGuardando(false); } }
  return <div className={styles.apilado}><section className={styles.panel}><div className={styles.panelTitulo}><div><h2>Consultar opciones</h2><p>Buscá por nombre o dejá el campo vacío para listar las opciones vigentes.</p></div><button type="button" className={styles.botonPrimario} onClick={() => { setModoAlta(true); setDetalle(null); setError(""); setErrorAlta(""); }}>+ Nueva opción</button></div>
    <form onSubmit={buscar} className={styles.filaBusqueda}><label className={styles.campo}><span>Nombre de la opción</span><input value={nombreFiltro} onChange={e => setNombreFiltro(e.target.value)} maxLength={100} placeholder="Ej. Escala de acuerdo"/></label><button className={styles.botonSecundario} disabled={cargando}>{cargando ? "Buscando…" : "Buscar"}</button></form>
    {error && <Aviso>{error}</Aviso>}{mensaje && <Aviso tipo="exito">{mensaje}</Aviso>}
    {opciones.length > 0 ? <div className={styles.listaOpciones}>{opciones.map(o => <button type="button" key={o.idOpcionRespuesta} className={`${styles.opcionFila} ${detalle?.idOpcionRespuesta === o.idOpcionRespuesta ? styles.opcionActiva : ""}`} onClick={() => verDetalle(o.idOpcionRespuesta)}><span><strong>{o.nombre}</strong><small>{o.descripcion}</small></span><span>Ver detalle →</span></button>)}</div> : <p className={styles.vacio}>No hay opciones cargadas. Realizá una búsqueda.</p>}
    {detalle && <div className={styles.detalle}><h3>{detalle.nombre}</h3><p>{detalle.descripcion}</p><strong>Ítems de respuesta</strong><ol className={styles.itemsLista}>{detalle.items.slice().sort((a, b) => a.ordenVisualizacion - b.ordenVisualizacion).map(i => <li key={i.idItem}>{i.descripcion}</li>)}</ol></div>}
  </section>
  {modoAlta && <section className={styles.panel}><div className={styles.panelTitulo}><div><h2>Nueva opción de respuesta</h2><p>Los ítems se guardan en el orden en que aparecen.</p></div><button type="button" className={styles.botonTexto} onClick={() => { setModoAlta(false); setErrorAlta(""); }}>Cerrar</button></div>
    <form onSubmit={crear} className={styles.formulario}><div className={styles.grilla}><Campo label="Nombre" value={nombre} onChange={setNombre} maxLength={100} required/><label className={styles.campo}><span>Descripción</span><textarea value={descripcion} onChange={e => setDescripcion(e.target.value)} maxLength={500} required rows={3}/></label></div>
      <div className={styles.subtituloSeccion}><div><h3>Ítems de respuesta</h3><p>Como mínimo, necesitás dos ítems diferentes.</p></div><button type="button" className={styles.botonSecundario} onClick={() => setItems(prev => [...prev, ""])}>+ Agregar ítem</button></div>
      {items.map((item, i) => <div className={styles.filaItem} key={i}><span className={styles.numeroItem}>{i + 1}</span><label className={styles.campo}><span>Descripción del ítem</span><input value={item} onChange={e => setItems(prev => prev.map((v, n) => n === i ? e.target.value : v))} maxLength={100} required/></label><button type="button" className={styles.botonTexto} disabled={items.length <= 2} onClick={() => setItems(prev => prev.filter((_, n) => n !== i))}>Quitar</button></div>)}
      {errorAlta && <Aviso>{errorAlta}</Aviso>}<div className={styles.acciones}><button className={styles.botonPrimario} disabled={guardando}>{guardando ? "Guardando…" : "Crear opción"}</button><button type="button" className={styles.botonSecundario} onClick={() => { setModoAlta(false); setErrorAlta(""); }}>Cancelar</button></div>
    </form>
  </section>}</div>;
}
