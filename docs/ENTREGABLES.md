# Matriz de entregables de SOFT W-LEARN

Abraham Castro Flores es el responsable de la modernización presentada en estos entregables. [Información académica y autoría](../README.md#información-académica-y-autoría)

Los criterios originales provienen de *Proyecto 2*, Lenguajes Web, Instituto Tecnológico de Orizaba, semestre agosto–diciembre de 2012 (`Proy U2.pdf`). La matriz identifica los archivos disponibles y la verificación de los flujos, sin asignar una calificación. [Resumen del enunciado original](diagnostico/INVENTARIO_TECNICO.md#2-arquitectura-y-alcance)

## Requisitos del docente

| Requisito | Estado | Archivo y evidencia |
|---|---|---|
| Redacción y ortografía | Documentación entregada | [Instalación y uso](../README.md) · [Migración](MIGRACION.md) · [Pruebas](PRUEBAS.md) |
| Código JSF, HTML, CSS, XHTML, recursos y configuración del proyecto | Disponible en Maven y en el histórico | [Vistas y recursos](../src/main/webapp/) · [Código Java](../src/main/java/) · [Maven](../pom.xml). El proyecto NetBeans original se encuentra en `legacy/2012:proyectoUII/`. |
| Diagramas de clases de diseño, incluidos validadores y acceso a datos | Diseño histórico disponible y componentes actuales documentados | [Visual Paradigm](../VP/proyecto%20JSF%20UII.vpp) · [Modelo de clases](../imagenes/modelo.jpg) · [Validadores](../imagenes/modelo.validadores.jpg) · [Arquitectura actual](ARQUITECTURA.md) |
| Diagramas de secuencia para login y alta del producto | Diagramas originales disponibles | [Secuencia de login](../imagenes/login.jpg) · [Secuencia de alta](../imagenes/alta.jpg) |
| Diagrama de estructura física de la base | Disponible | [Imagen original](../imagenes/Diagrama%20Entidad%20-%20Relaci%C3%B3n1.jpg) · [Modelo actual en Mermaid](ARQUITECTURA.md#modelo-de-datos) · [DDL](../database/creacion.sql) |
| Creación de base, tablas, índices y datos iniciales | Disponible | [Inicialización de la base](../README.md#3-inicializar-postgresql) · [Tablas, claves y permisos](../database/creacion.sql) · [Carga inicial](../database/llenado.sql). PostgreSQL crea los índices de las claves primarias declaradas en el DDL. |
| Manejo de sesión y permisos | Verificado | [Identidad de sesión](../src/main/java/modelo/jbs/Identificado.java) · [Filtro de edición](../src/main/java/modelo/filtro/FiltroAcceso.java) · [Regresión de sesión y permisos](evidencias/glassfish/regresion/RESULTADOS.md) |
| Plantillas JSF | Verificado | [Plantillas Facelets](../src/main/webapp/WEB-INF/facelets/templates/) · [Portada](evidencias/glassfish/regresion/01-inicio-migrado.png) |
| Login | Verificado para ambos roles y rechazo de credenciales erróneas | [Vista Login](../src/main/webapp/login.xhtml) · [Regresión SQL](evidencias/pruebas/regresion-sql/RESULTADOS.md#validación-de-glassfish) |
| Alta del producto principal por administrador | Verificado | [Operaciones de artículo](../src/main/java/modelo/Articulo.java) · [Alta por interfaz](evidencias/pruebas/regresion-sql/web-09-alta-articulo-literal.png) · [Persistencia](evidencias/pruebas/regresion-sql/verificacion-postgresql.txt) |
| Modificación del producto principal por administrador | Verificado | [Edición](../src/main/webapp/articuloEdicion.xhtml) · [Modificación por interfaz](evidencias/pruebas/regresion-sql/web-10-modificacion-articulo.png) |
| Baja lógica del producto principal por administrador | Verificado | [Baja por interfaz](evidencias/pruebas/regresion-sql/web-11-baja-logica.png) · [Fila conservada en PostgreSQL](evidencias/pruebas/regresion-sql/verificacion-postgresql.txt) |
| Consulta pública del catálogo | Verificado | [Vista del catálogo](../src/main/webapp/consultarCatalogo.xhtml) · [Catálogo anónimo y filtros](evidencias/extension-funcional/RESULTADOS.md) |
| Convertidores, validadores estándar y validadores propios | Verificado | [Campos y conversión de fechas](../src/main/webapp/articuloEdicion.xhtml) · [Validadores Java](../src/main/java/modelo/validadores/) · [Pruebas](evidencias/pruebas/regresion-sql/unitarias.txt) |

## Entregables de la modernización

| Requisito | Estado | Archivo y evidencia |
|---|---|---|
| Diagnóstico, plan y línea base | Entregado y verificado. Informe PDF de nueve páginas con portada académica completa. | [Informe PDF](diagnostico/Informe_Diagnostico_Migracion.pdf) · [Plan](diagnostico/PLAN_MIGRACION.md) · [Ejecución heredada](evidencias/legacy/RESULTADOS.md) |
| Java 17, Jakarta EE 10, PostgreSQL 16 y despliegue en GlassFish 7.1.1 | Verificado | [POM](../pom.xml) · [Despliegue](evidencias/pruebas/regresion-sql/despliegue.txt) · [Decisiones técnicas](MIGRACION.md) |
| Filtros y paginación | Verificado | [Repositorio](../src/main/java/modelo/CatalogoRepositorio.java) · [27 pruebas funcionales](evidencias/extension-funcional/RESULTADOS.md) |
| Pruebas, cobertura y regresión | Verificado | [Guía reproducible](PRUEBAS.md) · [28 casos de regresión de migración](evidencias/glassfish/regresion/RESULTADOS.md) · [55 unitarias, 34 de integración, 13 web y cobertura](evidencias/pruebas/regresion-sql/RESULTADOS.md) |
| Instalación, historial, arquitectura y documentación de entrega | Entregado | [README](../README.md) · [Changelog](../CHANGELOG.md) · [Arquitectura](ARQUITECTURA.md) · [Migración](MIGRACION.md) |
| Historial versionado de las ocho fases y preparación de 1.0.0 | Verificado | [Historial de versiones](../CHANGELOG.md) · [Ramas y etiquetas publicadas](AUDITORIA_FINAL.md#control-de-versiones) |
| Presentación y revisión integradora final | Portada académica completa y verificada en PowerPoint y PDF. Entregables listos para la revisión académica. | [PowerPoint](presentacion/Presentacion_Final.pptx) · [PDF](presentacion/Presentacion_Final.pdf) · [Guía](presentacion/GUIA_EXPOSICION.md) · [Auditoría final](AUDITORIA_FINAL.md) |

La rotación de la credencial JDBC heredada está verificada. Sigue pendiente migrar el almacenamiento de contraseñas de usuarios a hashes adaptativos. [Estado de seguridad](AUDITORIA_FINAL.md#documentación-seguridad-y-pendientes)
