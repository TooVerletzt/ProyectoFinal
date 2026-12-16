# Migración de SOFT W-LEARN

La aplicación original de 2012 usaba Java EE 6, JSF, Ant y NetBeans. Se conservó su código en `legacy/2012`. La reconstrucción de referencia ejecutó el WAR original con Mojarra 2.1.1 en Tomcat 9 y Java 8, usando PostgreSQL 16 de forma aislada. Se comprobaron la portada, el catálogo y el login de administrador, y se documentaron fallos preexistentes en edición, navegación y datos iniciales. [Diagnóstico](diagnostico/Informe_Diagnostico_Migracion.pdf) · [Línea base](evidencias/legacy/RESULTADOS.md)

## Decisiones técnicas

| Tema | Decisión aplicada |
|---|---|
| Java y empaquetado | Migrar la estructura a Maven y compilar con `release=17`. El artefacto desplegable es `target/proyecto-final.war`, con pgJDBC de alcance `runtime` y Jakarta EE Web API de alcance `provided`. |
| API empresarial | Sustituir los imports de Faces y Servlet de `javax.*` por `jakarta.*`. Adoptar los namespaces `jakarta.faces.html`, `jakarta.faces.core`, `jakarta.faces.facelets` y `jakarta.tags.core`, y los descriptores de Faces 4.0, Servlet 6.0 y CDI 4.0. Las APIs de Java SE como `java.sql` se conservan. |
| CDI y sesiones | Pasar de managed beans JSF a `@Named` e inyección CDI. Usar ámbitos de solicitud para autenticación, de sesión para identidad y edición, y de vista para el catálogo con filtros y paginación. El inicio de sesión cambia el identificador de sesión y Logout lo invalida. |
| Servidor | Usar GlassFish 7.1.1 por su compatibilidad con Java 17 y Jakarta EE 10. GlassFish 8 requiere Java 21 como mínimo y corresponde a Jakarta EE 11. |
| Fechas | Representar la salida del artículo con `LocalDate` en Faces y Java. Mantener `DATE` en PostgreSQL y enlazar directamente el valor por JDBC, sin ajustes de días. |
| JDBC y datos iniciales | Configurar `AccesoDatos` mediante variables de entorno. Enlazar parámetros para el catálogo, autenticación, clientes y operaciones sobre artículos. El alta de cliente crea cuenta y perfil en una transacción y revierte el alta si falla una escritura. |

[Configuración Maven](../pom.xml) · [Descriptores Jakarta](../src/main/webapp/WEB-INF/) · [Notas oficiales de GlassFish 7.1.1](https://glassfish.org/docs/7.1.1/release-notes.html) · [Notas oficiales de GlassFish 8](https://glassfish.org/docs/latest/release-notes.html)

## Defectos y correcciones comprobadas

| Hallazgo | Corrección | Evidencia |
|---|---|---|
| Datos iniciales con referencia de cliente sin usuario asociado | Los scripts cargan primero el usuario y después el perfil con la misma clave. | [Datos iniciales](../database/llenado.sql) |
| Edición y baja heredadas con formularios sin datos | La vista administrativa precarga el artículo seleccionado, valida el rol y ejecuta la operación correspondiente. | [Regresión de edición y baja](evidencias/glassfish/regresion/RESULTADOS.md) |
| El alta convertía medianoche GMT a la zona local de la JVM y persistía el día anterior | `LocalDate` eliminó la conversión a un instante y se retiró la compensación manual de un día en edición. Se verificaron fin e inicio de mes y año, fecha bisiesta y rechazo de fechas inválidas. | [Corrección de fechas](evidencias/glassfish/regresion/CORRECCIONES.md) |
| Recursos gráficos inexistentes en la portada y los artículos nuevos | Se retiró la referencia obsoleta a `main.jpg` y se resuelve un SVG local cuando no hay JPG. Las capturas de portada se compararon píxel a píxel. | [Corrección de recursos](evidencias/glassfish/regresion/CORRECCIONES.md) |
| El SQL concatenado podía interpretar texto como SQL y el alta de cliente tenía columnas y valores inconsistentes | Los métodos usan `PreparedStatement`. Se conectó el formulario de registro existente y se verificaron el guardado conjunto, la llave foránea, el rechazo de duplicados y el tratamiento literal de la puntuación. | [Regresión SQL](evidencias/pruebas/regresion-sql/RESULTADOS.md) |

## Limitación pendiente

El PostgreSQL heredado rechazó la contraseña JDBC histórica tras la rotación. GlassFish usa una credencial independiente. El WAR heredado conserva su configuración original y requiere actualizar su conexión únicamente si se vuelve a ejecutar. [Verificación de la rotación](AUDITORIA_FINAL.md#documentación-seguridad-y-pendientes)

El esquema conserva contraseñas en texto sin hashes adaptativos. La parametrización separa los datos del SQL. El almacenamiento requiere una migración independiente a hashes adaptativos con sal antes de usar el sistema fuera de una demostración local. [Revisión SQL](evidencias/pruebas/REVISION-SQL.md)
