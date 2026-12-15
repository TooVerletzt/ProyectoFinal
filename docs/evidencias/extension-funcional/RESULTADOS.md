# Resultados de la extensión funcional de SOFT W-LEARN

Se evaluó `005-extension-funcional` en el commit `beb5118` el 15/12/2026, hora de Ciudad de México. Playwright ejecutó los flujos en GlassFish 7.1.1 con Java 17, sobre `http://localhost:8082/ProyectoFinal/`. [Entorno](entorno.txt)

## Resumen

| Total | Ejecutadas | Aprobadas | Fallidas | Bloqueadas | Aprobación sobre ejecutadas | Capturas PNG |
|---:|---:|---:|---:|---:|---:|---:|
| 27 | 27 | 27 | 0 | 0 | 100,00 % | 27 |

`mvn clean package` terminó con `BUILD SUCCESS` en Java 17. El registro de Maven no informó pruebas unitarias ejecutadas. [Registro de entorno](entorno.txt)

## Pruebas

| ID | Caso | Estado | Resultado observado | Evidencia |
|---|---|---|---|---|
| CP-01 | Catálogo anónimo | APROBADA | La portada y el catálogo público respondieron HTTP 200. El enlace de Inicio llevó a los cuatro productos activos sin controles administrativos ni de compra. | [cp-01-catalogo-publico](cp-01-catalogo-publico.png) |
| CP-02 | Acceso anónimo a edición | APROBADA | La vista de edición redirigió al anónimo a Login mediante HTTP 302. | [cp-02-permiso-anonimo](cp-02-permiso-anonimo.png) · [resultados-http](resultados-http.txt) |
| CP-03 | Catálogo del administrador | APROBADA | El administrador inició sesión y dispuso de Agregar, Modificar y Eliminar. | [cp-03-catalogo-administrador](cp-03-catalogo-administrador.png) |
| CP-04 | Catálogo del cliente | APROBADA | El cliente inició sesión. El catálogo mostró los cuatro originales, con cantidad y selección por artículo, sin acciones administrativas. | [cp-04-catalogo-cliente](cp-04-catalogo-cliente.png) |
| CP-05 | Acceso del cliente a edición | APROBADA | La vista de edición denegó el acceso al cliente con HTTP 403. | [cp-05-permiso-cliente](cp-05-permiso-cliente.png) · [resultados-http](resultados-http.txt) |
| CP-06 | Alta del primer temporal | APROBADA | SW09001 apareció en el catálogo. PostgreSQL confirmó los campos ingresados y bajalogica = 0. | [cp-06-alta-sw09001](cp-06-alta-sw09001.png) · [verificacion-postgresql](verificacion-postgresql.txt) |
| CP-07 | Alta del segundo temporal | APROBADA | SW09002 apareció en el catálogo. PostgreSQL confirmó los campos ingresados y bajalogica = 0. | [cp-07-alta-sw09002](cp-07-alta-sw09002.png) · [verificacion-postgresql](verificacion-postgresql.txt) |
| CP-08 | Búsqueda por nombre | APROBADA | La búsqueda parcial Office devolvió Office 2010. | [cp-08-buscar-nombre](cp-08-buscar-nombre.png) |
| CP-09 | Búsqueda por clave | APROBADA | La clave SW00003 devolvió AutoCAD. | [cp-09-buscar-clave](cp-09-buscar-clave.png) |
| CP-10 | Búsqueda en mayúsculas | APROBADA | AUTOCAD encontró el artículo con mayúsculas mixtas. | [cp-10-buscar-mayusculas](cp-10-buscar-mayusculas.png) |
| CP-11 | Búsqueda en minúsculas | APROBADA | office encontró Office 2010. | [cp-11-buscar-minusculas](cp-11-buscar-minusculas.png) |
| CP-12 | Caracteres especiales | APROBADA | Acentos, ampersand, porcentaje y guion bajo coincidieron literalmente con la ficha temporal. | [cp-12-caracteres-especiales](cp-12-caracteres-especiales.png) |
| CP-13 | Búsqueda sin coincidencias | APROBADA | El total fue 0 y se mostró el aviso sin paginación. | [cp-13-sin-resultados](cp-13-sin-resultados.png) |
| CP-14 | Filtro por marca | APROBADA | Microsoft devolvió exactamente los dos productos de esa marca. | [cp-14-filtrar-marca](cp-14-filtrar-marca.png) |
| CP-15 | Filtro por categoría | APROBADA | Desarrollo devolvió solo AutoCAD. | [cp-15-filtrar-categoria](cp-15-filtrar-categoria.png) |
| CP-16 | Filtros combinados | APROBADA | Texto, marca y categoría coincidieron en un solo producto. Cambiar la categoría a Desarrollo devolvió 0. | [cp-16-filtros-combinados](cp-16-filtros-combinados.png) |
| CP-17 | Botón Limpiar | APROBADA | Limpiar quitó texto, marca y categoría, restableció tamaño 5 y volvió a la primera página del catálogo completo. | [cp-17-limpiar-filtros](cp-17-limpiar-filtros.png) |
| CP-18 | Paginación con tamaño 5 | APROBADA | Con tamaño 5 se mostraron 5 de 6 productos. Los botones reflejaron el límite de páginas. | [cp-18-pagina-tamano-5](cp-18-pagina-tamano-5.png) |
| CP-19 | Paginación con tamaño 10 | APROBADA | Con tamaño 10 se mostraron 6 de 6 productos. Los botones reflejaron el límite de páginas. | [cp-19-pagina-tamano-10](cp-19-pagina-tamano-10.png) |
| CP-20 | Paginación con tamaño 20 | APROBADA | Con tamaño 20 se mostraron 6 de 6 productos. Los botones reflejaron el límite de páginas. | [cp-20-pagina-tamano-20](cp-20-pagina-tamano-20.png) |
| CP-21 | Anterior, Siguiente y límites | APROBADA | La secuencia 1 → 2 → 1 conservó las seis claves sin duplicados. Los botones se deshabilitaron en ambos extremos. | [cp-21-navegacion-paginas](cp-21-navegacion-paginas.png) · [cp-21-ultima-pagina](cp-21-ultima-pagina.png) |
| CP-22 | Reinicio de página al filtrar | APROBADA | Desde la segunda página, el filtro QA Temporal volvió a la primera y mostró ambos temporales. | [cp-22-reinicio-pagina-al-filtrar](cp-22-reinicio-pagina-al-filtrar.png) |
| CP-23 | Modificación desde la segunda página | APROBADA | La edición de SW09002 partió de la página 2 y guardó el nuevo nombre y 12 unidades. PostgreSQL confirmó que las demás columnas se conservaron. | [cp-23-modificar-segunda-pagina](cp-23-modificar-segunda-pagina.png) · [cp-23-edicion-desde-pagina-2](cp-23-edicion-desde-pagina-2.png) · [verificacion-postgresql](verificacion-postgresql.txt) |
| CP-24 | Baja lógica del primer temporal | APROBADA | La baja de SW09001 conservó la fila con bajalogica = 1. Su búsqueda pública devolvió 0 resultados. | [cp-24-baja-sw09001](cp-24-baja-sw09001.png) · [verificacion-postgresql](verificacion-postgresql.txt) |
| CP-25 | Baja lógica del segundo temporal | APROBADA | La baja de SW09002 conservó la fila con bajalogica = 1. Su búsqueda pública devolvió 0 resultados. | [cp-25-baja-sw09002](cp-25-baja-sw09002.png) · [verificacion-postgresql](verificacion-postgresql.txt) |
| CP-26 | Integridad de los datos originales | APROBADA | Las 12 columnas de cada original coincidieron antes y después. Los cuatro siguen activos y el catálogo recuperó su conjunto inicial. | [verificacion-postgresql](verificacion-postgresql.txt) |
| CP-27 | Respuestas HTTP de la aplicación | APROBADA | Durante los flujos no se observaron HTTP 5xx ni errores HTTP para imágenes u hojas de estilo. | [resultados-http](resultados-http.txt) |

