# Pruebas automatizadas de SOFT W-LEARN

Pruebas ejecutadas el 15 de diciembre de 2026 en `006-pruebas`, commit base `daf5bd366423d7f12148ea841c70a81739e721b8`. La rama `005-extension-funcional` es antecesora de ese commit. Se usaron Amazon Corretto 17, JUnit Jupiter 5.11.4, Surefire y Failsafe 3.5.2, y JaCoCo 0.8.12.

| Suite | Ejecutadas | Aprobadas | Fallidas | Omitidas | Evidencia |
|---|---:|---:|---:|---:|---|
| Unitarias | 55 | 55 | 0 | 0 | [Surefire](unitarias.txt) |
| Integración | 24 | 24 | 0 | 0 | [Failsafe](integracion.txt) |

Las pruebas cubren fechas, permisos, validadores, serialización, búsqueda literal, filtros, paginación, altas, cambios y bajas lógicas. Las pruebas de recuperación comprobaron que el catálogo vuelve a cargar cuando PostgreSQL libera el bloqueo intencional de la tabla.

La integración corrió con PostgreSQL 16.16 en un contenedor temporal, con puerto de loopback asignado por Docker, credenciales efímeras y la fixture de 12 artículos activos y dos dados de baja. El script retiró el contenedor al terminar. Las operaciones de escritura se hicieron dentro de esa base.

## Cobertura combinada de JaCoCo

| Métrica | Cubiertas / totales | Cobertura |
|---|---:|---:|
| Líneas | 430 / 692 | 62,14 % |
| Instrucciones | 1843 / 2854 | 64,58 % |
| Ramas | 168 / 300 | 56,00 % |
| Métodos | 97 / 164 | 59,15 % |

La cobertura corresponde a la ejecución conjunta de Surefire y Failsafe sobre todo el código productivo. `CatalogoRepositorio`, `ConsultaArticulos`, `Identificado` y los tres validadores alcanzaron 100 % de líneas y ramas. El reporte conserva las clases con cobertura parcial o nula, incluida la capa web de autenticación y administración. [Detalle por clase](cobertura.txt) · [XML](jacoco.xml) · [Reporte HTML comprimido](jacoco-html.zip)

![Reporte de cobertura de JaCoCo](jacoco.png)

## Pendientes

La revisión estática identificó concatenación SQL en la autenticación, el registro y la administración de artículos, y un SQL inconsistente en el alta de clientes. La corrección corresponde a un commit independiente. [Revisión SQL](REVISION-SQL.md)

## Empaquetado

La verificación completa y el empaquetado final con Java 17 terminaron en `BUILD SUCCESS`. El empaquetado volvió a ejecutar las 55 unitarias. Se conservaron el XML, el HTML y la captura antes de limpiar `target/`. [Compilación](compilacion.txt)
