# Guion de demostración — Grupo 27

## Preparación

Usar exclusivamente la instalación local y datos ficticios. Ejecutar el lanzador indicado en el README, verificar HTTPS y mantener las dos terminales abiertas. El catálogo inicial se instala automáticamente si la base está vacía; no cargar SQL históricos encima de una base vigente. En una base nueva no hay evaluaciones precargadas. No mostrar contraseñas, claves Excel ni información de configuración en la defensa. Si se repite la demostración, usar nuevos identificadores ficticios y evitar candidatos con cuestionarios pendientes.

## Recorrido sugerido (10–15 minutos)

| Módulo | Acción y datos | Qué mostrar |
|---|---|---|
| CU001 | Entrar a https://localhost:3000, iniciar como CONSULTOR con su clave local | Menú, perfil y acceso a candidato |
| CU006 | Importar [candidatos_demo.csv](demo/candidatos_demo.csv) | Dos altas si es la primera importación; una repetición puede actualizarlos, no duplicarlos |
| CU009 | Alta de puesto con código `DEFENSA-P01`, nombre distinto, empresa del catálogo y competencia `DEMO-C01` con mínimo 6 | Guardado y rechazo de duplicado |
| CU020 | Buscar nombre `ESCUCHA ACTIVA`; probar competencia `DEMO-C01` y factor `DEMO-F011` | Dos preguntas por nombre de referencia en el catálogo inicial; coincidencias por código y nombre |
| CU024/CU029 | Consultar `FRECUENCIA`; crear opción ficticia `DEFENSA-SI-NO` con dos ítems SI/NO y órdenes 1/2 | Validación y consulta de detalle; no ofrecer modificación/baja |
| CU021–CU023 | Crear pregunta ficticia `DEFENSA-PREGUNTA` en COMUNICACIÓN / ESCUCHA ACTIVA con la nueva opción y ponderaciones 10 y 0; editar descripción y luego darla de baja | Validación de ponderaciones, persistencia y baja lógica; no editar las preguntas del catálogo base |
| CU025 | Buscar `DEMO-DEFENSA-001`, elegir el puesto existente `DEMO-P04` (ANALISTA DE DATOS) o un puesto evaluable; confirmar y exportar claves | Generación del proceso y Excel. Guardar la clave localmente; no incluirla en capturas o repositorio |
| CU026 | Cerrar sesión del consultor; entrar como candidato desde inicio usando tipo/documento/clave exportados | Iniciar, responder, confirmar bloques. Si se desea demostrar guardado/reanudación, hacerlo antes de completar y respetar tiempo/accesos |
| CU028 | Cerrar sesión del candidato, volver como consultor, buscar el puesto, seleccionar el proceso recién creado y emitir reporte | Clasificación, puntajes, totales, exportación CSV e impresión. El resultado depende de las respuestas; no prometer un puntaje fijo |

CU013 y CU017 son altas por API; mostrar los endpoints descritos en [API_REST.md](API_REST.md) y la evidencia de sus 14 comprobaciones, sin afirmar que existan pantallas específicas. Para mostrar los cuatro patrones, utilizar [Diagramas_DESO](Diagramas_DESO/LEEME.md) y los archivos Java correspondientes. La modificación y baja de opciones de respuesta quedan fuera de la implementación actual (CU030/CU031).

## Control visual final (pendiente de ejecutar)

En Chromium/Chrome, revisar inicio sin sesión, panel, candidatos, puestos, preguntas, opciones, evaluación, cuestionario y orden de mérito a 1366×768 y 1920×1080. Como comprobación adicional, revisar ancho 768 px: menú accesible, textos no cortados, controles operables y tablas desplazables cuando sea necesario. Revisar impresión del orden de mérito sin menú. Registrar hallazgos reales y corregir solo problemas que impidan usar el sistema. No se afirma que estas resoluciones ya se hayan validado.

## Cierre de la defensa

Mostrar la arquitectura, cuatro patrones y la evidencia de pruebas/cobertura (tres servicios por encima de 80%). Explicar que el 67% global de instrucciones no es el criterio de los tres archivos. Aclarar pruebas omitidas y alcance CU024. No borrar volúmenes ni compartir datos privados al finalizar.
