# Resultados de pruebas funcionales en GlassFish

## Información general

| Dato | Valor |
|---|---|
| Proyecto | SOFT W-LEARN · ProyectoFinal |
| Ejecución | 14 de diciembre de 2026, hora de Ciudad de México |
| Rama y commit evaluados | `004-glassfish` · `80d52c322eac1f7d08256bfaaed5df1817caf902` |
| Sistema operativo | Ubuntu 24.04.4 LTS |
| Java | Amazon Corretto 17.0.16.8.1 |
| Maven | Apache Maven 3.8.7 |
| Servidor | Eclipse GlassFish 7.1.1, dominio `proyectofinal` |
| Base de datos | PostgreSQL 16.16, contenedor `proyectofinal-db`, puerto publicado 5433 |
| Automatización | Playwright 1.65.1 con Chrome 146.0.7680.153 en modo headless |
| Aplicación | `http://localhost:8082/ProyectoFinal/` |
| Consola | `http://localhost:4848/` |

El objetivo fue comprobar la navegación, la autenticación, el catálogo y la administración de artículos en la aplicación migrada. Se usaron contextos independientes para los distintos roles y capturas PNG de página completa con un viewport de 1920 × 1080. El árbol de trabajo estaba limpio al comenzar. La aplicación respondió HTTP 200 y la consola quedó accesible después de su inicialización. `asadmin` confirmó el despliegue y PostgreSQL aceptó conexiones. [Entorno](entorno.txt) · [Despliegue](despliegue.txt)

Se ejecutó CP-07 antes de CP-06 para usar un artículo temporal. PostgreSQL confirmó que `SW00005` estaba disponible. El alta creó la fila, pero guardó una fecha distinta a la ingresada. Esa misma fila se usó para comprobar la edición y la baja lógica. Todas las escrituras se realizaron desde la interfaz. Las consultas de comprobación se ejecutaron en transacciones de solo lectura. [Verificación en PostgreSQL](verificacion-postgresql.txt)

## Matriz de resultados

CP-10 se desglosa en ocho comprobaciones. Cada fila cuenta como una prueba en el resumen.

