# API REST — Capit@l Humano | Grupo 27

Guía de integración para los dos equipos de frontend de DESO 2026. Contratos reconstruidos del código de Etapa 8 y los parches CU013, CU017, CU009, CU006, CU024/CU029, patrones v2 e integración Next.js, con las correcciones manuales de inicio y proxy informadas durante las pruebas. Los ejemplos son ficticios: obtener los identificadores reales de los listados de cada instalación.

## 1. Convenciones y cliente común

- Navegador: `https://localhost:3000`; Spring Boot: `https://127.0.0.1:8443`. Desde el navegador, todas las rutas de esta guía llevan el prefijo `/backend`, que añade automáticamente `apiFetch`/`apiJson`. No acceder directamente a PostgreSQL ni llamar a otro puerto desde las pantallas.
- Importar desde `@/lib/api` en componentes cliente (`"use client"`). `apiJson<T>(ruta, opciones?)` devuelve JSON; `apiFetch(ruta, opciones?)` devuelve `Response` para 204 y archivos. `cuerpoJson(datos)` prepara encabezado y cuerpo JSON. `ApiError` contiene `status` y `detalle`.
- Cookie `JSESSIONID` Secure/HttpOnly, token CSRF obtenido antes de cada escritura por el cliente, `cache: no-store`. No guardar secretos, claves de candidatos ni tokens en localStorage. No reintentar automáticamente operaciones de escritura. Las cookies no se separan por puerto: usar perfiles distintos para sesiones independientes en la UI antigua y Next.
- Fechas JSON en ISO; números de candidato/documentos/códigos son cadenas, no números. IDs internos son números salvo el UUID del borrador de evaluación. No confundir nombres con códigos ni con IDs internos. Los DTO de respuesta pueden incluir campos nulos. Las listas se devuelven como arrays, no envueltas en `data`.
- 200 éxito con cuerpo; 201 alta; 204 sin cuerpo; 400 validación; 401 credenciales/sesión; 403 rol o CSRF; 404 no encontrado; 409 conflicto cuando el controlador lo contempla; 413 solicitud demasiado grande; 502 proxy/conexión; 503 persistencia/servicio. Algunas excepciones varían por módulo.

```tsx
"use client";
import { apiJson, apiFetch, cuerpoJson, ApiError } from "@/lib/api";
// En un manejador de evento async:
async function crearPuesto(datos: unknown) {
  try {
    return await apiJson("/api/puestos", {method: "POST", ...cuerpoJson(datos)});
  } catch (e) {
    if (e instanceof ApiError) {
      // Mostrar e.detalle.mensaje y errores por campo; manejar 401/403.
      console.error(e.status, e.detalle);
    }
    throw e;
  }
}
```

Error de negocio habitual: `{"codigo":"VALIDACION","mensaje":"Revisá los datos ingresados.","errores":[{"campo":"nombre","mensaje":"El campo es obligatorio."}]}`. Seguridad y proxy pueden devolver solo `codigo,mensaje`; cuestionario devuelve `mensaje,errores`. No asumir que todos los errores traen lista.

## 2. CU001 — Autenticación (ambos frontends)

| Método | Ruta Spring (sin /backend) | Entrada | Éxito |
|---|---|---|---|
| GET | `/api/auth/csrf` | ninguna | 200 `{token,headerName,parameterName}` |
| POST | `/login` | form-urlencoded `usuario`, `contrasenia` | 200 `{rol:"CONSULTOR"}` |
| POST | `/login-candidato` | form-urlencoded `tipoDocumento`, `nroDocumento`, `clave` | 200 `{rol:"CANDIDATO"}` |
| GET | `/api/auth/sesion` | cookie | 200 `{rol,usuario?,nombre?}` |
| POST | `/logout` | cookie + CSRF | 204 |

```ts
import { ingresarConsultor, ingresarCandidato, consultarSesion, cerrarSesion } from "@/lib/api";
await ingresarConsultor(usuario, contrasenia);
const sesion = await consultarSesion();
// En otra sesión: await ingresarCandidato(tipoDocumento, nroDocumento, clave);
await cerrarSesion();
```

