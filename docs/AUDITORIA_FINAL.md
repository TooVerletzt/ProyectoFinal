# Auditoría final de SOFT W-LEARN 1.0.0

**Validación técnica del 15 de diciembre de 2026 · `develop` · commit base `51a744b`**

**Veredicto: LISTO PARA ENTREGA ACADÉMICA.** Las portadas del diagnóstico y de la presentación quedaron completas para la entrega del 16/12/2026. La validación técnica previa sigue respaldada por sus evidencias. La entrega se limita al uso académico y de demostración local.

## Control de versiones

`git merge-base --is-ancestor` confirmó que las ocho ramas y sus etiquetas son alcanzables desde `develop`. `git ls-remote` confirmó que los ocho objetos de etiqueta y sus commits de destino coinciden con los de GitHub. El commit `51a744b` identifica la base de la validación técnica. El POM fija la versión 1.0.0 y su publicación sigue pendiente. [Historial](../CHANGELOG.md)

| Rama integrada | Etiqueta publicada | Commit etiquetado |
|---|---|---|
| `001-diagnostico` | `v0.1.0-diagnostico` | `365c587` |
| `002-migracion-java17` | `v0.2.0-java17` | `1a18903` |
| `003-migracion-jakarta` | `v0.3.0-jakarta` | `f5fcd84` |
| `004-glassfish` | `v0.4.0-glassfish` | `57d0e84` |
| `005-extension-funcional` | `v0.5.0-extension` | `daf5bd3` |
| `006-pruebas` | `v0.6.0-pruebas` | `faff04a` |
| `007-documentacion` | `v0.7.0-documentacion` | `8c2eab8` |
| `008-presentacion` | `v0.8.0-presentacion` | `51a744b` |

## Matriz de cumplimiento

