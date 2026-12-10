"use client";

import { useCallback, useEffect, useRef, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import { apiJson, cerrarSesion, cuerpoJson } from "@/lib/api";
import { MarcoModulo, mensajeDeError } from "@/components/evaluaciones/MarcoModulo";
import marco from "@/components/evaluaciones/marco.module.css";
import styles from "./cuestionario.module.css";

type ItemOpcion = {
  id: number;
  descripcion: string;
};

type PreguntaBloque = {
  id: number;
  enunciado: string;
  items: ItemOpcion[];
  seleccion: number | null;
};

type VistaCuestionario = {
  estado: string;
  candidato: string;
  puesto: string;
  instrucciones: string | null;
  bloque: number | null;
  numero: number | null;
  total: number | null;
  preguntas: PreguntaBloque[];
  segundosRestantes: number;
  accesos: number;
  maximoAccesos: number;
  mensaje: string | null;
};

function formatearTiempo(segundos: number): string {
  const s = Math.max(0, Math.floor(segundos));
  const min = Math.floor(s / 60);
  const seg = s % 60;
  return `${min}:${String(seg).padStart(2, "0")}`;
}

function tituloParaVista(vista: VistaCuestionario | null, progresoGuardado: boolean): string {
  if (progresoGuardado) return "Cuestionario – Progreso guardado";
  if (vista?.estado === "ACTIVO") return "Cuestionario – Instrucciones";
  if (vista?.estado === "REANUDAR") return "Cuestionario – Reanudación";
  if (vista?.estado === "EN_PROCESO") return "Completar cuestionario";
  return "Cuestionario";
}

function ContenidoCuestionario() {
  const router = useRouter();
  const [vista, setVista] = useState<VistaCuestionario | null>(null);
  const [cargandoInicial, setCargandoInicial] = useState(true);
  const [ocupado, setOcupado] = useState(false);
  const [error, setError] = useState("");
  const [mostrarReintentar, setMostrarReintentar] = useState(false);
  const [progresoGuardado, setProgresoGuardado] = useState(false);

  const [selecciones, setSelecciones] = useState<Record<number, number>>({});
  const [faltantes, setFaltantes] = useState<number[]>([]);
  const [segundosRestantes, setSegundosRestantes] = useState(0);

  const limiteRef = useRef(0);
  const ultimoControlRef = useRef(0);
  const ocupadoRef = useRef(false);

  const aplicarVista = useCallback((v: VistaCuestionario) => {
    setVista(v);
    const ahora = performance.now();
    limiteRef.current = ahora + Math.max(0, v.segundosRestantes) * 1000;
    ultimoControlRef.current = ahora;
    setSegundosRestantes(Math.max(0, Math.ceil(v.segundosRestantes)));

    const inicial: Record<number, number> = {};
    for (const p of v.preguntas ?? []) {
      if (p.seleccion !== null && p.seleccion !== undefined) {
        inicial[p.id] = p.seleccion;
      }
    }
    setSelecciones(inicial);
    setFaltantes([]);
    setError("");
    setMostrarReintentar(false);
  }, []);

  // Carga inicial del estado del cuestionario al ingresar con sesión de candidato.
  useEffect(() => {
    let activo = true;
    ocupadoRef.current = true;
    apiJson<VistaCuestionario>("/api/cuestionario/estado", {
      method: "POST",
      ...cuerpoJson({}),
    })
      .then((v) => {
        if (!activo) return;
        aplicarVista(v);
      })
      .catch((err: unknown) => {
        if (!activo) return;
        setError(mensajeDeError(err, "No se pudo consultar el estado del cuestionario."));
        setMostrarReintentar(true);
      })
      .finally(() => {
        if (!activo) return;
        ocupadoRef.current = false;
        setCargandoInicial(false);
      });

    return () => {
      activo = false;
    };
  }, [aplicarVista]);

  // Temporizador en tiempo real con resincronización al llegar a 0:00.
  useEffect(() => {
    if (progresoGuardado || vista?.estado !== "EN_PROCESO") return;
    let activo = true;
    const bloqueActual = vista.bloque;

    const intervalo = window.setInterval(() => {
      const restantes = Math.max(0, Math.ceil((limiteRef.current - performance.now()) / 1000));
      setSegundosRestantes(restantes);

      if (
        !ocupadoRef.current &&
        restantes === 0 &&
        performance.now() - ultimoControlRef.current > 1500
      ) {
        ultimoControlRef.current = performance.now();
        ocupadoRef.current = true;
        setOcupado(true);
        apiJson<VistaCuestionario>("/api/cuestionario/estado", {
          method: "POST",
          ...cuerpoJson({}),
        })
          .then((v) => {
            if (!activo) return;
            if (v.estado !== "EN_PROCESO" || v.bloque !== bloqueActual) {
              aplicarVista(v);
            } else {
              const ahora = performance.now();
              limiteRef.current = ahora + Math.max(0, v.segundosRestantes) * 1000;
              setSegundosRestantes(Math.max(0, Math.ceil(v.segundosRestantes)));
            }
          })
          .catch((err: unknown) => {
            if (!activo) return;
            setError(mensajeDeError(err, "No se pudo verificar el estado del cuestionario."));
            setMostrarReintentar(true);
          })
          .finally(() => {
            if (!activo) return;
            ocupadoRef.current = false;
            setOcupado(false);
          });
      }
    }, 500);

    return () => {
      activo = false;
      window.clearInterval(intervalo);
    };
  }, [aplicarVista, progresoGuardado, vista?.bloque, vista?.estado]);

  async function ejecutarAccion(fn: () => Promise<void>) {
    if (ocupadoRef.current) return;
    ocupadoRef.current = true;
    setOcupado(true);
    setError("");
    try {
      await fn();
    } catch (err: unknown) {
      setError(
        mensajeDeError(
          err,
          "No se pudo completar la operación. Consultá el estado antes de repetir.",
        ),
      );
      setMostrarReintentar(true);
    } finally {
      ocupadoRef.current = false;
      setOcupado(false);
    }
  }

  function seleccionarOpcion(idPregunta: number, idItem: number) {
    setSelecciones((prev) => ({ ...prev, [idPregunta]: idItem }));
    setFaltantes((prev) => prev.filter((id) => id !== idPregunta));
  }

  function armarEnvio(validarTodas: boolean) {
    if (!vista || vista.bloque === null) return null;
    const preguntas = vista.preguntas ?? [];
    const respuestas: { pregunta: number; item: number }[] = [];
    const sinResponder: number[] = [];

    for (const p of preguntas) {
      const elegido = selecciones[p.id];
      if (elegido !== undefined) {
        respuestas.push({ pregunta: p.id, item: elegido });
      } else {
        sinResponder.push(p.id);
      }
    }

    if (validarTodas && sinResponder.length > 0) {
      setFaltantes(sinResponder);
      setError("Respondé todas las preguntas del bloque.");
      const primerId = sinResponder[0];
      document.getElementById(`preg-${primerId}-op-0`)?.focus();
      return null;
    }

    setFaltantes([]);
    return { bloque: vista.bloque, respuestas };
  }

  function iniciarOReanudar() {
    if (!vista) return;
    const texto =
      vista.estado === "ACTIVO"
        ? "¿Confirmás el inicio del cuestionario?"
        : "¿Confirmás la reanudación del cuestionario?";
    if (!window.confirm(texto)) return;

    void ejecutarAccion(async () => {
      const v = await apiJson<VistaCuestionario>("/api/cuestionario/iniciar", {
        method: "POST",
        ...cuerpoJson({}),
      });
      aplicarVista(v);
    });
  }

  function confirmarBloque(e: FormEvent) {
    e.preventDefault();
    if (!vista || ocupadoRef.current) return;
    const envio = armarEnvio(true);
    if (!envio) return;

    const esUltimo = vista.numero !== null && vista.total !== null && vista.numero === vista.total;
    if (esUltimo && !window.confirm("¿Confirmás la finalización? No podrás modificar tus respuestas.")) {
      return;
    }

    void ejecutarAccion(async () => {
      const v = await apiJson<VistaCuestionario>("/api/cuestionario/confirmar", {
        method: "POST",
        ...cuerpoJson(envio),
      });
      aplicarVista(v);
    });
  }

  function guardarYSalir() {
    if (ocupadoRef.current) return;
    if (!window.confirm("¿Guardar las respuestas seleccionadas y salir?")) return;
    const envio = armarEnvio(false);
    if (!envio) return;

    void ejecutarAccion(async () => {
      const v = await apiJson<VistaCuestionario>("/api/cuestionario/guardar-salir", {
        method: "POST",
        ...cuerpoJson(envio),
      });
      if (v.mensaje === "Progreso guardado.") {
        await cerrarSesion().catch(() => {});
        setVista(v);
        setProgresoGuardado(true);
        setError("");
        setMostrarReintentar(false);
      } else {
        aplicarVista(v);
      }
    });
  }

  function consultarEstado() {
    if (
      vista?.estado === "EN_PROCESO" &&
      !window.confirm("Consultar el estado puede descartar selecciones aún no guardadas. ¿Continuar?")
    ) {
      return;
    }
    void ejecutarAccion(async () => {
      const v = await apiJson<VistaCuestionario>("/api/cuestionario/estado", {
        method: "POST",
        ...cuerpoJson({}),
      });
      aplicarVista(v);
    });
  }

  async function cerrarYSalir(recargar = false) {
    if (ocupadoRef.current) return;
    ocupadoRef.current = true;
    setOcupado(true);
    try {
      await cerrarSesion();
    } catch {
      // Si la sesión ya venció o fue cerrada, continuamos con la salida.
    } finally {
      ocupadoRef.current = false;
      setOcupado(false);
      if (recargar) {
        window.location.reload();
      } else {
        router.push("/");
      }
    }
  }

  const tiempoCritico = segundosRestantes <= 300;
  const esUltimoBloque =
    vista?.numero !== null &&
    vista?.numero !== undefined &&
    vista?.total !== null &&
    vista?.total !== undefined &&
    vista.numero === vista.total;

  return (
    <section className={marco.panel}>
      <p className={marco.eyebrow}>CU026</p>
      <h1 className={marco.titulo}>{tituloParaVista(vista, progresoGuardado)}</h1>
      {vista && (
        <p className={styles.identidad}>
          {vista.candidato} · {vista.puesto}
        </p>
      )}

      {error && (
        <p className={marco.mensajeError} role="alert">
          {error}
        </p>
      )}

      {cargandoInicial && <p className={marco.muted}>Cargando cuestionario...</p>}

      {!cargandoInicial && progresoGuardado && (
        <div>
          <p className={marco.mensajeOk} role="status">
            Progreso guardado correctamente. Podrás retomar desde este bloque mientras dispongas de
            tiempo y accesos habilitados.
          </p>
          <div className={marco.acciones}>
            <button
              type="button"
              className={marco.btn}
              onClick={() => window.location.reload()}
              disabled={ocupado}
            >
              Volver a ingresar
            </button>
            <button
              type="button"
              className={marco.btnPrimary}
              onClick={() => router.push("/")}
              disabled={ocupado}
            >
              Ir al inicio
            </button>
          </div>
        </div>
      )}

      {!cargandoInicial &&
        !progresoGuardado &&
        vista &&
        (vista.estado === "ACTIVO" || vista.estado === "REANUDAR") && (
          <div>
            <h2 className={styles.subtitulo}>
              {vista.estado === "ACTIVO" ? "Instrucciones" : "Continuar cuestionario"}
            </h2>
            <p className={styles.instrucciones}>
              {vista.estado === "ACTIVO"
                ? vista.instrucciones || "Leé atentamente cada pregunta antes de responder."
                : `Se conservarán las preguntas y respuestas previamente guardadas. Continuarás en el bloque ${vista.numero ?? 1}.`}
            </p>
            <p className={styles.condiciones}>
              Tiempo disponible: {Math.ceil(vista.segundosRestantes / 60)} min. Accesos utilizados:{" "}
              {vista.accesos} de {vista.maximoAccesos}.
            </p>
            <div className={marco.acciones}>
              <button
                type="button"
                className={marco.btn}
                onClick={() => cerrarYSalir(false)}
                disabled={ocupado}
              >
                Cancelar
              </button>
              <button
                type="button"
                className={marco.btnPrimary}
                onClick={iniciarOReanudar}
                disabled={ocupado}
              >
                {ocupado ? "Cargando..." : "Aceptar"}
              </button>
            </div>
          </div>
        )}

      {!cargandoInicial && !progresoGuardado && vista?.estado === "EN_PROCESO" && (
        <div>
          <div className={styles.progreso}>
            <strong className={styles.bloqueEtiqueta}>
              Bloque {vista.numero ?? 1} de {vista.total ?? 1}
            </strong>
            <span
              className={`${styles.temporizador} ${tiempoCritico ? styles.temporizadorAlerta : ""}`}
              aria-live="off"
            >
              Tiempo restante: {formatearTiempo(segundosRestantes)}
            </span>
          </div>

          <progress
            className={styles.avance}
            max={Math.max(1, vista.total ?? 1)}
            value={Math.max(0, (vista.numero ?? 1) - 1)}
          />

          <form onSubmit={confirmarBloque}>
            <div className={styles.listaPreguntas}>
              {(vista.preguntas ?? []).map((p, indice) => {
                const falta = faltantes.includes(p.id);
                return (
                  <fieldset
                    key={p.id}
                    className={`${styles.pregunta} ${falta ? styles.preguntaFalta : ""}`}
                  >
                    <legend className={styles.enunciado}>
                      {indice + 1}. {p.enunciado}
                    </legend>
                    <div className={styles.opciones}>
                      {p.items.map((item, idxOp) => (
                        <label key={item.id} className={styles.opcion}>
                          <input
                            id={`preg-${p.id}-op-${idxOp}`}
                            type="radio"
                            name={`p-${p.id}`}
                            value={item.id}
                            className={styles.radio}
                            checked={selecciones[p.id] === item.id}
                            onChange={() => seleccionarOpcion(p.id, item.id)}
                            disabled={ocupado}
                          />
                          <span>{item.descripcion}</span>
                        </label>
                      ))}
                    </div>
                    {falta && <p className={styles.errorPregunta}>Debe responder esta pregunta.</p>}
                  </fieldset>
                );
              })}
            </div>

            <div className={marco.acciones}>
              <button
                type="button"
                className={marco.btn}
                onClick={guardarYSalir}
                disabled={ocupado}
              >
                Guardar y salir
              </button>
              <button type="submit" className={marco.btnPrimary} disabled={ocupado}>
                {ocupado ? "Enviando..." : esUltimoBloque ? "Finalizar" : "Siguiente"}
              </button>
            </div>
          </form>
        </div>
      )}

      {!cargandoInicial &&
        !progresoGuardado &&
        vista &&
        vista.estado !== "ACTIVO" &&
        vista.estado !== "REANUDAR" &&
        vista.estado !== "EN_PROCESO" && (
          <div>
            <p className={styles.estadoFinal} role="status">
              {vista.mensaje || "El cuestionario no está disponible."}
            </p>
            <div className={marco.acciones}>
              <button
                type="button"
                className={marco.btn}
                onClick={() => cerrarYSalir(true)}
                disabled={ocupado}
              >
                Ingresar con otro candidato
              </button>
              <button
                type="button"
                className={marco.btnPrimary}
                onClick={() => cerrarYSalir(false)}
                disabled={ocupado}
              >
                Salir
              </button>
            </div>
          </div>
        )}

      {mostrarReintentar && !progresoGuardado && (
        <div className={styles.reintentarWrap}>
          <button
            type="button"
            className={marco.btn}
            onClick={consultarEstado}
            disabled={ocupado}
          >
            Consultar estado
          </button>
        </div>
      )}
    </section>
  );
}

export function CuestionarioClient() {
  return (
    <MarcoModulo rolRequerido="CANDIDATO" etiquetaCu="CU026" titulo="Completar cuestionario">
      {() => <ContenidoCuestionario />}
    </MarcoModulo>
  );
}