Rol candidato: acceso a `/api/cuestionario/**` y endpoints comunes de autenticación; rol consultor: administración, evaluaciones y reportes. Proteger la navegación de la UI, aunque la autorización real está en Spring. El rol CANDIDATO puede no traer nombre ni usuario en el DTO de sesión. El login no devuelve toda la identidad: consultar sesión. Tipos de documento: DNI, LE, LC, PP. Contraseña local del consultor en `api/local/ACCESO_CONSULTOR.txt`, nunca en Git. No registrar credenciales en consola.

## 3. Administración — CU006 importar candidatos

`POST /api/candidatos/importar` — consultor, `multipart/form-data`, campo `archivo`, 200. El CSV debe tener extensión `.csv`, UTF-8, máximo 1 MiB, separador `;`, 11 columnas en este orden. Admite comillas y BOM UTF-8.

```csv
Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado
FICTICIO-001;PRUEBA;ANA;00012345;DNI;1995-05-20;M;ARGENTINA;ana@example.test;UNIVERSITARIO;False
```

```ts
const form = new FormData();
form.append("archivo", archivo);
const resultado = await apiJson("/api/candidatos/importar", {method:"POST",body:form});
```

No establecer manualmente `Content-Type` en FormData. Respuesta:

```json
{"idImportacion":1,"cantidadCreados":1,"cantidadActualizados":0,"cantidadEliminados":0,"cantidadRechazados":1,"rechazos":[{"nroFila":3,"motivo":"Fecha de nacimiento inválida (aaaa-mm-dd)."}]}
```

Identificación por nro candidato; baja lógica (`True`), alta/actualización/reactivación (`False`). Documento duplicado entre candidatos o números repetidos en archivo: rechazo. Para altas/actualizaciones: nro candidato, apellido, nombre, documento y tipo obligatorios; fecha, género (H/M), nacionalidad, email y escolaridad opcionales. Para bajas: nro candidato y Eliminado válidos, resto de columnas presentes pero pueden estar vacías. Cabecera/estructura inválida: 400. Filas inválidas: se contabilizan como rechazadas, incluso si el HTTP es 200. No confundir rechazo de fila con fracaso de toda la solicitud. No usar datos reales para pruebas.

## 4. Administración — CU009, CU013 y CU017

| Método | Ruta | Entrada | Éxito |
|---|---|---|---|
| GET | `/api/puestos/empresas` | ninguna | 200 `string[]` (nombres) |
| GET | `/api/preguntas/competencias` | ninguna | 200 `Competencia[]` |
| POST | `/api/puestos` | `PuestoAlta` | 201 mismo esquema |
| POST | `/api/competencias` | `Competencia` | 201 mismo esquema |
| POST | `/api/factores` | `FactorAlta` | 201 mismo esquema |
| GET | `/api/factores/ordenes?codigoCompetencia=...` | código | 200 `{ocupados:number[],sugerido:number}` |
| GET | `/api/preguntas/factores?codigoCompetencia=...` | código opcional | 200 `FactorGestion[]` |
| GET | `/api/evaluaciones/puestos` | ninguna | 200 `PuestoGestion[]` |

```ts
type Competencia = {codigo:string; nombre:string; descripcion:string; tipo:"TECNICA"|"ACTITUDINAL"};
type FactorAlta = {codigo:string; nombre:string; descripcion:string; nroOrden:number; codigoCompetencia:string};
type FactorGestion = {codigo:string; nombre:string; descripcion:string; nroOrden:number; competencia:string};
type PuestoGestion = {codigo:string; nombre:string; descripcion:string; empresa:string};
type PuestoAlta = PuestoGestion & {requisitos:{codigoCompetencia:string; puntajeMinimo:number}[]};
```

Ejemplo CU009:

```json
{"codigo":"PUESTO-EJEMPLO","nombre":"DESARROLLADOR JAVA","descripcion":"DESARROLLO DE APLICACIONES","empresa":"EMPRESA EJEMPLO","requisitos":[{"codigoCompetencia":"CODIGO_EXISTENTE","puntajeMinimo":7.5}]}
```

