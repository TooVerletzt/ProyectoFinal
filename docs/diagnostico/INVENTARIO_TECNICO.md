# Inventario técnico

**Referencia:** proyecto original de 2012, archivo `Proyecto.rar`; rama `legacy/2012`, commit `57c54ec` según el historial local compartido. Inspección estática; sin ejecución del sistema.

## 1. Componentes y dependencias

| Componente original | Evidencia | Destino propuesto |
|---|---|---|
| Java 6 | `javac.source=1.6`, `javac.target=1.6` | JDK 17, `release=17` |
| Java EE 6 Web | `j2ee.platform=1.6-web` | Jakarta EE 10 Web Profile |
| Ant / NetBeans | `build.xml`, `nbproject/project.properties` | Maven, WAR |
| Tomcat | Referencias `catalina.jar`, `servlet-api.jar` en propiedades | GlassFish 7.1.1 |
| JSF 2.0 | `libs.jsf20.classpath`; `jsf-api.jar`, `jsf-impl.jar` | Faces 4.0 del servidor |
| JSTL 1.1 | `libs.jstl11.classpath`; `jstl.jar`, `standard.jar` | Jakarta Tags 3.0 del servidor |
| PostgreSQL JDBC 9.1-901 JDBC4 | Nombre del JAR original | pgJDBC 42.7.x, fijar versión al implementar |
| Servlet 3.0 | `web/WEB-INF/web.xml` | Servlet 6.0 |
| PostgreSQL, versión original no identificada | `script/creacion.sql`, `script/llenado.sql` | PostgreSQL 16 propuesto |

Las etiquetas JSF y JSTL se deducen de la configuración; no se ha verificado la versión exacta de cada implementación dentro de sus JAR. Los cinco JAR aparecen en `proyectoUII/build/web/WEB-INF/lib/` del RAR, no en la estructura fuente importada.

## 2. Arquitectura y alcance

- Presentación: 16 XHTML (7 en la raíz web y 9 plantillas), CSS, JavaScript e imágenes.
- Control: 4 managed beans, 3 validadores y 1 filtro Servlet.
- Modelo: 6 clases (`AccesoDatos`, `Articulo`, `Cliente`, `Direccion`, `Usuario`, `Venta`). Total: 14 clases Java fuente.
- Persistencia: JDBC y cinco tablas (`articulo`, `cliente`, `venta`, `direccion`, `usuario`). `creacion.sql` declara la base `tiendasw` con LATIN1; `llenado.sql` aporta datos iniciales.
- Diseño: archivos Visual Paradigm en `VP/` y diagramas/imágenes en `imagenes/`.

Flujo principal: XHTML/Facelets -> managed bean -> modelo -> JDBC -> PostgreSQL. `ConsultaArticulos.getLista()` llama a `Articulo.buscarTodos()`; la consulta incluye `bajalogica=0`. `Articulo.eliminar()` actualiza la bandera a 1 sin borrar físicamente el registro.

El PDF de 2012 exige login, administración de altas/cambios/bajas lógicas exclusivamente por administrador autenticado y consulta pública. La vista `registrarCliente.xhtml` existe, pero su presencia no demuestra que el registro completo esté implementado. No se detectaron pruebas automatizadas en el código fuente examinado.
