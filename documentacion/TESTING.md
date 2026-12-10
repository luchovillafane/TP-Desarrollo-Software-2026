# Pruebas Automatizadas y Cobertura de Código

Este documento detalla cómo ejecutar la suite de pruebas del backend (`api/`) y cómo generar e inspeccionar el informe de cobertura con **JaCoCo**.

## Requisitos previos

- **Java 21** (JDK 21 configurado en `JAVA_HOME` / `PATH`).
- **Apache Maven** (`mvn`).

Las pruebas unitarias y de seguridad/controladores se ejecutan de forma aislada (con JUnit 5 y Mockito) y **no requieren Docker, PostgreSQL ni LDAP activos**.

## Ejecutar todas las pruebas

Desde la raíz del repositorio (`TP-Desarrollo-Software-2026`), ingresar a la carpeta `api` (donde reside el `pom.xml`) y ejecutar Maven:

```cmd
cd api
mvn test