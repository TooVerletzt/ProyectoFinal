# Resultados de regresión funcional en GlassFish

## Entorno y datos

| Dato | Valor |
|---|---|
| Proyecto | SOFT W-LEARN · ProyectoFinal |
| Fecha | 14 de diciembre de 2026, hora de Ciudad de México |
| Rama y commit base | `004-glassfish` · `2861e8e6f6b9f02bf96be6a51b157c30ac315f23` |
| Java y Maven | Amazon Corretto 17.0.16.8.1 · Apache Maven 3.8.7 |
| Servidor | Eclipse GlassFish 7.1.1, dominio `proyectofinal` |
| PostgreSQL | 16.16, contenedor `proyectofinal-db`, puerto publicado 5433 |
| Automatización | Playwright 1.65.1 y Chrome 146.0.7680.153 headless, viewport de 1920 × 1080 |
| Aplicación | `http://localhost:8082/ProyectoFinal/` |
| Consola | `http://localhost:4848/` |

Se reprodujo el desfase en el despliegue previo y se volvieron a ejecutar los 17 casos con las correcciones desplegadas. Se usaron contextos distintos para el administrador, el cliente y la navegación anónima. El WAR compiló con Java 17 y `asadmin` confirmó la aplicación habilitada. [Entorno y compilaciones](entorno.txt) · [Correcciones](CORRECCIONES.md)

Las escrituras se realizaron con la interfaz. PostgreSQL se usó en modo de solo lectura. `QAB2601` reprodujo el defecto previo, `SW00006` se usó en la regresión y `QAP2601` en la repetición de publicación. Las tres quedaron con `bajalogica = 1`. El intento con `QAINV01` se rechazó y la fila no existe. `SW00005` conservó su estado y los cuatro productos originales conservaron todas sus columnas. [Consultas y filas temporales](verificacion-postgresql.txt)

## Repetición de las 17 pruebas originales