Se contrastaron los 14 criterios de la matriz con el enunciado original de 2012, `Proy U2.pdf`, disponible como archivo local de referencia. La revisión cubre los entregables digitales en Git. [Matriz de entregables](ENTREGABLES.md) · [Inventario del enunciado](diagnostico/INVENTARIO_TECNICO.md#2-arquitectura-y-alcance)

| Requisito del docente | Resultado de la auditoría | Evidencia |
|---|---|---|
| Redacción y ortografía | Documentación de instalación, migración y pruebas revisada. | [README](../README.md) · [Migración](MIGRACION.md) · [Pruebas](PRUEBAS.md) |
| Proyecto, fuentes JSF y recursos | Fuentes y recursos disponibles en Maven. `legacy/2012` conserva el proyecto NetBeans con sus archivos de configuración. | [POM](../pom.xml) · [Vistas y recursos](../src/main/webapp/) · [Fuentes](../src/main/java/) |
| Diagramas de clases, validadores y datos | Proyecto Visual Paradigm y exportaciones legibles. Componentes y acceso a datos actuales documentados. | [Proyecto Visual Paradigm](../VP/proyecto%20JSF%20UII.vpp) · [Clases](../imagenes/modelo.jpg) · [Validadores](../imagenes/modelo.validadores.jpg) · [Arquitectura](ARQUITECTURA.md) |
| Secuencias de login y alta | Ambos diagramas están disponibles como imágenes. | [Login](../imagenes/login.jpg) · [Alta](../imagenes/alta.jpg) |
| Estructura física de la base | Diagrama original y modelo actual contrastados con el DDL. | [Diagrama](../imagenes/Diagrama%20Entidad%20-%20Relaci%C3%B3n1.jpg) · [DDL](../database/creacion.sql) |
| Creación de base, tablas, índices y datos | Carga reproducida sobre PostgreSQL 16 aislado. Encontró cuatro artículos activos, dos usuarios de demostración, un perfil con usuario asociado, cinco índices de claves primarias y el rol de aplicación. | [Esquema](../database/creacion.sql) · [Datos iniciales](../database/llenado.sql) |
| Sesión y permisos | Login de administrador y cliente. Edición accesible al administrador, denegada con HTTP 403 al cliente y redirigida a Login para visitantes. | [Validación en GlassFish](#validación-en-glassfish) · [Filtro](../src/main/java/modelo/filtro/FiltroAcceso.java) |
| Plantillas JSF | Plantillas Facelets presentes. La portada y el catálogo cargaron con la plantilla. | [Facelets](../src/main/webapp/WEB-INF/facelets/templates/) · [Portada](evidencias/glassfish/regresion/01-inicio-migrado.png) |
| Login | Dos roles autenticados y sesión rechazada con una contraseña errónea. | [Validación en GlassFish](#validación-en-glassfish) · [Vista](../src/main/webapp/login.xhtml) |
| Alta administrativa de productos | Verificada en las pruebas de integración actuales y acreditada por la regresión web. | [Prueba de integración](../src/test/java/modelo/ArticuloIT.java) · [Alta web](evidencias/pruebas/regresion-sql/web-09-alta-articulo-literal.png) |
| Modificación administrativa de productos | Verificada en integración. La regresión web acredita la persistencia y la extensión acredita la edición desde la segunda página. | [Edición web](evidencias/pruebas/regresion-sql/web-10-modificacion-articulo.png) · [Extensión](evidencias/extension-funcional/RESULTADOS.md) |
| Baja lógica administrativa | Verificada en integración y en la regresión web, incluida la permanencia de la fila. | [Baja web](evidencias/pruebas/regresion-sql/web-11-baja-logica.png) · [Persistencia](evidencias/pruebas/regresion-sql/verificacion-postgresql.txt) |
| Consulta pública del catálogo | El visitante pudo consultar los cuatro productos y aplicar y limpiar los filtros. | [Validación en GlassFish](#validación-en-glassfish) · [Vista](../src/main/webapp/consultarCatalogo.xhtml) |
| Convertidores y validadores | Conversión numérica y de fechas, validaciones estándar de Faces y validadores propios presentes. Las pruebas unitarias de validadores aprobaron. | [Conversión](../src/main/webapp/articuloEdicion.xhtml) · [Validación en login](../src/main/webapp/login.xhtml) · [Pruebas de validadores](../src/test/java/modelo/validadores/ValidadoresTest.java) |

| Entregable de modernización | Resultado | Evidencia |
|---|---|---|
| Diagnóstico, plan y línea base | Disponibles. El diagnóstico PDF abre, tiene nueve páginas y lleva la portada académica completa. | [Informe PDF](diagnostico/Informe_Diagnostico_Migracion.pdf) · [Plan](diagnostico/PLAN_MIGRACION.md) · [Línea base](evidencias/legacy/RESULTADOS.md) |
| Java 17, Jakarta EE 10, PostgreSQL 16 y GlassFish 7.1.1 | WAR 1.0.0 compilado con Java 17 y desplegado en GlassFish 7.1.1. | [POM](../pom.xml) · [Validación en GlassFish](#validación-en-glassfish) |
| Filtros y paginación | Filtros combinados verificados en el despliegue actual. La integración y la evidencia de la extensión acreditan las transiciones de página. | [Prueba de catálogo](../src/test/java/modelo/CatalogoRepositorioIT.java) · [Extensión](evidencias/extension-funcional/RESULTADOS.md) |
| Pruebas, cobertura y regresión | Suites reproducidas y cobertura contrastada con la regresión SQL. | [Pruebas y cobertura](#pruebas-y-cobertura) · [Regresión SQL](evidencias/pruebas/regresion-sql/RESULTADOS.md) |
| Instalación, historial y arquitectura | Documentación revisada y referencias de la entrega actualizadas. La instalación selecciona `develop` porque GitHub mantiene `main` como rama predeterminada. | [README](../README.md) · [Historial](../CHANGELOG.md) · [Arquitectura](ARQUITECTURA.md) |
| Historial versionado | Ocho fases integradas y etiquetas publicadas. | [Control de versiones](#control-de-versiones) |
| Presentación y revisión final | PowerPoint y PDF con la portada académica completa. Guía y preguntas disponibles. | [PowerPoint](presentacion/Presentacion_Final.pptx) · [PDF](presentacion/Presentacion_Final.pdf) · [Guía](presentacion/GUIA_EXPOSICION.md) · [Preguntas](presentacion/PREGUNTAS_Y_RESPUESTAS.md) |

## Pruebas y cobertura

`./scripts/pruebas-integracion.sh` finalizó con `BUILD SUCCESS` usando Amazon Corretto 17.0.16, Maven 3.8.7 y PostgreSQL 16.16. Surefire y Failsafe registraron los totales de la tabla. El script eliminó el contenedor temporal. Los dos avisos `PSQLException` corresponden a los escenarios de recuperación de catálogo con un bloqueo deliberado. [Script](../scripts/pruebas-integracion.sh) · [Casos de recuperación](../src/test/java/modelo/jbs/ConsultaArticulosIT.java)

| Suite actual | Aprobadas | Fallidas | Errores | Omitidas |
|---|---:|---:|---:|---:|
| Unitarias | 55 | 0 | 0 | 0 |
| Integración | 34 | 0 | 0 | 0 |

JaCoCo 0.8.12 calculó la cobertura de ambas suites. El informe local se generó en `target/site/jacoco/index.html`. Los contadores del XML de esta ejecución coinciden con la regresión SQL anterior. [Reporte histórico](evidencias/pruebas/regresion-sql/jacoco.xml)

| Métrica | Cubiertos / total | Cobertura |
|---|---:|---:|
| Líneas | 346 / 515 | 67,18 % |
| Instrucciones | 1655 / 2248 | 73,62 % |
| Ramas | 129 / 196 | 65,82 % |
| Métodos | 123 / 180 | 68,33 % |

| Ejecución funcional | Resultado | Evidencia |
|---|---|---|
| Primer despliegue en GlassFish | 14 de 17 aprobadas, 3 fallidas | [Primera ejecución](evidencias/glassfish/RESULTADOS.md) |
| Regresión de migración | 28 aprobadas, 17 repetidas y 11 adicionales | [Regresión](evidencias/glassfish/regresion/RESULTADOS.md) |
| Extensión funcional | 27 aprobadas | [Extensión](evidencias/extension-funcional/RESULTADOS.md) |
| Regresión SQL | 13 comprobaciones web aprobadas | [Regresión SQL](evidencias/pruebas/regresion-sql/RESULTADOS.md) |
| Auditoría de 1.0.0 | 7 aprobadas, 0 fallidas en Playwright | [Validación actual](#validación-en-glassfish) |

## Validación en GlassFish

El WAR generado por Maven contiene la versión 1.0.0 y se desplegó en GlassFish 7.1.1 con el nombre `proyectofinal`. El servidor lo reportó habilitado en `http://localhost:8082/ProyectoFinal/`. Playwright comprobó los flujos con contextos separados por rol.

| Caso | Resultado |
|---|---|
| Inicio | HTTP 200 y encabezado de bienvenida visible. |
| Catálogo anónimo | Cuatro artículos activos en orden por clave. Controles administrativos ausentes. |
| Filtros y Limpiar | La consulta por nombre sin distinción de mayúsculas, marca y categoría devolvió `SW00001`. Limpiar restableció los campos y los cuatro resultados. |
| Acceso anónimo a edición | HTTP 302 hacia Login, que respondió HTTP 200. |
| Contraseña incorrecta | El formulario rechazó la autenticación. |
| Administrador | Login, acciones Agregar, Modificar y Eliminar visibles y ruta de edición HTTP 200. |
| Cliente | Login, catálogo y control de selección visibles. La ruta de edición devolvió HTTP 403. |

Las consultas PostgreSQL se ejecutaron en transacciones de solo lectura antes del despliegue y después de Playwright. `SW00001`, `SW00002`, `SW00003` y `SW00004` conservan `bajalogica = 0` y sus doce columnas coinciden por SHA-256 entre ambos momentos y con las huellas de la regresión SQL. El total de productos activos sigue siendo cuatro. [Huellas de referencia](evidencias/pruebas/regresion-sql/verificacion-postgresql.txt)

## Documentación, seguridad y pendientes

- Se completaron los ocho datos académicos de las tres portadas. El PowerPoint abrió en LibreOffice y el PDF regenerado conserva 15 diapositivas en 16:9 y las cinco capturas. Se revisaron visualmente las portadas sin cortes ni campos pendientes. El texto y la representación de las páginas 2 a 9 del diagnóstico y 2 a 15 de la presentación coinciden con los PDF anteriores. [Presentación PDF](presentacion/Presentacion_Final.pdf) · [Diagnóstico PDF](diagnostico/Informe_Diagnostico_Migracion.pdf)
- La misma credencial JDBC está incrustada en `proyectoUII/src/java/modelo/AccesoDatos.java` y `script/creacion.sql` de `legacy/2012`. Una consulta de solo lectura confirmó que sigue vigente en el PostgreSQL heredado, cuyo puerto no está publicado en el host. La credencial es distinta de las de la instalación modernizada y no coincidió con sus verificadores de PostgreSQL. **Debe rotarse en el entorno heredado si sigue en uso, o revocarse si deja de utilizarse.** [Guía de GitHub sobre credenciales expuestas](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/removing-sensitive-data-from-a-repository#about-removing-sensitive-data-from-a-repository)
- Las dos cuentas de demostración de la carga histórica siguen activas en ambas bases locales. Se deben deshabilitar o cambiar sus credenciales antes de usar cualquiera de los entornos fuera de una demostración aislada. El almacenamiento de contraseñas de la aplicación sin hashes adaptativos sigue pendiente. [Decisiones de migración](MIGRACION.md#limitación-pendiente)
- El repositorio conserva dos respaldos de Visual Paradigm (`.vpp~3` y `.vpp~4`) prescindibles para el paquete académico. El archivo activo y las imágenes exportadas acreditan el diseño. `target/` y `.env` están excluidos de Git.

En la revisión documental de las portadas se conservaron el código, las pruebas, las evidencias, los datos y el historial. Las pruebas técnicas se acreditan con la ejecución anterior.
