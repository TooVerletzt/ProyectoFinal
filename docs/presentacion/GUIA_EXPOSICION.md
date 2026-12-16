# Guía de exposición de SOFT W-LEARN

Completa los campos editables de la portada en PowerPoint con los datos académicos confirmados. La presentación está pensada para unos 12 minutos, con cerca de un minuto para cada resultado técnico importante. Mantén abiertas las evidencias de pruebas y arquitectura para la ronda de preguntas. [PowerPoint](Presentacion_Final.pptx) · [PDF](Presentacion_Final.pdf)

## 1. Portada

Presenta SOFT W-LEARN como la modernización de una aplicación JSF de 2012. Anticipa que mostrarás el sistema previo, las decisiones de migración y la evidencia que respalda los resultados. [README](../../README.md)

## 2. Contexto y objetivo

Explica los tres flujos que dan sentido al trabajo. El catálogo es público, el cliente puede iniciar sesión y el administrador autenticado gestiona los artículos. En una baja lógica el registro permanece en PostgreSQL y desaparece del catálogo activo. [Requisitos del docente](../ENTREGABLES.md)

## 3. Diagnóstico de la aplicación de 2012

Aclara qué información proviene del proyecto original y cuál de la reconstrucción. Java 6, Java EE 6 y Ant se identificaron en el código y la configuración heredados. El WAR de referencia se probó en Tomcat 9.0.125 con Java 8, Mojarra 2.1.1 FCS y PostgreSQL 16. Esa ejecución comprobó portada, catálogo y login. [Inventario](../diagnostico/INVENTARIO_TECNICO.md) · [Línea base](../evidencias/legacy/RESULTADOS.md)

## 4. Problemas y riesgos

Describe las dependencias del IDE y de las APIs antiguas, la revisión del filtro de acceso y la concatenación SQL. Distingue esos riesgos de los defectos observados al ejecutar el WAR, como el formulario de edición sin datos y la referencia de un cliente a una cuenta que no existía. [Diagnóstico](../diagnostico/DIAGNOSTICO.md) · [Línea base](../evidencias/legacy/RESULTADOS.md)

## 5. Plan de migración

Recorre la secuencia diagnóstico, Java 17, Jakarta, GlassFish, extensión y pruebas. Explica que el orden permitió separar problemas de compilación y despliegue de cambios funcionales. El primer despliegue sirvió para corregir defectos antes de añadir filtros y paginación. [Plan de migración](../diagnostico/PLAN_MIGRACION.md) · [Changelog](../../CHANGELOG.md)

## 6. Comparativa tecnológica antes y después

Contrasta Ant y NetBeans con Maven, y las APIs Java EE con Jakarta EE. Resalta que se mantiene el modelo de vistas con Facelets y el acceso a PostgreSQL por JDBC. Si preguntan por dos versiones de Java en el sistema anterior, distingue el nivel Java 6 de la configuración original del Java 8 usado para ejecutar el WAR de referencia. [Inventario](../diagnostico/INVENTARIO_TECNICO.md) · [POM](../../pom.xml)

## 7. Java 17, Jakarta EE y CDI

Explica que Maven fija `release=17` y que GlassFish proporciona la API Jakarta EE mediante el alcance `provided`. Los namespaces de Faces y Servlet cambiaron de `javax` a `jakarta`. Los beans con `@Named` usan solicitud para login y registro, sesión para identidad y edición, y vista para mantener los filtros entre envíos. GlassFish 7.1.1 admite Java 17 y GlassFish 8 requiere al menos Java 21. [Migración](../MIGRACION.md)

## 8. Arquitectura y despliegue

Sigue el diagrama de izquierda a derecha. El navegador llega a FacesServlet, Facelets presenta la vista, CDI gestiona el flujo y JDBC envía las consultas parametrizadas a PostgreSQL. Explica que la protección se aplica a la ruta de edición y a la acción del bean. Señala la aplicación `proyectofinal` habilitada en la captura de GlassFish. [Arquitectura](../ARQUITECTURA.md) · [Despliegue verificado](../evidencias/pruebas/regresion-sql/despliegue.txt)

## 9. Defectos encontrados y corregidos