Todos los campos de alta obligatorios. Puesto: código y nombre únicos, mínimo una competencia vigente sin repetición, mínimo entre 0 y 10 con hasta cuatro decimales. Empresa por nombre: reutiliza activa o crea nueva; rechaza inactiva. Competencia: tipo obligatorio, código/nombre únicos. Factor: código/nombre únicos; orden positivo y único dentro de competencia vigente, sugerencia del primer orden libre. Los CU013 y CU017 requieren backend pero no pantalla obligatoria según DESO.

## 5. Administración — CU020, CU021, CU022, CU023 (preguntas)

| Método | Ruta | Entrada | Éxito |
|---|---|---|---|
| GET | `/api/preguntas` | query `competencia`, `factor`, `nombrePregunta` (texto; al menos un filtro no vacío) | 200 `PreguntaGestion[]` |
| GET | `/api/preguntas/competencias` | ninguna | 200 `Competencia[]` |
| GET | `/api/preguntas/factores` | query `codigoCompetencia` | 200 `FactorGestion[]` |
| GET | `/api/preguntas/opciones-respuesta` | ninguna | 200 `OpcionGestion[]` |
| GET | `/api/preguntas/opciones-respuesta/{id}/items` | ID opción | 200 `ItemPonderacion[]` |
| POST | `/api/preguntas` | `PreguntaAlta` | 201 `PreguntaGestion` |
| GET | `/api/preguntas/{id}` | ID pregunta | 200 `PreguntaModificacion` |
| PUT | `/api/preguntas/{id}` | `PreguntaModificacion` | 204 |
| DELETE | `/api/preguntas/{id}` | ID pregunta | 204 |

```ts
type PreguntaGestion = {idPregunta:number; nombre:string; enunciado:string; descripcion:string|null; competencia:string; factor:string};
type ItemPonderacion = {idItem:number; ordenVisualizacion:number; descripcion:string; ponderacion:number|null};
type PreguntaAlta = {codigoCompetencia:string; codigoFactor:string; nombre:string; enunciado:string; descripcion?:string|null; idOpcionRespuesta:number; ponderaciones:{idItem:number; ponderacion:number}[]};
type PreguntaModificacion = PreguntaAlta & {idPregunta:number};
```

Para buscar preguntas se exige al menos un filtro no vacío (máximos 150, 150 y 100 caracteres, respectivamente). Flujo de alta: elegir competencia, cargar sus factores, elegir opción, recuperar sus ítems y asignar una ponderación a cada ID. Nombre obligatorio máx. 100, enunciado obligatorio máx. 500, descripción opcional máx. 500. No repetir nombre o enunciado dentro del factor. Cada ponderación 0–10, hasta 4 decimales, suma exacta 10. La competencia y el factor no se pueden modificar al editar; conservar sus códigos y el ID original. PUT requiere que ID de ruta y cuerpo coincidan. Para filtros usar `URLSearchParams`. Para PUT/DELETE usar `apiFetch` (sin `.json()` sobre 204). Confirmar baja antes de enviar.

```ts
const filtros = new URLSearchParams({competencia: textoCompetencia, factor: textoFactor, nombrePregunta: textoPregunta});
const preguntas = await apiJson(`/api/preguntas?${filtros}`);
await apiFetch(`/api/preguntas/${id}`, {method:"PUT", ...cuerpoJson(datosEdicion)});
```

## 6. Administración — CU024 y CU029 (opciones de respuesta)

| Método | Ruta | Entrada | Éxito |
|---|---|---|---|
| GET | `/api/opciones-respuesta` | query opcional `nombre` (contiene; vacío lista vigentes) | 200 `OpcionGestion[]` |
| GET | `/api/opciones-respuesta/{id}` | ID opción | 200 `OpcionDetalle` |
| POST | `/api/opciones-respuesta` | `OpcionAlta` | 201 `OpcionDetalle` |

