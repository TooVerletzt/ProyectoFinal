# Historial de cambios

Maven usa la versión `1.0.0` y genera `proyecto-final.war`. El historial conserva las etiquetas publicadas de las ocho fases. [POM](pom.xml)

## 1.0.0 · Preparación de la entrega académica

- Fijó la versión de Maven en `1.0.0` y verificó la compilación, el despliegue y la suite completa en Java 17.
- Contrastó los entregables, los datos originales y las etiquetas publicadas. La publicación de 1.0.0 queda pendiente de completar los datos de las portadas académicas. [Auditoría final](docs/AUDITORIA_FINAL.md)

## v0.8.0-presentacion · 15 de diciembre de 2026

- Incorporó la presentación de 15 diapositivas en PowerPoint y PDF con capturas y resultados de las fases verificadas.
- Añadió una guía de exposición y preguntas para la defensa técnica. [Presentación PDF](docs/presentacion/Presentacion_Final.pdf) · [Guía](docs/presentacion/GUIA_EXPOSICION.md)

## v0.7.0-documentacion · 15 de diciembre de 2026

- Documentó la instalación desde cero, la arquitectura, las decisiones de migración y la reproducción de las pruebas.
- Relacionó los requisitos académicos con el repositorio y las evidencias. [README](README.md) · [Matriz de entregables](docs/ENTREGABLES.md)

## v0.6.0-pruebas · 15 de diciembre de 2026

- Incorporó JUnit Jupiter, Surefire, Failsafe, JaCoCo y el script de integración con PostgreSQL temporal.
- Parametrizó la autenticación, el registro y las operaciones de artículos con JDBC. El alta web de clientes guarda la cuenta y el perfil con una sola transacción.
- Registró 55 pruebas unitarias, 34 de integración y 13 comprobaciones web de regresión SQL aprobadas. [Regresión SQL y cobertura](docs/evidencias/pruebas/regresion-sql/RESULTADOS.md)

## v0.5.0-extension · 15 de diciembre de 2026

- Añadió búsqueda por nombre o clave sin distinción de mayúsculas, filtros combinables de marca y categoría, y el botón Limpiar.
- Incorporó paginación en PostgreSQL con tamaños de 5, 10 y 20, orden por clave y conteo de resultados activos.
- Verificó 27 casos funcionales, incluida la edición desde la segunda página y las restricciones de los tres roles. [Evidencia de la extensión](docs/evidencias/extension-funcional/RESULTADOS.md)

## v0.4.0-glassfish · 14 de diciembre de 2026

- Externalizó la configuración JDBC y actualizó los scripts para PostgreSQL 16. Desplegó el WAR en GlassFish 7.1.1 con Java 17.
- Corrigió las rutas de recursos gráficos, retiró la referencia a `main.jpg` y añadió una imagen local para artículos sin JPG empacado.
- Migró las fechas de salida a `LocalDate` y retiró el ajuste manual de un día en edición.
- La primera ejecución obtuvo 14 aprobadas de 17. Tras las correcciones se aprobaron los 17 casos repetidos y 11 adicionales. [Primera ejecución](docs/evidencias/glassfish/RESULTADOS.md) · [Regresión](docs/evidencias/glassfish/regresion/RESULTADOS.md)

## v0.3.0-jakarta · 14 de diciembre de 2026

- Migró Faces y Servlet de `javax` a `jakarta` y adaptó los managed beans a CDI.
- Actualizó los descriptores, namespaces Facelets y validadores. Los ámbitos y la inyección de identidad se adaptaron a la nueva plataforma.
- Verificó la compilación y generación del WAR con Jakarta EE 10. [Evidencia de compilación Jakarta](docs/evidencias/jakarta/compilacion.txt)

## v0.2.0-java17 · 14 de diciembre de 2026

- Reorganizó el proyecto bajo la estructura Maven y fijó la compilación en Java 17.
- Retiró la configuración heredada de Ant y NetBeans de la rama de migración y sustituyó constructores Java obsoletos.
- Registró el entorno de compilación y los bloqueos de `javax` que se resolvieron en la fase Jakarta. [Entorno Java 17](docs/evidencias/java17/entorno.txt)

## v0.1.0-diagnostico · 14 de diciembre de 2026

- Incorporó el inventario, el diagnóstico de incompatibilidades, el plan y la matriz de pruebas.
- Ejecutó el WAR original en un entorno aislado con Tomcat, Java 8 y PostgreSQL 16. Documentó los flujos comprobados y los defectos preexistentes. [Informe de diagnóstico](docs/diagnostico/Informe_Diagnostico_Migracion.pdf) · [Línea base heredada](docs/evidencias/legacy/RESULTADOS.md)

## Proyecto original · 2012

SOFT W-LEARN se desarrolló con JSF y plantillas, Java EE, NetBeans y Ant, con acceso JDBC a PostgreSQL. La rama `legacy/2012` conserva la importación del código, los recursos y el diseño original en el commit `57c54ec`. [Inventario del sistema heredado](docs/diagnostico/INVENTARIO_TECNICO.md)
