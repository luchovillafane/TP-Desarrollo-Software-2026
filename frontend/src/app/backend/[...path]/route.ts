// Proxy de desarrollo local: el navegador conserva una sola sesion y nunca accede a SQL.
type Context = { params: Promise<{ path: string[] }> };
const backend = "https://127.0.0.1:8443";

function error(status: number, codigo: string, mensaje: string) {
  return Response.json({ codigo, mensaje }, { status, headers: { "Cache-Control": "no-store" } });
}
async function proxy(req: Request, ctx: Context): Promise<Response> {
  const { path } = await ctx.params;
  if (!path.every(p => /^[a-zA-Z0-9_-]+$/.test(p))) return error(404, "RUTA", "Ruta no permitida.");
  const ruta = "/" + path.join("/");
  const permitido = ruta.startsWith("/api/") || (req.method === "POST" && ["/login", "/login-candidato", "/logout"].includes(ruta));
  if (!permitido) return error(404, "RUTA", "Ruta no permitida.");
  const headers = new Headers({ Accept: "application/json" });
  for (const h of ["content-type", "x-csrf-token"]) {
    const v = req.headers.get(h); if (v) headers.set(h, v);
  }
  const cookie = req.headers.get("cookie")?.split(";").map(v => v.trim()).find(v => v.startsWith("JSESSIONID="));
  if (cookie) headers.set("cookie", cookie);
  try {
    const body = ["GET", "HEAD"].includes(req.method) ? undefined : await req.arrayBuffer();
    if (body && body.byteLength > 2 * 1024 * 1024) return error(413, "ARCHIVO", "Solicitud demasiado grande.");
    const upstream = await fetch(backend + ruta + new URL(req.url).search, {
      method: req.method, headers, body, redirect: "manual", cache: "no-store",
    });
    if (upstream.status >= 300 && upstream.status < 400) return error(502, "API", "Respuesta inesperada del backend.");
    const salida = new Headers({ "Cache-Control": "no-store" });
    for (const h of ["content-type", "content-disposition"]) {
      const v = upstream.headers.get(h); if (v) salida.set(h, v);
    }
    for (const c of upstream.headers.getSetCookie()) {
      if (c.startsWith("JSESSIONID=")) salida.append("set-cookie", c);
    }
    return new Response(upstream.body, { status: upstream.status, headers: salida });
  } catch (e) {
    console.error('ERROR DEL PROXY:', e);
    return error(502, "BACKEND", "No se pudo conectar con Spring Boot. Verifica que este iniciado y que el certificado local sea valido.");
  }
}
export { proxy as GET, proxy as POST, proxy as PUT, proxy as DELETE, proxy as PATCH };

