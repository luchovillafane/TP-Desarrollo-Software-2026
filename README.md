# Capit@l Humano — Gestión de evaluaciones de perfiles

**Desarrollo de Software 2026 | Grupo 27 | UTN FRSF**

Backend Spring Boot 3.5.16 / Java 21, PostgreSQL 17, Flyway, LDAP, Spring Security; frontend Next.js 16.5.1 / TypeScript. Arquitectura: navegador → cliente HTTP y proxy Next.js → API REST → gestores/servicios → DAO JDBC → PostgreSQL. La interfaz de Diseño se mantiene como referencia. El frontend Next.js incluye las rutas `/evaluaciones`, `/cuestionario` y `/orden-merito`, conectadas a la API; la navegación general y las pantallas administrativas todavía deben integrarse y verificarse.

## Requisitos y primera instalación (Windows x64)

Git, JDK 21, Maven (para desarrollo y tests), Node.js 24 y npm, Docker Desktop con motor Linux/WSL 2. Conexión a internet para instalación inicial. Liberar puertos 3000, 8443, 5432, 1636 y 8081 si están ocupados. Abrir Docker Desktop. Cada integrante trabaja con su propia base y credenciales locales.

```cmd
git clone https://github.com/luchovillafane/TP-Desarrollo-Software-2026.git
cd TP-Desarrollo-Software-2026
git switch main
cd api
INSTALAR.cmd
```

El instalador compila el JAR, prepara servicios Docker, certificados y configuración local, ejecuta las migraciones V1–V9 y carga datos ficticios iniciales. Consultar la salida de instalación y `api/local/ACCESO_CONSULTOR.txt` para credenciales propias. No compartir contraseñas. Si hay otra instalación del grupo en los mismos puertos, cerrar el servidor previo y autorizar detener únicamente sus contenedores; no borrar volúmenes. La instalación no se repite para cada inicio.

## Iniciar servidores

CMD backend (mantener abierto):

```cmd
cd api
INICIAR.cmd
```

Si ya estás dentro de `api`, solo ejecutar `INICIAR.cmd`. Abre la UI antigua en `https://localhost:8443`; no es la UI Next final.

CMD frontend (desde raíz del repo, otra ventana):

```cmd
cd frontend
npm ci
INICIAR_FRONTEND.cmd
```

En usos siguientes no repetir `npm ci` salvo cambios de dependencias. Abrir `https://localhost:3000` en Chrome. El script usa mkcert para certificados de desarrollo y proporciona explícitamente el certificado del backend a Next.js. En primera ejecución puede pedir autorización para descargar mkcert e instalar su CA local; verificar origen y aceptar solo si corresponde al desarrollo propio. No deshabilitar TLS, no compartir claves privadas, no añadir certificados a Git. Si la CA del sistema se instaló pero Java da acceso denegado, no es necesario modificar cacerts de Java para este frontend; avisar al responsable del backend y comprobar que `TRUST_STORES=system` se aplica. No introducir credenciales si Chrome señala un certificado inválido. Script probado en la instalación existente del responsable del backend; instalación limpia en otras PC aún por verificar.

Comprobación: abrir `https://localhost:3000/backend/api/auth/csrf` (JSON, no pantalla). Sin autenticación, `/backend/api/auth/sesion` devuelve 401. Cerrar servidores con Ctrl+C. Mantener perfiles de navegador separados si se usan simultáneamente las interfaces antigua y nueva, porque las cookies de localhost se comparten por host.

## Desarrollo y pruebas

Tras modificar el backend, detener servidor, desde `api` ejecutar:

```cmd
mvn clean package -DskipTests
INICIAR.cmd
```

Suite completa (desde api): `mvn test`. Pruebas seleccionadas:

```cmd
mvn "-Dtest=AltaCompetenciaTest,AltaFactorTest,AltaPuestoTest,ImportarCandidatosTest,OpcionesRespuestaTest,PatronesDisenoTest,NavegacionSeguridadTest,AutenticacionConsultorTest,AutenticacionCandidatoTest" test
```

