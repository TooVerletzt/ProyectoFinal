# Correcciones de la migración a GlassFish

## DEF-01. Fecha de salida guardada un día antes

**Reproducción y resultado anterior.** En el formulario de alta de la versión anterior se ingresó `2026-12-01` para la clave temporal `QAB2601`. La fila activa quedó con `2026-11-30` en PostgreSQL. Se dio de baja esa clave desde la interfaz. [Captura de la reproducción](errores/00-desfase-reproducido.png) · [Consulta de PostgreSQL](verificacion-postgresql.txt)

**Causa confirmada.** El conversor Faces de tipo `date` interpretaba la entrada como medianoche GMT. El bytecode del conversor instalado confirma ese valor predeterminado y el descriptor de la aplicación carecía de una configuración que lo cambiara. `SimpleDateFormat` usaba la zona de la JVM, `America/Mexico_City`. Las 00:00 GMT del 1 de diciembre correspondían a las 18:00 CST del 30 de noviembre. El modelo enviaba a PostgreSQL una cadena que ya contenía el día anterior. La lectura JDBC usaba `getTimestamp` para un campo `DATE` y la edición tenía una compensación manual de un día. PostgreSQL conservó su columna `DATE` y la sesión de verificación operó en `Etc/UTC`. [Entorno](entorno.txt) · [Verificación de PostgreSQL](verificacion-postgresql.txt)

**Solución y justificación.** La fecha de salida se representa como `LocalDate` desde la conversión estricta de Faces hasta la lectura JDBC mediante `getObject(..., LocalDate.class)`. Las escrituras usan un literal PostgreSQL `DATE` con el valor ISO de `LocalDate`. Se retiró el ajuste manual. En alta y edición se valida un año de 0001 a 9999 y se muestra el mensaje junto al campo si el día o el formato son inválidos. La publicación sigue comenzando el día de salida y la disponibilidad sigue exigiendo existencia positiva. La fecha actual se obtiene según la zona de la JVM, como en la regla anterior.

**Archivos modificados.** `Articulo.java`, `AccesoDatos.java`, `ValidarFechaSalida.java`, `articuloEdicion.xhtml`, `consultarCatalogo.xhtml` y `consultarCatalogo_2.xhtml`.

**Resultado posterior.** El alta de `SW00006` guardó `2026-12-01` exactamente. Una edición de nombre conservó esa fecha. Los cambios de fecha se reflejaron en el catálogo y PostgreSQL al pasar de fin a inicio de mes y de año, incluido el 29 de febrero de 2024. La fecha imposible se rechazó en alta y edición. Los cuatro artículos originales conservaron todas sus columnas. [Alta](07-alta-articulo.png) · [Fecha bisiesta](10-fecha-correcta.png) · [Rechazo en alta](13-fecha-invalida-alta.png) · [PostgreSQL](verificacion-postgresql.txt)

**Limitación.** Los registros anteriores no se recalcularon. La fecha histórica de `SW00005` y la de la reproducción quedaron documentadas y ambas claves siguen dadas de baja.

## DEF-02. Referencia obsoleta a `main.jpg`

**Reproducción y resultado anterior.** Abrir Inicio producía un HTTP 404 para `/ProyectoFinal/images/main.jpg`. La imagen central y el fondo principal sí se cargaban. [Registro HTTP anterior](../resultados-http.txt)

**Causa confirmada.** La regla `#main` de `estilos.css` referenciaba `../images/main.jpg`. Se encontró la misma declaración en `legacy/2012` y en el WAR original `proyectoUII.war`. El archivo está ausente de ese WAR, del árbol de la rama heredada, del directorio del proyecto original y de los recursos actuales. El fondo principal `images/bg.jpg` sí existe.

**Solución y archivo modificado.** Se retiró exclusivamente la declaración de fondo que solicitaba el recurso inexistente en `src/main/webapp/estilos/estilos.css`. El fondo, los colores y el resto de las reglas conservan sus valores.