| ID | Caso | Resultado esperado | Primera ejecución | Regresión | Resultado obtenido | Evidencia |
|---|---|---|---|---|---|---|
| CP-01 | Página principal | Portada con identidad, menú, fondo, imagen principal, CSS e iconos, con sus recursos disponibles | FALLIDA | APROBADA | Portada HTTP 200 con menú, fondo, CSS, imagen principal e iconos. No se solicitó main.jpg y la comparación RGB con la primera ejecución no encontró diferencias. | [01 inicio migrado](01-inicio-migrado.png) |
| CP-02 | Catálogo público | Mostrar los cuatro artículos originales con sus datos e imágenes. Ocultar acciones administrativas. | APROBADA | APROBADA | Los cuatro originales coinciden con PostgreSQL en nombre, marca, descripción, precio y fecha. Sus imágenes cargaron y no se mostraron controles de administración. | [02 catalogo publico](02-catalogo-publico.png) |
| CP-03 | Formulario de autenticación | Habilitar los campos Usuario y Contraseña y el botón Login. | APROBADA | APROBADA | Campos Usuario y Contraseña y botón Login visibles. | [03 login](03-login.png) |
| CP-04 | Autenticación del administrador | Iniciar sesión y mostrar el saludo, Logout y las acciones administrativas. | APROBADA | APROBADA | Credencial local aceptada. Se verificaron el saludo, Logout y los tres controles de administración. | [04 sesion administrador](04-sesion-administrador.png) |
| CP-05 | Autenticación del cliente | Iniciar sesión y consultar el catálogo, con las acciones administrativas restringidas. | APROBADA | APROBADA | Saludo del cliente y catálogo visibles. No se ofrecieron controles para modificar, eliminar o agregar. | [05 sesion cliente](05-sesion-cliente.png) |
| CP-06 | Modificación de artículo | Precargar los datos del artículo temporal y persistir el cambio en la interfaz y en PostgreSQL. | APROBADA | APROBADA | El formulario precargó SW00006. El nombre cambió en el catálogo y en PostgreSQL y las otras columnas, incluida la fecha 2026-12-01, conservaron sus valores. | [06 modificacion articulo](06-modificacion-articulo.png) · [verificacion postgresql](verificacion-postgresql.txt) |
| CP-07 | Alta de artículo | Crear un artículo activo con los datos enviados en la interfaz. | FALLIDA | APROBADA | El alta de SW00006 guardó todos los datos, incluida la fecha 2026-12-01. PostgreSQL confirmó bajalogica = 0. | [07 alta articulo](07-alta-articulo.png) · [verificacion postgresql](verificacion-postgresql.txt) |
| CP-08 | Baja lógica | Mantener la fila con `bajalogica = 1` y retirar el artículo del catálogo público. | APROBADA | APROBADA | SW00006 se conservó en PostgreSQL con bajalogica = 1 y desapareció del catálogo público. | [08 baja logica](08-baja-logica.png) · [verificacion postgresql](verificacion-postgresql.txt) |
| CP-09 | Consola administrativa | Encontrar `proyectofinal` en Applications y verificar la versión con `asadmin version`. | APROBADA | APROBADA | Applications mostró proyectofinal. asadmin list-applications confirmó que está habilitada y asadmin version identificó GlassFish 7.1.1. | [09 consola glassfish](09-consola-glassfish.png) · [entorno](entorno.txt) |
| CP-10A | Contraseña incorrecta | Rechazar una contraseña de formato válido que no corresponda al usuario. | APROBADA | APROBADA | Se rechazó la contraseña incorrecta y la sesión permaneció anónima. | [10a credenciales invalidas](10a-credenciales-invalidas.png) |
| CP-10B | Acceso de cliente a edición | Restringir al cliente el acceso directo a la vista administrativa. | APROBADA | APROBADA | GET directo HTTP 403 y formulario de edición ausente. | [10b acceso cliente](10b-acceso-cliente.png) · [resultados http](resultados-http.txt) |
| CP-10C | Acceso anónimo a edición | Redirigir al visitante a Login. | APROBADA | APROBADA | GET directo HTTP 302 hacia login, que respondió HTTP 200. | [10c acceso anonimo](10c-acceso-anonimo.png) · [resultados http](resultados-http.txt) |
| CP-10D | Campos obligatorios | Rechazar el envío del login vacío e indicar los dos campos requeridos. | APROBADA | APROBADA | Login vacío rechazado. Se mostraron dos mensajes de validación y no se abrió una sesión. | [10d campos obligatorios](10d-campos-obligatorios.png) |
| CP-10E | Navegación principal | Abrir Inicio, Catálogo y Login por el menú. | APROBADA | APROBADA | Navegación real Inicio → Catálogo → Login → Inicio mediante el menú. | [01 inicio migrado](01-inicio-migrado.png) · [02 catalogo publico](02-catalogo-publico.png) · [03 login](03-login.png) |
| CP-10F | Cierre de sesión | Recuperar el menú anónimo y la protección de la página administrativa. | APROBADA | APROBADA | Logout recuperó el menú anónimo, quitó los controles administrativos y restableció la redirección desde edición hacia Login. | [10f cierre sesion](10f-cierre-sesion.png) · [resultados http](resultados-http.txt) |
| CP-10G | Recursos gráficos | Recuperar los recursos gráficos solicitados durante los flujos. | FALLIDA | APROBADA | Las imágenes originales, la alternativa local y los gráficos de las vistas evaluadas cargaron. Sin HTTP 404 de imágenes de la aplicación. | [11 imagen predeterminada](11-imagen-predeterminada.png) · [resultados http](resultados-http.txt) |
| CP-10H | Ausencia de HTTP 500 | Completar los flujos normales sin respuestas HTTP 500. | APROBADA | APROBADA | Se registraron 110 respuestas de documento de la aplicación durante la regresión y la repetición de publicación. No se observó ningún HTTP 5xx. |  |

## Pruebas adicionales

