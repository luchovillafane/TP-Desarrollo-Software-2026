"use client";

import { useEffect, useState, type FormEvent, type ReactNode } from "react";
import Link from "next/link";
import MenuLateral from "@/components/administracion/MenuLateral";
import {
  ApiError,
  cerrarSesion,
  consultarSesion,
  ingresarCandidato,
  ingresarConsultor,
  type Rol,
  type Sesion,
} from "@/lib/api";
import styles from "./marco.module.css";

export function mensajeDeError(
  error: unknown,
  fallback = "No se pudo completar la operación.",
): string {
  if (error instanceof ApiError) {
    const lista = error.detalle.errores?.map((e) => e.mensaje).filter(Boolean) ?? [];
    if (lista.length > 0) return lista.join("\n");
    return error.detalle.mensaje || fallback;
  }
  if (error instanceof Error && error.message) return error.message;
  return fallback;
}

type Props = {
  rolRequerido: Rol;
  etiquetaCu: string;
  titulo: string;
  children: (sesion: Sesion) => ReactNode;
};

export function MarcoModulo({ rolRequerido, etiquetaCu, titulo, children }: Props) {
  const [estado, setEstado] = useState<"cargando" | "autorizado" | "sin_sesion" | "rol_invalido">(
    "cargando",
  );
  const [sesion, setSesion] = useState<Sesion | null>(null);
  const [errorAcceso, setErrorAcceso] = useState("");
  const [enviando, setEnviando] = useState(false);

  const [usuario, setUsuario] = useState("");
  const [contrasenia, setContrasenia] = useState("");
  const [tipoDocumento, setTipoDocumento] = useState("DNI");
  const [nroDocumento, setNroDocumento] = useState("");
  const [clave, setClave] = useState("");

  useEffect(() => {
    let activo = true;
    consultarSesion()
      .then((s) => {
        if (!activo) return;
        setSesion(s);
        setEstado(s.rol === rolRequerido ? "autorizado" : "rol_invalido");
      })
      .catch((e: unknown) => {
        if (!activo) return;
        if (e instanceof ApiError && (e.status === 401 || e.status === 403)) {
          setEstado("sin_sesion");
        } else {
          setErrorAcceso(mensajeDeError(e, "No se pudo verificar la sesión."));
          setEstado("sin_sesion");
        }
      });
    return () => {
      activo = false;
    };
  }, [rolRequerido]);

  async function salir() {
    setEnviando(true);
    try {
      await cerrarSesion();
    } catch {
      // Si la sesión ya expiró en servidor, limpiamos el estado local igualmente.
    } finally {
      setSesion(null);
      setEstado("sin_sesion");
      setEnviando(false);
    }
  }

  async function manejarLogin(e: FormEvent) {
    e.preventDefault();
    setErrorAcceso("");
    setEnviando(true);
    try {
      if (rolRequerido === "CONSULTOR") {
        await ingresarConsultor(usuario.trim().toUpperCase(), contrasenia);
      } else {
        await ingresarCandidato(
          tipoDocumento,
          nroDocumento.trim().toUpperCase(),
          clave.trim().toUpperCase(),
        );
      }
      const s = await consultarSesion();
      setSesion(s);
      setContrasenia("");
      setClave("");
      setEstado(s.rol === rolRequerido ? "autorizado" : "rol_invalido");
    } catch (err: unknown) {
      setErrorAcceso(mensajeDeError(err, "No se pudo iniciar sesión."));
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className={styles.pagina}>
      <header className={styles.header}>
        <div className={styles.brand}>
          <span className={styles.logo} aria-hidden="true">
            27
          </span>
          <div>
            <strong>Gestión de Evaluaciones de Perfiles</strong>
            <small>Grupo 27 · UTN FRSF</small>
          </div>
        </div>

        <div className={styles.usuario}>
          {sesion && (
            <>
              <div>
                <strong>
                  {sesion.nombre || (sesion.rol === "CANDIDATO" ? "Candidato" : sesion.usuario)}
                </strong>
                <small>{sesion.rol === "CONSULTOR" ? "Perfil Consultor" : "Perfil Candidato"}</small>
              </div>
              <button
                type="button"
                className={styles.btnHeader}
                onClick={salir}
                disabled={enviando}
              >
                Cerrar sesión
              </button>
            </>
          )}
        </div>
      </header>

      <main className={`${styles.main} ${estado === "autorizado" && rolRequerido === "CONSULTOR" ? styles.mainConsultor : ""}`}>
        {estado === "cargando" && (
          <section className={styles.panel}>
            <p className={styles.muted}>Verificando sesión...</p>
          </section>
        )}

        {estado === "rol_invalido" && (
          <section className={styles.panelAcceso}>
            <p className={styles.eyebrow}>{etiquetaCu}</p>
            <h1 className={styles.titulo}>Acceso restringido</h1>
            <p className={styles.mensajeError}>
              Esta pantalla requiere perfil {rolRequerido === "CONSULTOR" ? "Consultor" : "Candidato"}.
            </p>
            <div className={styles.acciones}>
              <Link className={styles.linkBtn} href="/">
                Volver al inicio
              </Link>
              <button
                type="button"
                className={styles.btnPrimary}
                onClick={salir}
                disabled={enviando}
              >
                Cerrar sesión y cambiar perfil
              </button>
            </div>
          </section>
        )}

        {estado === "sin_sesion" && (
          <section className={styles.panelAcceso}>
            <p className={styles.eyebrow}>{etiquetaCu}</p>
            <h1 className={styles.titulo}>{titulo}</h1>
            <p className={styles.muted}>
              Iniciá sesión como {rolRequerido === "CONSULTOR" ? "consultor" : "candidato"} para
              continuar.
            </p>
            {errorAcceso && (
              <p className={styles.mensajeError} role="alert">
                {errorAcceso}
              </p>
            )}

            <form onSubmit={manejarLogin}>
              {rolRequerido === "CONSULTOR" ? (
                <>
                  <label className={styles.label} htmlFor="acceso-usuario">
                    Usuario
                  </label>
                  <input
                    id="acceso-usuario"
                    className={styles.input}
                    maxLength={15}
                    value={usuario}
                    onChange={(e) => setUsuario(e.target.value.toUpperCase())}
                    autoComplete="username"
                    required
                  />
                  <label className={styles.label} htmlFor="acceso-pass">
                    Contraseña
                  </label>
                  <input
                    id="acceso-pass"
                    className={styles.input}
                    type="password"
                    maxLength={20}
                    value={contrasenia}
                    onChange={(e) => setContrasenia(e.target.value)}
                    autoComplete="current-password"
                    required
                  />
                </>
              ) : (
                <>
                  <label className={styles.label} htmlFor="acceso-tipo-doc">
                    Tipo de documento
                  </label>
                  <select
                    id="acceso-tipo-doc"
                    className={styles.select}
                    value={tipoDocumento}
                    onChange={(e) => setTipoDocumento(e.target.value)}
                    required
                  >
                    <option value="DNI">DNI</option>
                    <option value="LE">LE</option>
                    <option value="LC">LC</option>
                    <option value="PP">Pasaporte</option>
                  </select>
                  <label className={styles.label} htmlFor="acceso-nro-doc">
                    Número de documento
                  </label>
                  <input
                    id="acceso-nro-doc"
                    className={styles.input}
                    maxLength={32}
                    value={nroDocumento}
                    onChange={(e) => setNroDocumento(e.target.value.toUpperCase())}
                    autoComplete="username"
                    required
                  />
                  <label className={styles.label} htmlFor="acceso-clave">
                    Clave de ingreso
                  </label>
                  <input
                    id="acceso-clave"
                    className={styles.input}
                    type="password"
                    minLength={8}
                    maxLength={8}
                    value={clave}
                    onChange={(e) => setClave(e.target.value.toUpperCase())}
                    autoComplete="current-password"
                    required
                  />
                </>
              )}

              <div className={styles.acciones}>
                <Link className={styles.linkBtn} href="/">
                  Inicio
                </Link>
                {rolRequerido === "CONSULTOR" && (
                  <Link className={styles.linkBtn} href="/cuestionario">
                    Ingresar como candidato
                  </Link>
                )}
                <button type="submit" className={styles.btnPrimary} disabled={enviando}>
                  {enviando ? "Ingresando..." : "Iniciar sesión"}
                </button>
              </div>
            </form>
          </section>
        )}

        {estado === "autorizado" && sesion && (
          rolRequerido === "CONSULTOR" ? (
            <div className={styles.layoutConsultor}>
              <MenuLateral />
              <div className={styles.contenidoConsultor}>{children(sesion)}</div>
            </div>
          ) : children(sesion)
        )}
      </main>

      <footer className={styles.footer}>Universidad Tecnológica Nacional · 2026</footer>
    </div>
  );
}