# Diagnóstico de compatibilidad y riesgos

## 1. Hallazgos verificables

| ID | Evidencia en `proyectoUII/` | Hallazgo / acción | Prioridad |
|---|---|---|---|
| D01 | `nbproject/project.properties` | Java 6 y referencias a librerías/servidor del IDE; sustituir compilación por Maven con release 17. | Alta |
| D02 | `src/java/modelo/jbs/` | Cuatro beans nativos eliminados en Faces 4; migrar a CDI. | Alta |
| D03 | `src/java/modelo/validadores/` y `filtro/FiltroAcceso.java` | APIs `javax.faces` y `javax.servlet`; migrar imports y validar contratos. | Alta |
| D04 | `web/WEB-INF/web.xml` | Servlet 3.0, `javax.faces.PROJECT_STAGE`, `javax.faces.webapp.FacesServlet`; actualizar a Jakarta. | Alta |
| D05 | XHTML y plantillas | Namespaces Java EE antiguos, expresiones EL y convertidores; actualizar y verificar renderizado. | Alta |
| D06 | `LoginJB.login()` y `Identificado` | Creación manual del objeto de sesión y acceso a sesión posiblemente nula; usar CDI e invalidación coherente. | Alta |
| D07 | `FiltroAcceso` y `EdicionArticulo.almacena()` | Filtro no registrado en el descriptor ni por anotación; no hay comprobación explícita de administrador en almacena. Proteger ruta y operación. | Alta |
| D08 | `AccesoDatos.java`, `Articulo.java`, `Usuario.java` | SQL por concatenación y credenciales embebidas; parametrizar y externalizar, sin publicar secretos. | Alta |
| D09 | `AccesoDatos.java` | `Class.forName(...).newInstance()` y `finalize()`; usar JDBC moderno y cierre determinista de recursos. | Media |
| D10 | `Identificado`, `EdicionArticulo` | Beans serializables contienen `Usuario` y `Articulo` que no implementan Serializable; revisar estado completo de sesión CDI. | Alta |
| D11 | `script/creacion.sql` | Base LATIN1 y creación de usuario; revisar encoding, locale, permisos y orden de ejecución. | Alta |
| D12 | `articuloEdicion.xhtml` | Patrones `yyy` y `YYYY`; verificar fechas cercanas a cambio de año y corregir a `yyyy` si procede. | Media |

No todos los JAR antiguos son necesariamente incompatibles con Java 17 por bytecode; la incompatibilidad de APIs de la plataforma Jakarta y el mantenimiento son razones distintas. No se han obtenido todavía errores de compilación reales.

## 2. Migración de paquetes y beans

| API original | API propuesta |
|---|---|
| `javax.faces.application`, `.component`, `.context`, `.validator` | Equivalentes `jakarta.faces.*` |
| `javax.servlet`, `javax.servlet.http` | `jakarta.servlet`, `jakarta.servlet.http` |
| `javax.faces.bean.ManagedBean` | `jakarta.inject.Named` |
| `javax.faces.bean.RequestScoped`, `.SessionScoped` | `jakarta.enterprise.context.RequestScoped`, `.SessionScoped` |

Conservar `java.sql`, `java.io` y demás APIs de Java SE. No aplicar sustitución global de `javax.*`; por ejemplo `javax.sql` sigue siendo Java SE.

| Clase | Nombre EL a conservar | Ámbito CDI |
|---|---|---|
| ConsultaArticulos | oConsArticulos | RequestScoped |
| LoginJB | oLogin | RequestScoped |
| EdicionArticulo | oEdicion | SessionScoped |
| Identificado | oIdentificado | SessionScoped |

Inyectar `Identificado` mediante CDI en login y control de acceso. Conservar primero los ámbitos originales; para filtros/paginación, evaluar ViewScoped para mantener estado entre postbacks. Los IDs `modelo.ValidarFechaSalida`, `modelo.ValidarUsuarioNombre` y `modelo.ValidarUsuarioPsswd` deben mantenerse; revisar el tipo genérico de Validator y el tratamiento de valores nulos. Las reglas originales de usuario (3-20 alfanuméricos) y contraseña (6-12 alfanuméricos) forman parte de la regresión, sin confundirlas con una política de seguridad moderna.

## 3. Descriptores y vistas

`web.xml`: cambiar al esquema Jakarta Servlet 6.0, actualizar servlet y parámetro de Faces, preservar `/faces/*`, sesión de 30 minutos y bienvenida `faces/index.xhtml`. No se encontró `faces-config.xml` ni `beans.xml` en las fuentes; incorporar ambos (Faces 4.0 y CDI 4.0) para la configuración objetivo. `META-INF/context.xml` es configuración heredada de Tomcat, revisar y excluir del WAR de GlassFish si no aplica.

| Namespace anterior | Destino |
|---|---|
| `http://java.sun.com/jsf/html` | `jakarta.faces.html` |
| `http://java.sun.com/jsf/core` | `jakarta.faces.core` |
| `http://java.sun.com/jsf/facelets` | `jakarta.faces.facelets` |
| `http://java.sun.com/jsp/jstl/core` | `jakarta.tags.core` |

Revisar las siete vistas: `index.xhtml`, `login.xhtml`, `articuloEdicion.xhtml`, `consultarCatalogo.xhtml`, `consultarCatalogo_1.xhtml`, `consultarCatalogo_2.xhtml`, `registrarCliente.xhtml`. Revisar las nueve plantillas en `WEB-INF/facelets/templates/`: `bottom`, `encabezado`, `login`, `menu`, `pie`, `plantilla`, `plantillaIndex`, `right`, `top`. Mantener recursos, rutas, IDs de validación, navegación y apariencia; identificar qué variantes de catálogo son realmente alcanzables antes de retirar cualquiera.

## 4. Decisiones y límites

La prioridad es preservar las reglas de negocio del PDF original. Los defectos de autorización y SQL se registrarán aparte como correcciones necesarias; no se presentarán como comportamiento previamente verificado. La exposición pública del repositorio requiere autorización del docente y revisión de datos/credenciales del historial; rotar credenciales reales si se publicaron. No se registran valores secretos en este informe. La prueba de ejecución original en entorno aislado sigue pendiente.