| ID | Caso de prueba | Resultado esperado | Resultado obtenido | Estado | Evidencia |
|---|---|---|---|---|---|
| CP-01 | Página principal | Portada con identidad, menú, fondo, imagen principal, CSS e iconos, con sus recursos disponibles | HTTP 200. Cargaron la portada, el menú, el fondo principal, la imagen central y los iconos. El fondo secundario definido por CSS, `main.jpg`, devolvió HTTP 404. | FALLIDA | [Portada](errores/01-inicio-fondo-secundario-404.png) · [HTTP](resultados-http.txt) |
| CP-02 | Catálogo público | Mostrar los cuatro artículos originales con sus datos e imágenes. Ocultar acciones administrativas. | Se mostraron Office 2010 (`SW00001`), Windows 7 Ultimate 32 & 64 bits (`SW00002`), AutoCAD (`SW00003`) y Rosetta Stone (`SW00004`). Nombres, marcas, precios y descripciones coincidieron con PostgreSQL. Las cuatro imágenes cargaron y los controles administrativos estuvieron ausentes. | APROBADA | [Catálogo público](02-catalogo-publico.png) |
| CP-03 | Formulario de autenticación | Habilitar los campos Usuario y Contraseña y el botón Login. | Los dos campos y el botón estuvieron visibles. Se capturó el formulario vacío. | APROBADA | [Formulario](03-login.png) |
| CP-04 | Autenticación del administrador | Iniciar sesión y mostrar el saludo, Logout y las acciones administrativas. | La sesión se inició. El catálogo mostró `Bienvenido admin`, Logout, Agregar, Modificar y Eliminar. | APROBADA | [Sesión del administrador](04-sesion-administrador.png) |
| CP-05 | Autenticación del cliente | Iniciar sesión y consultar el catálogo, con las acciones administrativas restringidas. | Se mostró el saludo del cliente y el catálogo con los cuatro originales. Los controles administrativos estuvieron ausentes. La solicitud directa a edición devolvió HTTP 403 en CP-10B. | APROBADA | [Sesión del cliente](05-sesion-cliente.png) · [Acceso restringido](10b-acceso-cliente.png) |
| CP-06 | Modificación de artículo | Precargar los datos del artículo temporal y persistir el cambio en la interfaz y en PostgreSQL. | El formulario precargó todos los campos de `SW00005`. Al guardar, el catálogo y PostgreSQL mostraron `Software de prueba QA editado`. Los demás valores coincidieron con los de la fila previa a la edición. La imagen del artículo falló en CP-10G. | APROBADA | [Artículo modificado](06-modificacion-articulo.png) · [PostgreSQL](verificacion-postgresql.txt) |
| CP-07 | Alta de artículo | Crear un artículo activo con los datos enviados en la interfaz. | `SW00005` apareció en el catálogo y PostgreSQL confirmó `bajalogica = 0`. El formulario recibió `2026-12-01` y la fila quedó con `2026-11-30`. | FALLIDA | [Resultado del alta](errores/07-alta-articulo.png) · [PostgreSQL](verificacion-postgresql.txt) |
| CP-08 | Baja lógica | Mantener la fila con `bajalogica = 1` y retirar el artículo del catálogo público. | Se confirmó Eliminar para `SW00005`. PostgreSQL conservó la fila con `bajalogica = 1` y el catálogo público mostró los cuatro originales sin la clave temporal. | APROBADA | [Catálogo después de la baja](08-baja-logica.png) · [PostgreSQL](verificacion-postgresql.txt) |
| CP-09 | Consola administrativa | Encontrar `proyectofinal` en Applications y verificar la versión con `asadmin version`. | La tabla Applications mostró `proyectofinal` habilitada con motor `web`. `asadmin version` devolvió Eclipse GlassFish 7.1.1. | APROBADA | [Applications](09-consola-glassfish.png) · [Despliegue](despliegue.txt) |
| CP-10A | Contraseña incorrecta | Rechazar una contraseña de formato válido que no corresponda al usuario. | Apareció el mensaje «Usuario o contraseña incorrectos» y la sesión siguió anónima. | APROBADA | [Rechazo](10a-credenciales-invalidas.png) |
| CP-10B | Acceso de cliente a edición | Restringir al cliente el acceso directo a la vista administrativa. | La página de edición respondió HTTP 403 y no expuso el formulario. | APROBADA | [HTTP 403](10b-acceso-cliente.png) · [HTTP](resultados-http.txt) |
| CP-10C | Acceso anónimo a edición | Redirigir al visitante a Login. | La vista devolvió HTTP 302 y el formulario de autenticación respondió HTTP 200. | APROBADA | [Redirección a Login](10c-acceso-anonimo.png) · [HTTP](resultados-http.txt) |
| CP-10D | Campos obligatorios | Rechazar el envío del login vacío e indicar los dos campos requeridos. | Se mostraron dos mensajes «se necesita un valor» y la sesión siguió anónima. | APROBADA | [Validación](10d-campos-obligatorios.png) |
| CP-10E | Navegación principal | Abrir Inicio, Catálogo y Login por el menú. | Se completó Inicio → Catálogo → Login → Inicio. | APROBADA | [Portada](errores/01-inicio-fondo-secundario-404.png) · [Catálogo](02-catalogo-publico.png) · [Login](03-login.png) |
| CP-10F | Cierre de sesión | Recuperar el menú anónimo y la protección de la página administrativa. | Logout eliminó las opciones administrativas del catálogo. Solicitar edición desde el mismo contexto volvió a redirigir a Login. | APROBADA | [Vista tras Logout](10f-cierre-sesion.png) · [HTTP](resultados-http.txt) |
| CP-10G | Recursos gráficos | Recuperar los recursos gráficos solicitados durante los flujos. | El fondo principal, la imagen central, los iconos y las cuatro imágenes originales respondieron HTTP 200. Se registraron HTTP 404 para `main.jpg`, `imagenes/.jpg` e `imagenes/SW00005.jpg`. | FALLIDA | [Portada](errores/01-inicio-fondo-secundario-404.png) · [Imagen durante el alta](errores/10g-imagen-formulario-alta.png) · [HTTP](resultados-http.txt) |
| CP-10H | Ausencia de HTTP 500 | Completar los flujos normales sin respuestas HTTP 500. | Se siguieron las respuestas de navegación y de recursos. La aplicación no devolvió HTTP 500 ni otros 5xx durante las pruebas. | APROBADA | [Registro HTTP](resultados-http.txt) |

## Evidencias visuales

### Navegación pública y autenticación

La portada muestra la identidad de SOFT W-LEARN, el menú, el fondo principal y la imagen central. El HTTP 404 del fondo secundario se comprueba en el registro de red.

![Portada migrada con el fondo principal y la imagen central](errores/01-inicio-fondo-secundario-404.png)

El catálogo público muestra las fichas de los cuatro productos originales, con sus imágenes y sin controles de administración.

![Catálogo público](02-catalogo-publico.png)

El formulario de login se capturó antes de introducir las credenciales.

![Formulario de autenticación vacío](03-login.png)

El administrador tiene saludo, Logout y los botones Agregar, Modificar y Eliminar en el catálogo.

![Catálogo en sesión de administrador](04-sesion-administrador.png)