Usa el ejemplo de la fecha de salida. El alta de `2026-12-01` llegó a guardarse como `2026-11-30` al pasar un instante de GMT a la zona de la JVM. Con `LocalDate` y `DATE` se guarda el día elegido. La regresión también verificó precarga y persistencia en edición, gráficos de respaldo y ausencia de la solicitud a `main.jpg`. Presenta como cambio posterior la parametrización JDBC y el alta transaccional de cuenta y perfil. [Correcciones de GlassFish](../evidencias/glassfish/regresion/CORRECCIONES.md) · [Regresión SQL](../evidencias/pruebas/regresion-sql/RESULTADOS.md)

## 10. Filtrado y paginación

Muestra en la captura el texto de búsqueda, marca y categoría. El filtro de texto busca en nombre o clave sin distinguir mayúsculas, y el listado aplica solo a productos activos. Explica que el conteo y la página comparten criterios y que `ORDER BY clave`, `LIMIT` y `OFFSET` estabilizan el recorrido. Con seis artículos y tamaño de cinco se comprobó una segunda página de un artículo, la edición desde esa página y el reinicio al filtrar. [Repositorio](../../src/main/java/modelo/CatalogoRepositorio.java) · [Evidencia de la extensión](../evidencias/extension-funcional/RESULTADOS.md)

## 11. Capturas comparativas

Señala el fondo, el menú y la imagen principal en las dos portadas. Las imágenes son recortes de capturas reales del WAR heredado en Tomcat y de la aplicación migrada en GlassFish. La comparación píxel a píxel de la corrección de `main.jpg` pertenece a otra pareja de capturas, ambas tomadas en GlassFish. [Portada heredada](../evidencias/legacy/Captura%20desde%202026-12-14%2001-28-24.png) · [Portada migrada](../evidencias/glassfish/regresion/01-inicio-migrado.png) · [Comparación de recursos](../evidencias/glassfish/regresion/CORRECCIONES.md)

## 12. Pruebas unitarias, integración y regresión

Presenta primero las **55 unitarias y 34 de integración aprobadas** de la regresión SQL. Surefire comprueba reglas, validadores y serialización. Failsafe usa PostgreSQL temporal para verificar la persistencia, los permisos de autenticación y el registro.

Lee después las ejecuciones funcionales por separado. La primera validación en GlassFish tuvo 14 aprobadas de 17. La regresión de migración tuvo 28 aprobadas, con 17 casos repetidos y 11 adicionales, incluidos dos comprobados con Java. La extensión tuvo 27 aprobadas y la regresión SQL en navegador, 13. Las matrices se solapan. [Resultados de pruebas](../PRUEBAS.md)

## 13. Cobertura JaCoCo

Lee los cuatro porcentajes con su denominador. Son **346 de 515 líneas (67,18 %)**, **1655 de 2248 instrucciones (73,62 %)**, **129 de 196 ramas (65,82 %)** y **123 de 180 métodos (68,33 %)**. El informe combina Surefire y Failsafe sobre código productivo. La evidencia de navegador se registra por separado. [XML](../evidencias/pruebas/regresion-sql/jacoco.xml) · [Detalle por clase](../evidencias/pruebas/regresion-sql/cobertura.txt)

## 14. Control de versiones y entregables

Explica cómo las etiquetas `v0.1.0-diagnostico` a `v0.7.0-documentacion` relacionan el código y la evidencia de cada fase. El changelog llega hasta la fase de pruebas y la etiqueta `v0.7.0-documentacion` identifica el hito documental que contiene esta rama de presentación. Usa la matriz para ubicar rutas concretas en respuesta a preguntas del docente. [Changelog](../../CHANGELOG.md) · [Matriz de entregables](../ENTREGABLES.md)

## 15. Conclusiones y mejoras futuras

Cierra con lo verificado. La aplicación conserva consulta pública, login y administración por rol. Las pruebas acreditan los filtros y la paginación, el registro transaccional y las bajas lógicas. El pendiente principal es migrar el almacenamiento de contraseñas a hashes adaptativos con sal antes de un uso fuera de la demostración local. También queda ampliar la comprobación automatizada de los caminos web. [Limitación](../MIGRACION.md#limitación-pendiente) · [Regresión SQL](../evidencias/pruebas/regresion-sql/RESULTADOS.md)