```ts
type OpcionGestion = {idOpcionRespuesta:number; nombre:string; descripcion:string};
type OpcionAlta = {nombre:string; descripcion:string; items:{ordenVisualizacion:number; descripcion:string}[]};
type OpcionDetalle = OpcionGestion & {items:{idItem:number; ordenVisualizacion:number; descripcion:string}[]};
```

Ejemplo: `{"nombre":"ESCALA BINARIA","descripcion":"DOS RESPUESTAS","items":[{"ordenVisualizacion":1,"descripcion":"SI"},{"ordenVisualizacion":2,"descripcion":"NO"}]}`. Mínimo dos ítems, órdenes consecutivos desde 1, descripciones sin repetición, nombre único. Ponderaciones se asignan a preguntas, no a esta opción. Alcance acordado: búsqueda/consulta/alta; no existen endpoints de modificación (CU030) y eliminación (CU031). Confirmar con docente si exige esos subflujos dentro de CU024; no simular operaciones no implementadas.

## 7. Evaluaciones — CU025

Todas las rutas requieren consultor. Prefijo de esta tabla: `/api/evaluaciones`.

| Método | Sufijo | Entrada | Éxito |
|---|---|---|---|
| GET | `/candidatos` | query `apellido`, `nombre`, `nroCandidato`; al menos uno no vacío | 200 `CandidatoGestion[]` |
| POST | `/disponibilidad` | `{candidatos:string[],codigoPuesto?:string}` | 200 candidatos **no disponibles** |
| GET | `/puestos` | ninguna | 200 `PuestoGestion[]` |
| GET | `/puesto` | query `codigo` | 200 `PuestoEvaluacion` |
| POST | `/preparar` | `{candidatos:string[],codigoPuesto:string}` | 200 `Preparacion` |
| POST | `/confirmar` | `{id:string}` UUID | 200 `{idProcesoEvaluacion:number}` |
| POST | `/exportar` | `{id:string}` UUID confirmado | 200 Excel binario `.xls` |
| POST | `/descartar` | `{id:string}` UUID | 200 `{ok:true}` |

```ts
type Documento = "DNI"|"LE"|"LC"|"PP";
type CandidatoGestion = {nroCandidato:string; apellido:string; nombre:string; tipoDocumento:Documento; nroDocumento:string; fechaNacimiento:string|null; genero:"H"|"M"|null; nacionalidad:string|null; email:string|null; escolaridad:string|null};
type CandidatoEvaluacion = Pick<CandidatoGestion,"nroCandidato"|"apellido"|"nombre"|"tipoDocumento"|"nroDocumento"> & {claveAcceso:string};
type PuestoEvaluacion = {codigoPuesto:string; nombrePuesto:string; empresa:string; requisitos:{codigoCompetencia:string; nombreCompetencia:string; tipo:Competencia["tipo"]; puntajeMinimo:number}[]; competenciasNoEvaluables:string[]};
type Preparacion = {id:string; candidatos:CandidatoEvaluacion[]; puesto:string; requisitos:{nombre:string; puntaje:number}[]};
```

La búsqueda de CU025 devuelve los campos personales adicionales como null (no los necesita el flujo). Disponibilidad: array vacío significa todos disponibles; un array no vacío indica candidatos con cuestionario activo/en proceso. Seleccionar puesto y bloquear avance si `competenciasNoEvaluables` tiene elementos. Preparar genera claves y guarda un borrador en la sesión, todavía no persiste evaluación. Confirmar guarda proceso, modelo y cuestionarios; no volver a preparar mientras existe borrador vigente. Tras exportar o cancelar usar `/descartar` para liberar el borrador; descartar uno confirmado no elimina la evaluación persistida. Mantener UUID en estado de la pantalla, no en URL ni almacenamiento persistente. Si falla exportación después de confirmar, no crear otra evaluación; mostrar el mensaje del backend y permitir reintentar exportación con el mismo UUID si sigue disponible.