El cliente tiene saludo y controles de cantidad. Las acciones administrativas están ausentes.

![Catálogo en sesión de cliente](05-sesion-cliente.png)

### Administración de artículos

La ficha de `SW00005` muestra el nombre actualizado tras el envío de Modificar. La comparación de las filas anterior y posterior confirma que solo cambió el nombre. [PostgreSQL](verificacion-postgresql.txt)

![Resultado de la modificación del artículo temporal](06-modificacion-articulo.png)

El catálogo muestra `SW00005` tras el alta. El valor de fecha en PostgreSQL difiere del ingresado y la imagen asociada a la clave aparece rota. [PostgreSQL](verificacion-postgresql.txt)

![Artículo creado con fecha distinta y una imagen sin cargar](errores/07-alta-articulo.png)

Antes de asignar una clave, el formulario de alta ya muestra un marcador de imagen rota. La solicitud a `imagenes/.jpg` devolvió HTTP 404. [HTTP](resultados-http.txt)

![Imagen rota en el formulario de alta](errores/10g-imagen-formulario-alta.png)

Después de confirmar la baja, el catálogo público muestra los originales y omite el artículo temporal. PostgreSQL conserva `SW00005` con `bajalogica = 1`. [PostgreSQL](verificacion-postgresql.txt)

![Catálogo público después de la baja lógica](08-baja-logica.png)

### Acceso y validaciones

El login rechaza una contraseña incorrecta y muestra el campo de contraseña vacío.

![Mensaje de rechazo de la autenticación](10a-credenciales-invalidas.png)

GlassFish devuelve HTTP 403 al cliente que abre la vista administrativa.

![Acceso prohibido para el cliente](10b-acceso-cliente.png)

La solicitud anónima a la vista administrativa termina en el formulario Login. El cambio de ruta queda registrado en las respuestas HTTP. [HTTP](resultados-http.txt)

![Redirección anónima a Login](10c-acceso-anonimo.png)

El envío de los campos de login vacíos muestra un mensaje de validación por campo.

![Mensajes de campos requeridos](10d-campos-obligatorios.png)

Después de Logout, solicitar edición en el mismo contexto vuelve a mostrar Login. [HTTP](resultados-http.txt)

![Login después del cierre de sesión](10f-cierre-sesion.png)

### Consola de GlassFish

La tabla Applications muestra la fila `proyectofinal`, la marca en Enabled y el motor `web`.

![Aplicación proyectofinal habilitada en GlassFish](09-consola-glassfish.png)

## Defectos encontrados

### DEF-GF-01. Fecha de salida guardada un día antes

- **Severidad** alta. El alta confirma un registro con una fecha distinta a la ingresada.
- **Reproducción.** Iniciar sesión como administrador, abrir el catálogo y elegir Agregar. Completar los campos con una clave disponible y una fecha válida en formato `yyyy-MM-dd`, guardar y consultar `fechasalida` en PostgreSQL. Se probó con `SW00005` y `2026-12-01`.
- **Resultado esperado.** La fila activa conserva la fecha `2026-12-01`.
- **Resultado obtenido.** PostgreSQL guardó `2026-11-30` y `bajalogica = 0`. La edición posterior mantuvo esa fecha ya persistida.
- **Excepción y causa técnica.** El desplazamiento de fecha se confirmó mediante la consulta. No se identificó una excepción asociada al cambio de fecha. El conversor Faces y el formateador Java de `Articulo.insertar` podrían estar usando zonas horarias distintas. Las trazas de edición muestran una hora de las 18:00 CST para una fecha ingresada sin hora, dato compatible con esa hipótesis. [Alta observada](errores/07-alta-articulo.png) · [PostgreSQL](verificacion-postgresql.txt) · [Extracto de GlassFish](errores/glassfish-extracto.txt)

### DEF-GF-02. Fondo secundario solicitado desde CSS devuelve HTTP 404

- **Severidad** baja. El fondo principal, la imagen central y la navegación siguen disponibles.
- **Reproducción.** Abrir Inicio y comprobar la petición de `/ProyectoFinal/images/main.jpg` iniciada por la hoja de estilos.
- **Resultado esperado.** GlassFish entrega el fondo secundario que solicita el estilo de `#main`.
- **Resultado obtenido.** El navegador recibió HTTP 404. Una solicitud independiente a la misma URL confirmó el estado.
- **Excepción y causa técnica.** El CSS referencia `../images/main.jpg` y el archivo está ausente del WAR y del despliegue inspeccionado. No se identificó una excepción Java asociada. [Portada](errores/01-inicio-fondo-secundario-404.png) · [HTTP](resultados-http.txt)