| ID | Caso | Resultado | Estado | Evidencia |
|---|---|---|---|---|
| RG-01 | Límites de mes | Cambio de fin a inicio de mes. PostgreSQL y el catálogo conservaron 2026-11-30 y 2026-12-01. | APROBADA | [verificacion postgresql](verificacion-postgresql.txt) |
| RG-02 | Límites de año | Cambio de fin a inicio de año. PostgreSQL y el catálogo conservaron 2026-12-31 y 2027-01-01. | APROBADA | [verificacion postgresql](verificacion-postgresql.txt) |
| RG-03 | Fecha bisiesta | La edición aceptó 2024-02-29 y lo conservó exactamente en PostgreSQL y el catálogo. | APROBADA | [10 fecha correcta](10-fecha-correcta.png) · [verificacion postgresql](verificacion-postgresql.txt) |
| RG-04 | Fechas inválidas en modificación | La edición rechazó 29/02/2026, 31/04/2026, formato con barras y año 0000. La fila quedó intacta en los cuatro intentos. | APROBADA | [12 fecha invalida edicion](12-fecha-invalida-edicion.png) · [verificacion postgresql](verificacion-postgresql.txt) |
| RG-05 | Fecha inválida en alta | El alta rechazó 2026-02-29. PostgreSQL confirmó que QAINV01 no existe. | APROBADA | [13 fecha invalida alta](13-fecha-invalida-alta.png) · [verificacion postgresql](verificacion-postgresql.txt) |
| RG-06 | Publicación y disponibilidad en la fecha de salida | El catálogo del cliente mostró Apartar para la fecha futura y Agregar al carrito en la fecha de salida, con sus avisos correspondientes. | APROBADA | [15 publicacion futura](15-publicacion-futura.png) · [16 publicacion en fecha](16-publicacion-en-fecha.png) · [verificacion postgresql](verificacion-postgresql.txt) |
| RG-07 | Imagen predeterminada en vistas de artículo | La alternativa cargó en alta, ficha pública, edición y confirmación de baja. El navegador no solicitó los JPG inexistentes. | APROBADA | [11 imagen predeterminada](11-imagen-predeterminada.png) · [14 imagen predeterminada catalogo](14-imagen-predeterminada-catalogo.png) · [resultados http](resultados-http.txt) |
| RG-08 | Recursos de los catálogos alternativos | Las dos vistas alternativas cargaron sus imágenes y la variante dinámica conservó el formato ISO. | APROBADA | [resultados http](resultados-http.txt) |
| RG-09 | Fondo y apariencia de Inicio | Durante la navegación no hubo peticiones a main.jpg. El fondo principal bg.jpg y la imagen central siguieron cargando. | APROBADA | [01 inicio migrado](01-inicio-migrado.png) · [resultados http](resultados-http.txt) · [entorno](entorno.txt) |
| RG-10 | Resolución segura de imágenes | Nombres vacíos, nulos o con caracteres ajenos al formato devolvieron la alternativa sin consultar una ruta. Un JPG existente conservó su ruta y un identificador sin archivo recibió la alternativa. | APROBADA | [entorno](entorno.txt) |
| RG-11 | Regla de publicación y validación del año en Java | Java 17 confirmó las reglas para fecha futura, fecha del día, fecha pasada y existencia cero. El validador rechazó los años 0000 y 10000 en ambas zonas probadas. | APROBADA | [entorno](entorno.txt) |

La comprobación de publicación se repitió leyendo la fecha, el aviso y la acción dentro de la ficha del cliente porque la primera aserción de visibilidad no los identificó correctamente. La repetición observó Apartar para el 15 de diciembre y Agregar al carrito para el 14 de diciembre. Las dos vistas quedaron capturadas. [Publicación futura](15-publicacion-futura.png) · [Publicación en fecha](16-publicacion-en-fecha.png)

## Evidencias principales

La portada migrada conserva la apariencia de la primera ejecución. El registro HTTP confirma que se eliminó la solicitud del fondo secundario inexistente.

![Portada de SOFT W-LEARN](01-inicio-migrado.png)

La ficha creada por la interfaz muestra SW00006 con fecha 2026-12-01. PostgreSQL confirmó el mismo valor y el estado activo tras el alta.

![Alta de SW00006](07-alta-articulo.png)

La edición guardó el 29 de febrero de 2024 y la fecha se mostró en el catálogo.

![Fecha bisiesta guardada en el catálogo](10-fecha-correcta.png)

El formulario de alta muestra la imagen local desde que se abre.

![Imagen predeterminada en el formulario](11-imagen-predeterminada.png)

Applications muestra la fila desplegada con la marca de habilitación y el motor web.

![Aplicación proyectofinal desplegada en GlassFish](09-consola-glassfish.png)

## Resumen

| Indicador | Casos originales repetidos | Casos adicionales | Total |
|---|---:|---:|---:|
| Ejecutados | 17 | 11 | 28 |
| Aprobados | 17 | 11 | 28 |
| Fallidos | 0 | 0 | 0 |
| Bloqueados | 0 | 0 | 0 |
| No ejecutados | 0 | 0 | 0 |
| Aprobación sobre casos ejecutados | 100 % | 100 % | 100 % |

Se entregaron 22 capturas PNG, incluida una de la reproducción antes del cambio. Se verificaron las referencias, las dimensiones y la integridad de cada PNG. La primera ejecución se conserva en su carpeta original. [Resultados anteriores](../RESULTADOS.md)

La consola de GlassFish conservó un HTTP 404 de un script de su tema. La tabla Applications cargó y confirmó el despliegue. Las pantallas de SOFT W-LEARN evaluadas no registraron HTTP 404 de recursos gráficos ni HTTP 500. [Registro HTTP](resultados-http.txt)
