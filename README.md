# Capit@l Humano — Gestión de evaluaciones de perfiles

**Desarrollo de Software 2026 | Grupo 27 | UTN FRSF**

Sistema web de gestión de candidatos, puestos, competencias, preguntas, evaluaciones y órdenes de mérito. Frontend Next.js 16.5.1 / TypeScript; backend Java 21 / Spring Boot 3.5.16, Spring Security, PostgreSQL 17, Flyway y LDAP. La interfaz definitiva es Next.js; se conserva la interfaz previa de Diseño como antecedente técnico.

## Instalación inicial (Windows x64)

Requisitos: Git, JDK 21, Maven, Node.js 24 con npm, Docker Desktop con motor Linux/WSL 2. Conexión a internet para descargar dependencias. Puertos locales: 3000 (Next.js), 8443 (Spring Boot HTTPS), 5432 (PostgreSQL), 1636 (LDAPS), 8081 (pgAdmin). No usar la misma base de datos para instalaciones concurrentes.

Desde CMD:

```cmd
git clone https://github.com/luchovillafane/TP-Desarrollo-Software-2026.git
cd TP-Desarrollo-Software-2026
```

La versión de entrega debe quedar en `main`; antes del merge, para revisar esta versión utilizar `git switch integration/pruebas-finales` (o `git switch -c integration/pruebas-finales --track origin/integration/pruebas-finales` si la rama local no existe).

```cmd
cd api
INSTALAR.cmd
cd ..\frontend
npm ci
cd ..
```

`INSTALAR.cmd` prepara la configuración local, compila el JAR, inicia los servicios Docker, genera certificados, ejecuta migraciones Flyway V1–V9 y carga el catálogo ficticio cuando corresponde. Puede solicitar autorizaciones de instalación. Leer sus mensajes: si pide reiniciar Windows, completar ese paso antes de continuar. Las instalaciones existentes conservan sus datos. No ejecutar los SQL históricos V1–V4 sobre el esquema actual ni borrar volúmenes para resolver errores.

Credenciales locales: usuario `CONSULTOR`, contraseña generada en `api/local/ACCESO_CONSULTOR.txt`. No hay contraseña común. No compartir ese archivo. Los candidatos reciben credenciales individuales mediante el CU025.

## Iniciar el sistema

Desde la raíz, con la instalación inicial completa:

```cmd
INICIAR_SISTEMA.cmd
```

El lanzador abre dos terminales, verifica el backend y sus servicios y luego verifica la API a través de Next.js antes de abrir **https://localhost:3000**. Si los puertos 3000/8443 ya están ocupados, detener las instancias anteriores con Ctrl+C; no finalizar procesos desconocidos. En el primer inicio del frontend, mkcert puede solicitar autorización para instalar su CA local. No ignorar advertencias TLS ni deshabilitar la validación de certificados. Mantener ambas terminales abiertas; para detener los servidores, Ctrl+C en cada una. Docker puede permanecer activo.

### Arranque manual alternativo

En una terminal desde la raíz:

```cmd
cd api
INICIAR.cmd
```

En otra terminal desde la raíz:

```cmd
cd frontend
INICIAR_FRONTEND.cmd
```

El backend independiente puede abrir su interfaz anterior en `https://localhost:8443`; para utilizar la aplicación definitiva, ingresar a `https://localhost:3000`. No alternar interfaces autenticadas en el mismo perfil del navegador: las cookies de localhost se comparten entre puertos.

Comprobar `https://localhost:3000/backend/api/auth/csrf`: debe responder JSON. Sin iniciar sesión, `/backend/api/auth/sesion` debe devolver 401. Si falta el JAR tras cambios en Java, detener Spring Boot y ejecutar `mvn clean package -DskipTests` desde `api`. Si cambian las dependencias de frontend, repetir `npm ci`. Consultar `api/local/app-out.log` y `app-err.log` ante errores. No versionarlos.

## Arquitectura y documentación

Navegador → Next.js (proxy `/backend`) → API REST Spring Boot → gestores/servicios → DAO JDBC → PostgreSQL. Autenticación de consultores mediante LDAP y seguridad de sesión con CSRF. La lógica de negocio no depende de componentes visuales.

- [API REST y DTO](documentacion/API_REST.md).
- [20 diagramas UML DESO, incluidos patrones y despliegue](documentacion/Diagramas_DESO/LEEME.md). SVG para lectura y fuentes editables; los originales de Diseño se conservan en `documentacion/Diagramas/`.
- [Pruebas y cobertura](documentacion/TESTING.md).
- [Datos ficticios y guion de demostración](documentacion/DEMOSTRACION.md).

Patrones: DAO para persistencia; Adapter (importación CSV), Strategy (selección de preguntas), Builder (modelo de evaluación histórico) y Factory Method (identidades de sesión).

## Alcance de los casos de uso

| CU | Funcionalidad | Acceso |
|---|---|---|
| CU001 | Autenticación de consultor y candidato | Inicio y cuestionario |
| CU006 | Importar candidatos | `/candidatos` |
| CU009 | Alta de puesto | `/puestos` |
| CU013 / CU017 | Alta de competencia / factor | API REST |
| CU020–CU023 | Gestionar, crear, modificar y dar de baja preguntas | `/preguntas` |
| CU024 / CU029 | Buscar, consultar y crear opciones de respuesta | `/opciones-respuesta` |
| CU025 | Evaluar candidatos y exportar claves a Excel | `/evaluaciones` |
| CU026 | Completar, guardar y reanudar cuestionario | `/cuestionario` |
| CU028 | Emitir orden de mérito y exportar CSV / imprimir | `/orden-merito` |

Limitación: CU030 y CU031 (modificación y baja de opciones) no están implementados. DESO no los enumera expresamente, pero el CU024 de Diseño los contempla como extensiones; el alcance completo queda sujeto a interpretación docente. CU033 es opcional; no se afirma su validación integral ni el uso de un proveedor IA real.

## Pruebas y datos de ejemplo

Desde `api`, con el backend detenido: `mvn clean verify`. JaCoCo genera `target/site/jacoco/index.html` y `jacoco.csv`. Desde `frontend`, con Next.js detenido: `npm run build`. Resultados observados antes de este cierre: 137 tests aprobados, 13 omitidos; 83 comprobaciones REST aprobadas y 9 pruebas de regresión UI aprobadas, además de las pruebas de los flujos principales de Playwright. La cobertura por archivo de tres servicios supera el 80%; el 67% global de instrucciones no es el criterio exigido. Ver [detalle y limitaciones](documentacion/TESTING.md).

El catálogo inicial incluye datos DEMO, sin evaluaciones precargadas en una base nueva. Se pueden generar desde CU025. La carpeta `api/tools/db-demo/` contiene los SQL; usar el catálogo compatible con V5 mediante el instalador. El CSV ficticio de demostración no contiene datos reales.

## Seguridad y entrega

No versionar `api/.env`, `api/local/`, certificados privados, claves de candidatos, exportaciones, `node_modules`, `target` ni `.next`. La auditoría Gitleaks del historial previo a este cierre no detectó secretos; repetir tras los últimos cambios. El entorno HTTPS está pensado para desarrollo/demostración local, no para despliegue público de producción.

La integración funcional se verificó en una instalación existente. Debe comprobarse el nuevo lanzador y, cuando sea posible, una instalación desde cero en otro equipo antes de afirmar reproducibilidad completa.