### DEF-GF-03. Imagen rota en la administración de un artículo nuevo

- **Severidad** media. La imagen se pierde en la ficha temporal y las vistas de administración, aunque los datos se pueden guardar y editar.
- **Reproducción.** Como administrador, abrir Agregar y observar la imagen del formulario vacío. Completar el alta con una clave disponible sin imagen empacada, consultar la ficha y abrir Modificar. Se probó con `SW00005`.
- **Resultado esperado.** La vista presenta una imagen disponible o un marcador válido mientras el artículo carece de imagen.
- **Resultado obtenido.** El formulario pidió `imagenes/.jpg` y, tras el alta, la ficha y la edición pidieron `imagenes/SW00005.jpg`. Ambas URL devolvieron HTTP 404.
- **Excepción y causa técnica.** GlassFish registró `java.lang.Exception: Articulo.buscar: error de programación, falta indicar clave`, desde `EdicionArticulo.getArticulo`. La vista compone la URL aunque el valor de imagen esté vacío. En el alta, el modelo asigna la clave como identificador de imagen y el WAR carece del JPG correspondiente para la clave temporal. [Formulario](errores/10g-imagen-formulario-alta.png) · [Ficha temporal](errores/07-alta-articulo.png) · [Extracto de GlassFish](errores/glassfish-extracto.txt)

En la consola administrativa, el script `com_sun_faces_ajax.js` del tema devolvió HTTP 404. El listado Applications respondió HTTP 200 y mostró el despliegue habilitado. [HTTP](resultados-http.txt) · [Applications](09-consola-glassfish.png)

## Comparación con el sistema original

| Comportamiento | Evidencia heredada | Resultado en GlassFish |
|---|---|---|
| Inicio, catálogo y autenticación de administrador | El informe y las capturas documentan la portada y su imagen principal, la ficha de Office 2010, el formulario de login y el saludo del administrador. | Se reprodujeron esos comportamientos. El catálogo se contrastó además con los cuatro artículos originales en PostgreSQL. |
| Edición y eliminación | DEF-02 documentó formularios vacíos e imagen rota. El informe no verificó la modificación ni la baja lógica. | Los campos se precargaron. La modificación y la baja se confirmaron sobre el artículo temporal. Se observó una imagen rota cuando ese artículo carecía de un recurso correspondiente. |
| Alta y fecha de salida | El alta quedó pendiente de verificación en el informe original. | El alta creó la fila activa, con un día de diferencia en la fecha. El origen temporal del defecto no puede establecerse con las evidencias heredadas. |
| Fondo secundario | La portada histórica muestra el fondo principal. El código fuente original ya refería `main.jpg` y el archivo no figura en el árbol de ese commit. | El HTTP 404 del fondo secundario se confirmó en GlassFish. La referencia que lo solicita es preexistente en el código. El informe heredado carece de un registro de esa petición. |
| Navegación administrativa | DEF-03 documentó un error al resolver `/../error`. | El error de navegación no se observó en las operaciones realizadas con el temporal. La evidencia heredada y el flujo actual no demuestran el comportamiento de todas las rutas de error. |

La comparación se basó en capturas existentes y en el informe heredado. La coincidencia visual de una imagen rota no permite atribuir ambos casos a la misma causa. Tampoco se atribuyó a la migración el desfase de fecha por falta de una prueba heredada de alta. [Informe heredado](../legacy/RESULTADOS.md) · [Portada heredada](<../legacy/Captura desde 2026-12-14 01-28-24.png>) · [Catálogo heredado](<../legacy/Captura desde 2026-12-14 01-28-39.png>) · [Edición heredada](<../legacy/Captura desde 2026-12-14 01-31-06.png>)

## Resumen cuantitativo

| Indicador | Total |
|---|---:|
| Pruebas totales | 17 |
| Pruebas ejecutadas | 17 |
| Aprobadas | 14 |
| Fallidas | 3 |
| Bloqueadas | 0 |
| No ejecutadas | 0 |
| Aprobación sobre ejecutadas | 82,35 % |
| Capturas PNG entregadas | 15 |
| Defectos de la aplicación | 3 |

## Conclusiones

GlassFish ejecutó correctamente la consulta pública del catálogo, las sesiones de administrador y cliente, el control de acceso, la validación del login, la modificación y la baja lógica. Los flujos evaluados no devolvieron HTTP 500.

Antes de cerrar la fase de migración, queda pendiente corregir la fecha que se persiste en el alta y resolver los recursos gráficos faltantes. El artículo temporal `SW00005` quedó dado de baja lógica y los cuatro productos originales coincidieron en todas sus columnas antes y después. [PostgreSQL](verificacion-postgresql.txt) · [HTTP](resultados-http.txt)