```ts
const seleccion = {candidatos: numerosSeleccionados, codigoPuesto};
const bloqueados = await apiJson<CandidatoGestion[]>("/api/evaluaciones/disponibilidad", {method:"POST",...cuerpoJson(seleccion)});
// Si bloqueados está vacío y el puesto es evaluable:
const borrador = await apiJson<Preparacion>("/api/evaluaciones/preparar", {method:"POST",...cuerpoJson(seleccion)});
const confirmado = await apiJson("/api/evaluaciones/confirmar", {method:"POST",...cuerpoJson({id:borrador.id})});
const excel = await apiFetch("/api/evaluaciones/exportar", {method:"POST",...cuerpoJson({id:borrador.id})});
const url = URL.createObjectURL(await excel.blob());
const a = document.createElement("a"); a.href=url; a.download="claves.xls"; a.click(); // Content-Disposition incluye el nombre propuesto.
URL.revokeObjectURL(url);
await apiJson("/api/evaluaciones/descartar", {method:"POST",...cuerpoJson({id:borrador.id})});
```

Las claves exportadas son sensibles; no subir el Excel ni los logs con claves a Git. Usar candidatos DEMO sin cuestionarios activos para probar. No usar los puestos de prueba sin preguntas suficientes.

## 8. Candidato — CU026

Todas requieren rol CANDIDATO y POST con CSRF, incluso estado porque puede actualizar vencimientos. Prefijo `/api/cuestionario`.

| Método | Sufijo | Entrada | Éxito |
|---|---|---|---|
| POST | `/estado` | sin cuerpo | 200 `Vista` |
| POST | `/iniciar` | sin cuerpo | 200 `Vista` (inicia o reanuda) |
| POST | `/confirmar` | `Envio` | 200 `Vista` |
| POST | `/guardar-salir` | `Envio` | 200 `Vista` |

```ts
type Vista = {
  estado:"ACTIVO"|"EN_PROCESO"|"REANUDAR"|"SESION_SUPERADA"|"COMPLETO"|"INCOMPLETO"|"SIN_CONTESTAR";
  candidato:string; puesto:string; instrucciones:string; bloque:number; numero:number; total:number;
  preguntas:{id:number; enunciado:string; items:{id:number; descripcion:string}[]; seleccion:number|null}[];
  segundosRestantes:number; accesos:number; maximoAccesos:number; mensaje:string|null;
};
type Envio = {bloque:number; respuestas:{pregunta:number; item:number}[]};
```

Ejemplo: `{"bloque":12,"respuestas":[{"pregunta":45,"item":93}]}`. Usar `vista.bloque` (ID, no número visual `numero`) y los ID de pregunta e ítem de la vista. Consultar `/estado` al entrar; mostrar instrucciones y botón iniciar/reanudar según estado; renderizar las preguntas devueltas por el servidor, sin ponderaciones ni selección aleatoria en frontend. Confirmar todas las respuestas del bloque para avanzar; guardar-salir admite respuestas parciales e invalida sesión al éxito (`mensaje: "Progreso guardado."`). Al confirmar, reemplazar la vista con la respuesta actualizada. El tiempo del servidor es autoritativo: usar `segundosRestantes` para cuenta regresiva y consultar estado al vencer; no iniciar repetidamente ni autoconfirmar. Estados terminales o sesión superada requieren mensaje y navegación apropiada, no continuar contestando. No perder las selecciones recibidas al reanudar.

```ts
const vista = await apiJson<Vista>("/api/cuestionario/estado", {method:"POST"});
const nuevaVista = await apiJson<Vista>("/api/cuestionario/confirmar", {method:"POST",...cuerpoJson(envio)});
```

## 9. Consultor — CU028 emitir orden de mérito

| Método | Ruta | Entrada | Éxito |
|---|---|---|---|
| GET | `/api/orden-merito/puestos` | query `codigo`, `nombre`, `empresa`; al menos un filtro | 200 `PuestoOrdenMerito[]` |
| GET | `/api/orden-merito/puestos/{id}/evaluaciones` | ID numérico puesto | 200 `EvaluacionOrdenMerito[]` |
| GET | `/api/orden-merito/puestos/{id}/reporte` | query `evaluaciones` (uno o más IDs de procesos del puesto) | 200 `OrdenMerito` |

