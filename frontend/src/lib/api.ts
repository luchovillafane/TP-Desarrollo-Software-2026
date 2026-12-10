// Importar desde componentes cliente. No guardar contrasenas, cookies ni CSRF en localStorage.
export type Rol = "CONSULTOR" | "CANDIDATO";
export type Sesion = { rol: Rol; usuario?: string; nombre?: string };
export type ErrorApi = { codigo?: string; mensaje?: string; errores?: { campo: string; mensaje: string }[] };
export class ApiError extends Error {
  constructor(public status: number, public detalle: ErrorApi) {
    super(detalle.mensaje || `Error HTTP ${status}`);
  }
}
async function comprobar(r: Response) {
  if (!r.ok) {
    let detalle: ErrorApi = {};
    try { detalle = await r.json(); } catch { /* respuesta sin JSON */ }
    throw new ApiError(r.status, detalle);
  }
  return r;
}
export async function apiFetch(ruta: string, opciones: RequestInit = {}): Promise<Response> {
  if (!ruta.startsWith("/") || ruta.startsWith("//")) throw new Error("Ruta relativa requerida");
  const headers = new Headers(opciones.headers);
  const metodo = (opciones.method || "GET").toUpperCase();
  if (!["GET", "HEAD", "OPTIONS"].includes(metodo)) {
    const t = await comprobar(await fetch("/backend/api/auth/csrf", { cache: "no-store", credentials: "same-origin" }));
    const csrf: { headerName: string; token: string } = await t.json();
    headers.set(csrf.headerName, csrf.token);
  }
  return comprobar(await fetch("/backend" + ruta, { ...opciones, headers, credentials: "same-origin", cache: "no-store" }));
}
export async function apiJson<T>(ruta: string, opciones: RequestInit = {}): Promise<T> {
  return (await apiFetch(ruta, opciones)).json() as Promise<T>;
}
export function cuerpoJson(datos: unknown): RequestInit {
  return { headers: { "Content-Type": "application/json" }, body: JSON.stringify(datos) };
}
export function ingresarConsultor(usuario: string, contrasenia: string): Promise<Sesion> {
  return apiJson("/login", { method: "POST", body: new URLSearchParams({ usuario, contrasenia }) });
}
export function ingresarCandidato(tipoDocumento: string, nroDocumento: string, clave: string): Promise<Sesion> {
  return apiJson("/login-candidato", { method: "POST", body: new URLSearchParams({ tipoDocumento, nroDocumento, clave }) });
}
export function consultarSesion(): Promise<Sesion> { return apiJson("/api/auth/sesion"); }
export async function cerrarSesion(): Promise<void> { await apiFetch("/logout", { method: "POST" }); }
