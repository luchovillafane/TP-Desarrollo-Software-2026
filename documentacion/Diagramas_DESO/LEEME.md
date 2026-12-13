# Diagramas de DESO — Grupo 27

Base: entrega de Diseño Etapa 8 y parches CU013, CU017, CU009, CU006, CU024/CU029, PATRONES_backend_v2 e INTEGRACION_NEXT_backend (backend hasta el commit informado `2efc237`, integrado mediante PR #1). Contrastado parcialmente con la copia de código versionado facilitada el 13/12/2026. Las vistas representan el diseño de los flujos y patrones; no constituyen una traza de ejecución ni una auditoría exhaustiva de todos los métodos y clases.

## Contenido
- A1: diagrama de clases de evolución, actualizado a partir del original. Conserva elementos de diseño previo fuera de alcance y no pretende enumerar toda la infraestructura Spring ni las implementaciones JDBC. En particular, la generación IA opcional incluye en Java `GeneracionPreguntasController` y `GestorGeneracionPreguntas`, no detallados en A1; el CU021 referencia CU033 como subflujo opcional. Si se exige un modelo exhaustivo de implementación, deben incorporarse también estas clases y las restantes clases técnicas omitidas.
- A3–A7: secuencias originales CU020, CU021, CU025, CU026, CU028; CU025 incorpora Builder, CU026 Strategy. UI es un límite lógico que agrupa Next.js, proxy y controlador REST. Las secuencias no son trazas de red ni del framework.
- A8: despliegue DESO actualizado (Next.js, proxy HTTPS, Spring Boot, PostgreSQL y LDAP).
- A9–A17: secuencias adicionales CU013, CU017, CU009, CU029, CU024, CU006, CU001, CU022 y CU023. En los casos de alta, la transacción representa el callback que invoca EjecutorTransaccional, no llamadas de SQL efectuadas por la UI.
- P1–P4: vistas focalizadas de los cuatro patrones adicionales.

## Justificación de los patrones
- **Adapter (CU006):** CandidatosController crea AdaptadorArchivoMultipart, que implementa ArchivoImportable. El gestor recibe esa interfaz en lugar de depender del tipo HTTP MultipartFile; el lector CSV sigue trabajando con bytes. Target: ArchivoImportable; Adapter: AdaptadorArchivoMultipart; Adaptee: MultipartFile; Client: GestorImportacionCandidatos.
- **Strategy (CU026):** GestorCuestionarios depende de EstrategiaSeleccionPreguntas y recibe SelectorPreguntasAleatorias como implementación. Se mantiene el algoritmo de dos preguntas por factor y se facilita sustituirlo en pruebas, sin añadir otras estrategias de producción. Context: GestorCuestionarios; Strategy: interfaz; ConcreteStrategy: SelectorPreguntasAleatorias.
- **Builder (CU025):** GestorEvaluaciones configura ModeloEvaluacionBuilder, agrega competencias históricas y construye ModeloEvaluacion al confirmar. Separa el armado de la configuración y la lista de competencias de la creación final. Es un builder concreto con API fluida, sin director ni interfaz de builder independiente.
- **Factory Method (CU001):** FabricaPrincipal define el método abstracto crearPrincipal; FabricaPrincipalConsultor y FabricaPrincipalCandidato concretan la creación de PrincipalConsultor y PrincipalCandidato. Los consumidores son ProveedorAutenticacionConsultor y ServicioAutenticacionCandidato. La fábrica no autentica: recibe datos de identidad previamente validados.

## DER
Conservar A2 original (drawio y SVG). Las migraciones V6–V9 no crean tablas ni cambian cardinalidades. Agregan índices únicos de código y nombre normalizados para competencia, factor y puesto; nombre normalizado de empresa y opción de respuesta; orden de factor por competencia vigente (parcial WHERE NOT eliminado); descripción normalizada de ítem por opción de respuesta. Consultar SQL en api/src/main/resources/db/migration. El índice de nombre/código considera también bajas históricas. El A8 original de Diseño se conserva como antecedente; usar el A8 de esta carpeta para el despliegue DESO.

## Alcance y revisión
CU024 en Diseño incluye las extensiones CU030 y CU031. DESO enumera CU024 y CU029 pero no CU030/031; el backend reconstruido cubre búsqueda, detalle y alta, no modificación/baja. Confirmar con el docente o completar si se exige. No se presenta como cumplimiento de los flujos ausentes. Los DTO reflejan el contrato del backend, no la implementación visual final de los compañeros.

## Renderizado
Los 20 diagramas de DESO se entregan en SVG vectorial, con sus fuentes editables. El A1 se reorganizó en una sola lámina: su archivo `.drawio` es la fuente de la distribución gráfica definitiva y su `.puml` conserva el modelo original. No regenerar el SVG de A1 desde PlantUML porque se perdería esa distribución. Para actualizar A1, mantener sincronizados ambos modelos y exportar el SVG desde Draw.io.

Los demás diagramas utilizan PlantUML UTF-8. Generar únicamente el archivo modificado, por ejemplo desde CMD dentro de esta carpeta (si el JAR está en `%TEMP%`):

```cmd
java -jar "%TEMP%\plantuml.jar" -charset UTF-8 -tsvg A6_CU026_Completar_Cuestionario_DESO.puml
```

La revisión gráfica de las versiones recibidas fue satisfactoria; tras cualquier modificación, comprobar de nuevo el SVG. Se conserva el diagrama de despliegue de Diseño como antecedente; el A8 de DESO representa la arquitectura integrada. No borrar los originales de Diseño.