```ts
type PuestoOrdenMerito = {idPuesto:number; codigo:string; nombre:string; empresa:string; cantidadCandidatos:number; evaluacionesCompletas:number};
type EvaluacionOrdenMerito = {idProcesoEvaluacion:number; nombreEvaluacion:string; fechaInicio:string; fechaCierre:string|null; cantidadCandidatos:number};
type FilaOrdenMerito = {
  posicion:number|null; apellidoNombre:string; documento:string; tipoDocumento:Documento; nroDocumento:string;
  puntajeTotal:number|null; estado:"APROBADO"|"NO_APROBADO"|"SIN_COMPLETAR"; estadoCuestionario:string;
  fechaInicio:string|null; fechaFinalizacion:string|null; ultimoAcceso:string|null; cantidadAccesos:number;
  idCuestionario:number; idProcesoEvaluacion:number; nombreEvaluacion:string;
};
type OrdenMerito = {
  puesto:string; empresa:string; fechaHoraEmision:string; emitidoPor:string;
  cantidadAprobados:number; cantidadNoAprobados:number; cantidadSinCompletar:number;
  aprobados:FilaOrdenMerito[]; noAprobados:FilaOrdenMerito[]; sinCompletar:FilaOrdenMerito[]; advertencias:string[];
};
```

```ts
const q = new URLSearchParams();
for (const id of idsEvaluaciones) q.append("evaluaciones", String(id));
const reporte = await apiJson<OrdenMerito>(`/api/orden-merito/puestos/${idPuesto}/reporte?${q}`);
```

Mostrar los tres grupos, posiciones, datos y advertencias tal como vienen del servidor; no recalcular calificaciones ni reordenar por una regla distinta. La selección de evaluaciones es obligatoria aunque el parámetro del controlador sea técnicamente opcional. El reporte es JSON; si se requiere impresión, implementar formato de impresión en el frontend. No hay endpoint PDF en este flujo. Advertir especialmente cuando se combinan modelos históricos no certificados equivalentes.

## 10. Opcional — CU033

Código legado existente: `POST /api/preguntas/ia` con `{codigoCompetencia,codigoFactor}` devuelve `{idResultado,codigoCompetencia,codigoFactor,nombre,enunciado,descripcion,idOpcionRespuesta,simulada}`; `POST /api/preguntas/ia/{id}/aceptar` devuelve 204. El enunciado DESO lo considera opcional; no bloquear la entrega por su UI. Modo simulado en los datos/configuración de demostración; no afirmar conexión real a GenAI sin verificar configuración. El controlador no sustituye el alta CU021.

## 11. Evidencia y límites

Se informaron 42 pruebas unitarias de los CU agregados y 43 comprobaciones manuales de integración antes de refactorizar; 57 pruebas de CU/patrones/autenticación después de patrones; 28 pruebas seleccionadas de seguridad/patrones tras integrar Next; `npx tsc --noEmit` sin errores; 5 comprobaciones de consultor y 8 de candidato a través del proxy; 9 migraciones aplicadas. No sumar ejecuciones repetidas como pruebas únicas. No implica cobertura 80% ni suite completa ejecutada. Estado de la copia revisada el 13/12/2026: JaCoCo está configurado en el POM, sin informe de cobertura incluido; existen las rutas Next de CU025, CU026 y CU028 que llaman a la API. No se ha comprobado aquí su ejecución. Se prepararon 19 diagramas DESO (ver [LEEME](Diagramas_DESO/LEEME.md)). Pendientes de entrega: evidencia de cobertura de tres archivos, integración del frontend administrativo y navegación, verificación de instalación limpia en otras PC, comprobación del build final Next y confirmación del alcance CU024. Fuente de contratos: controladores y DTO de `api/src/main/java/ar/edu/utn/grupo27/evaluaciones/`; cliente `frontend/src/lib/api.ts`. Ante diferencias con la ejecución, consultar el código de la rama integrada y corregir esta guía.
