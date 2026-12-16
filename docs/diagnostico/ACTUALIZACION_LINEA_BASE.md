# Actualización del diagnóstico: línea base ejecutada

**Fecha:** 14 de diciembre de 2026. **Referencia:** commit `97f3fb0`, rama `001-diagnostico`; registro de ejecución y capturas proporcionados por el estudiante.

## Entorno y resultados

El WAR original se desplegó en Apache Tomcat 9.0.125 con Java Temurin 8 (1.8.0_514-b01) y PostgreSQL 16 en Docker. La página de inicio devolvió HTTP 200. El log de arranque confirma Mojarra 2.1.1 FCS (20110408); esta versión precisa sustituye la identificación preliminar JSF 2.0 inferida de NetBeans. La cabecera X-Powered-By: JSF/2.0 no identifica la versión exacta de la implementación.

Las capturas muestran el inicio, catálogo público con productos, formulario de login, sesión de administrador y formularios administrativos vacíos. La carga de datos registró cuatro artículos y dos usuarios antes del fallo de integridad. No se ha ejecutado la versión migrada.

## Hallazgos de ejecución

| ID | Evidencia observada | Acción prevista | Prioridad |
|---|---|---|---|
| D13 | `llenado.sql`: el cliente `opp` no tiene usuario asociado; restricción `fkcliente229643`. | Revisar correspondencia de claves y ejecutar el script en una BD de prueba limpia. | Alta |
| D14 | `Articulo.modificar()` (línea 223 del WAR) y `Articulo.eliminar()` (261) rechazan datos faltantes; `EdicionArticulo.almacena()` es el llamador. | Revisar selección del artículo, estado del bean, postback y campos obligatorios; verificar cambios en BD. | Alta |
| D15 | Navegación a `/../error` rechazada por Tomcat después de las excepciones. | Mantener vista con mensaje Faces o usar un destino válido y probar la ruta de error. | Alta |
| D16 | `login.xhtml` líneas 23 y 27: atributo `rendered` no reconocido por `LengthValidator`. | Aplicar condición al componente adecuado o revisar la lógica del validador; probar límites y sesión. | Media |

Las líneas de la traza corresponden al WAR, no necesariamente a las fuentes. La causa exacta de los datos faltantes requiere revisar el flujo y la selección; no se atribuye a PostgreSQL sin evidencia. El mensaje `Articulo.insertar` aparece dentro de `modificar`, y no demuestra un intento de alta.

## Estado de la regresión heredada

| Caso | Observación |
|---|---|
| R01 | Catálogo público observado; no se verificó exhaustivamente el conjunto de artículos activos. |
| R02 | Login de administrador observado; no se verificaron todas las operaciones. |
| R08 y R09 | Intentos fallidos por datos faltantes. No se verificó persistencia ni baja lógica exitosa. |
| R14 | Inicio y catálogo renderizados; edición presenta fallos. |
| Otros R y todos E | Pendientes de ejecución o no acreditados por la evidencia recibida. |

Mantener el WAR original y la rama `legacy/2012` sin cambios. La reconstrucción con Tomcat 9 y Java 8 no reproduce exactamente el servidor de 2012. La migración conservará las reglas originales y documentará las correcciones necesarias. Las pruebas de Java 17/GlassFish y la extensión permanecen pendientes.

**Fuentes:** salida de terminal y capturas del 14/12/2026; `docs/evidencias/legacy/RESULTADOS.md`, commit `97f3fb0`; salida anterior de carga SQL. No se reproducen cookies ni credenciales.
