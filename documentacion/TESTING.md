# Pruebas automatizadas y cobertura — Grupo 27

## Evidencia de ejecución (13/12/2026)

Resultados informados por el integrante responsable en la instalación local del proyecto. Se distinguen las ejecuciones aprobadas de las pruebas omitidas y las comprobaciones de alcance limitado. Los resultados son anteriores a los cambios de arranque/documentación final y deben revalidarse cuando cambie código ejecutable.

| Tanda REST | Aprobadas | Fallos inesperados |
|---|---:|---:|
| Consultas y sesión autenticada | 11/11 | 0 |
| Administración | 19/19 | 0 |
| Evaluaciones y cuestionarios | 18/18 | 0 |
| Orden de mérito | 13/13 | 0 |
| Competencias y factores | 14/14 | 0 |
| Filtros corregidos de preguntas | 8/8 | 0 |
| **Total de tandas completadas** | **83/83** | **0** |

Las respuestas 400/409/404 de escenarios negativos eran esperadas. Hubo intentos interrumpidos antes de autenticar, con HTTP 401 esperado; no se contabilizan como tandas aprobadas. Se usaron candidatos y registros ficticios. Las pruebas REST no equivalen a pruebas UI ni a cobertura JaCoCo.

## JUnit, Mockito y JaCoCo

Requisitos: JDK 21, Maven. Detener Spring Boot para liberar el JAR antes de `clean` (Windows). Desde `api`:

```cmd
mvn clean verify
start "" "target\site\jacoco\index.html"
```

Resultado antes del cierre: `BUILD SUCCESS`, 150 pruebas registradas, 137 ejecutadas y aprobadas, 0 fallos, 0 errores, 13 omitidas. JaCoCo 0.8.12 genera informe HTML, XML y CSV. El POM genera el informe, pero no impone automáticamente un umbral del 80%.

El requisito del enunciado DESO es 80% en tres archivos de la capa de servicio mediante tests unitarios. En el CSV del informe recibido:

| Servicio | Instrucciones | Ramas | Líneas |
|---|---:|---:|---:|
| ServicioAutenticacion | 149/155 = 96,13% | 20/24 = 83,33% | 24/24 = 100% |
| ServicioAutenticacionCandidato | 87/91 = 95,60% | 13/16 = 81,25% | 13/13 = 100% |
| GeneradorClaveAleatoria | 56/56 = 100% | 10/12 = 83,33% | 4/4 = 100% |

Cobertura global observada: 67% de instrucciones, 66% de ramas, 78,2% de líneas. No se excluyeron clases para aumentar porcentajes. Las pruebas de PostgreSQL omitidas por configuración (9 persistencia, 2 integración E8, 1 migración V5 y 1 preparación temporal) no se presentan como aprobadas. Ejecutarlas requiere revisar sus condiciones y usar bases temporales aisladas; no habilitarlas sobre datos de trabajo sin verificar configuración.

## Playwright y frontend

Se probaron los flujos principales de autenticación, candidatos, puestos, preguntas, opciones, evaluaciones, cuestionario (incluido guardar/reanudar) y orden de mérito. Las repruebas corrigieron errores de selectores/esperas; la modificación de una pregunta ficticia devolvió HTTP 204 y persistió la descripción conservando el resto de datos, con limpieza posterior. Se corrigieron el acceso de candidato desde inicio, mensajes duplicados de CU029 y navegación. La regresión final aprobó 9/9: acceso candidato, siete pantallas de consultor con un menú y un `main` visibles, y mensaje de validación único; 0 excepciones JS no capturadas. El DOM puede conservar pantallas ocultas con Cache Components, por eso se verificaron los elementos visibles. Se comprobó manualmente que retroceder tras cerrar sesión vuelve al login. No es una auditoría exhaustiva de autorización, caché, accesibilidad o resoluciones.

Compilación de producción ejecutada desde `frontend` con `npm run build`: exitosa, TypeScript sin errores y rutas reconocidas. No confundir este build con el servidor HTTPS local de desarrollo.

## Seguridad

En el historial anterior a los cambios finales, Gitleaks revisó 23 commits (~9,45 MB) y no detectó secretos. `.gitignore` protege las credenciales locales y claves privadas. Para repetir desde la raíz, con Gitleaks instalado:

```cmd
git fetch --all
gitleaks git --redact=100 --log-opts="--all" .
```

No publicar credenciales ni informes con valores sensibles. Ningún escáner garantiza detección total.

## Pendientes de verificación final

Validar el lanzador en Windows, comprobar arranque manual alternativo, ejecutar smoke test del login y módulos, revisar resoluciones y repetir escaneo después del último commit. CU030/CU031 no implementados; no contabilizarlos como aprobados. No reutilizar los scripts de pruebas de escritura sobre candidatos reales ni presentar los datos locales de una PC como datos precargados en todas las instalaciones.