## Estado de los datos

Las 12 columnas de los cuatro productos originales coincidieron antes y después. El catálogo quedó con sus cuatro claves activas. [Comparación de PostgreSQL](verificacion-postgresql.txt)

La consulta final devolvió `SW09001` con `bajalogica = 1` y `SW09002` con `bajalogica = 1`. Las bajas se ejecutaron por la interfaz. [Filas temporales](verificacion-postgresql.txt)

## Defectos e incidencias

No se detectaron defectos en los casos ejecutados. CP-01 y CP-04 se repitieron tras ajustar la navegación y el selector de los controles de cantidad. [Registro de ejecución](errores/registro.txt)

[Registro de errores](errores/registro.txt) · [Registro HTTP](resultados-http.txt)

## Capturas principales

Acentos, ampersand, porcentaje y guion bajo coincidieron literalmente con la ficha temporal.

![cp-12-caracteres-especiales](cp-12-caracteres-especiales.png)

Texto, marca y categoría coincidieron en un solo producto. Cambiar la categoría a Desarrollo devolvió 0.

![cp-16-filtros-combinados](cp-16-filtros-combinados.png)

Segunda página con un producto, Anterior disponible y Siguiente deshabilitado.

![cp-21-ultima-pagina](cp-21-ultima-pagina.png)

La edición de SW09002 partió de la página 2 y guardó el nuevo nombre y 12 unidades. PostgreSQL confirmó que las demás columnas se conservaron.

![cp-23-modificar-segunda-pagina](cp-23-modificar-segunda-pagina.png)

La baja de SW09002 conservó la fila con bajalogica = 1. Su búsqueda pública devolvió 0 resultados.

![cp-25-baja-sw09002](cp-25-baja-sw09002.png)