**Resultado posterior.** El navegador no hizo solicitudes a `main.jpg`. La comparación RGB de las capturas de portada anterior y posterior, ambas de 1920 × 1270, encontró cero píxeles diferentes. [Portada anterior](../errores/01-inicio-fondo-secundario-404.png) · [Portada posterior](01-inicio-migrado.png) · [Registro HTTP](resultados-http.txt)

**Limitación.** La comprobación visual compara la portada que realmente se obtenía con el recurso ausente en la primera ejecución. La validación de recursos también abarcó las pantallas recorridas.

## DEF-03. Imágenes inexistentes en artículos nuevos

**Reproducción y resultado anterior.** Abrir Agregar solicitaba `imagenes/.jpg`. La ficha creada sin un JPG empacado solicitaba el nombre de su clave y también devolvía HTTP 404. Durante el alta, GlassFish registraba la excepción de búsqueda sin clave. [Formulario anterior](../errores/10g-imagen-formulario-alta.png) · [Extracto anterior de GlassFish](../errores/glassfish-extracto.txt)

**Causa confirmada.** Las vistas formaban la URL mediante concatenación sin comprobar que el nombre estuviera definido o que existiera el archivo. En alta, el getter del editor intentaba recuperar un artículo aun cuando la clave estuviera vacía.

**Solución y justificación.** El bean CDI `ImagenArticulo` acepta identificadores de hasta 20 caracteres alfanuméricos, guion o guion bajo. Solo consulta JPG dentro de `/imagenes/` y devuelve `sin-imagen.svg` cuando el nombre está ausente, es inválido o no hay un archivo empaquetado. Así se genera una URL válida antes de cargar la página. El alta usa directamente la resolución de imagen sin clave. El editor reinicia el artículo al seleccionar una operación y solo intenta precargarlo cuando hay una clave seleccionada. La vista alternativa de ficha fija usa el JPG auténtico de Office 2010.

**Archivos modificados.** `ImagenArticulo.java`, `EdicionArticulo.java`, `articuloEdicion.xhtml`, `consultarCatalogo.xhtml`, `consultarCatalogo_1.xhtml`, `consultarCatalogo_2.xhtml` y `imagenes/sin-imagen.svg`.

**Resultado posterior.** El recurso alternativo cargó en el formulario de alta, la ficha, la edición y la confirmación de baja. Los cuatro JPG originales conservaron su SHA-256 y cargaron por HTTP. La aplicación no solicitó el JPG ausente de las claves nuevas. El intervalo inspeccionado de GlassFish no mostró búsquedas sin clave. [Formulario nuevo](11-imagen-predeterminada.png) · [Ficha temporal](14-imagen-predeterminada-catalogo.png) · [HTTP](resultados-http.txt) · [Entorno](entorno.txt)

**Limitación.** La resolución solo usa JPG empacados con identificadores compatibles y una alternativa SVG local. La carga de archivos queda fuera de esta fase.

## Comparación de las 17 pruebas originales

| Indicador | Primera ejecución | Regresión |
|---|---:|---:|
| Ejecutadas | 17 | 17 |
| Aprobadas | 14 | 17 |
| Fallidas | 3 | 0 |
| Bloqueadas | 0 | 0 |
| No ejecutadas | 0 | 0 |
| Aprobación | 82,35 % | 100 % |

CP-01 (Inicio), CP-07 (alta) y CP-10G (recursos gráficos) pasaron de FALLIDA a APROBADA. Los otros 14 casos conservaron su resultado aprobado. [Primera ejecución](../RESULTADOS.md) · [Matriz de regresión](RESULTADOS.md#repetición-de-las-17-pruebas-originales)

## Pruebas adicionales

Se aprobaron 11 comprobaciones adicionales. Nueve se ejecutaron con Playwright y dos sobre las clases compiladas con Java 17 en `America/Mexico_City` y `Etc/UTC`. Cubren los límites de calendario, el rechazo de fechas, la publicación, la resolución de imágenes, las vistas alternativas y el fondo de la portada. [Matriz adicional](RESULTADOS.md#pruebas-adicionales) · [Entorno](entorno.txt)