Desde frontend: `npx tsc --noEmit`, `npm run build` (verificar antes de entregar). La configuración HTTPS/proxy se ha probado en desarrollo local; no es una configuración de despliegue productivo. JaCoCo 0.8.12 está configurado en `api/pom.xml` (prepare-agent y report en la fase test). Ejecutar `mvn clean test` y consultar `api/target/site/jacoco/index.html` desde la raíz. Falta adjuntar evidencia de la cobertura exigida por clase. Las pruebas de integración con PostgreSQL se habilitan mediante variables de entorno y requieren una base de prueba separada. Para inspeccionar migraciones y logs: `findstr /i /c:"migration" /c:"ERROR" local\app-out.log` desde `api`. No versionar logs, datos locales ni credenciales.

## API y distribución del frontend

Guía de contratos, DTO, ejemplos y manejo de errores: [documentacion/API_REST.md](documentacion/API_REST.md). Cliente compartido `frontend/src/lib/api.ts`. Usar `apiJson` para respuestas JSON y `apiFetch` para descargas y respuestas 204. El cliente gestiona CSRF y cookies de sesión. No acceder directamente a SQL desde Next.js.

- `feature/backend`: backend, patrones y conexión compartida.
- `feature/frontend-admin`: CU001 (coordinación del login candidato), CU006, CU009, CU020–CU024 y CU029. CU013/CU017 tienen API obligatoria, sin pantalla mínima exigida.
- `feature/evaluaciones-testing`: CU025, CU026, CU028 y coordinación de pruebas/cobertura. Compartir cliente y acordar rutas de navegación con administración.

Después de integrar backend en `main`, cada integrante actualiza su rama con `git fetch origin`, `git switch <su-rama>`, `git merge origin/main`. Si hay cambios locales, guardarlos antes de integrar. No trabajar directamente sobre main. Integrar mediante Pull Request.

## Persistencia y datos de prueba

Scripts SQL: `api/src/main/resources/db/migration/` (V1–V9), ejecutados por Flyway automáticamente. Carga inicial ficticia: `api/tools/db-demo/`, invocada por `INSTALAR.cmd`. No editar migraciones ya aplicadas ni borrar volúmenes para solucionar errores. Datos base de Diseño: consultor activo `CONSULTOR`, puestos y candidatos DEMO, catálogo de competencias, factores, opciones y preguntas. Generar una evaluación mediante CU025 para probar CU026/CU028. No hay contraseña común entre instalaciones. Los datos generados durante las pruebas de una PC no se transfieren por Git.

## Patrones de diseño

DAO para persistencia, más Adapter (archivos CSV, CU006), Strategy (selección de preguntas, CU026), Builder (modelo histórico, CU025), Factory Method (identidades de sesión, CU001). Consultar [diagramas DESO y justificación](documentacion/Diagramas_DESO/LEEME.md). Se conservan los originales de Diseño en `documentacion/Diagramas/`.

## Alcance y estado de entrega

Nuevos CU006, CU009, CU013, CU017, CU029 y búsqueda/consulta/alta CU024 implementados y probados; CU001, CU020–CU023, CU025, CU026 y CU028 reutilizados y adaptados según corresponda. CU030/CU031 no implementados: confirmar alcance CU024 con docente. CU033 opcional, código legado en modo simulado. Estado de la revisión documental: se prepararon 19 diagramas DESO y se revisó su presentación; el A1 es un modelo de diseño (no un inventario exhaustivo de clases Java). Pendientes de entrega: integración del frontend administrativo y navegación general, pruebas funcionales del sistema integrado, evidencia de cobertura exigida, build final y una instalación limpia. La revisión del historial Git y la confirmación del alcance CU024 son necesarias antes de publicar el repositorio. No publicar archivos `api/local`, `.env`, certificados o claves, exportaciones de candidatos, datos personales ni `node_modules`, `target`, `.next`.
