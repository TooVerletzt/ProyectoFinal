# Preguntas y respuestas para la defensa

## ¿Qué funcionalidad se conservó del proyecto original?

La consulta pública del catálogo y la administración de artículos mediante alta, modificación y baja lógica con sesión de administrador. Se conservó el diseño general con Facelets y se mantuvo la fila de cada artículo dado de baja. [Requisitos y evidencias](../ENTREGABLES.md)

## ¿Con qué versión de Java funcionaba el sistema heredado?

La configuración original especificaba Java 6. El WAR de referencia se ejecutó en el laboratorio con Java 8 y Tomcat 9.0.125. La compilación actual del WAR se verifica con Java 17. Son tres observaciones de etapas distintas. [Inventario](../diagnostico/INVENTARIO_TECNICO.md) · [Ejecución heredada](../evidencias/legacy/RESULTADOS.md)

## ¿Por qué GlassFish 7.1.1?

Proporciona las APIs de Jakarta EE 10 que usa la aplicación y admite Java 17, que es el objetivo fijado para ejecutar y compilar. GlassFish 8 corresponde a Jakarta EE 11 y exige Java 21 como mínimo. [Decisiones de migración](../MIGRACION.md)

## ¿Por qué migrar los managed beans a CDI?

La configuración moderna integra los beans con `@Named` y permite inyectar la identidad de sesión en los flujos que la necesitan. El ámbito de vista conserva criterios y página después de enviar los filtros. Login y registro tienen ámbito de solicitud, e identidad y edición tienen ámbito de sesión. [Componentes y ámbitos](../ARQUITECTURA.md#componentes-y-responsabilidades)

## ¿Cómo se verifica que un cliente no pueda editar un producto?

El catálogo condiciona los controles visibles al rol. El filtro de acceso redirige a Login si no hay sesión y devuelve HTTP 403 para un cliente. La acción de edición comprueba además el permiso antes de guardar. La regresión web probó la ruta directa con ambos roles. [Filtro](../../src/main/java/modelo/filtro/FiltroAcceso.java) · [Acción de edición](../../src/main/java/modelo/jbs/EdicionArticulo.java) · [Navegación verificada](../evidencias/pruebas/regresion-sql/RESULTADOS.md#validación-de-glassfish)

## ¿Cómo se solucionó la fecha que se guardaba un día antes?

La fecha del artículo se trataba como un instante que cambiaba de día al pasar de GMT a la zona de la JVM. Ahora se usa `LocalDate` en Java y se persiste como `DATE` en PostgreSQL. Se verificaron límites de mes y año, el 29 de febrero y el rechazo de fechas inválidas. [Defecto y corrección](../evidencias/glassfish/regresion/CORRECCIONES.md)

## ¿Qué evita que se guarde un cliente sin su cuenta?

El registro escribe primero la cuenta de tipo cliente y después su perfil con la misma clave, dentro de una transacción. La llave foránea exige que el usuario exista. La integración verificó que, al fallar la segunda escritura, se revierte la primera, y que un duplicado conserva el perfil existente. [SQL](../../database/creacion.sql) · [Pruebas de registro](../../src/test/java/modelo/AutenticacionRegistroIT.java)

## ¿La parametrización protege también el almacenamiento de las contraseñas?

`PreparedStatement` enlaza los valores como datos y permite tratar literalmente los apóstrofos y los demás símbolos. La columna histórica sigue guardando contraseñas sin hashes adaptativos. La migración de ese almacenamiento requiere un cambio aparte antes de usar la aplicación fuera de la demostración local. [Migración](../MIGRACION.md#limitación-pendiente) · [Regresión SQL](../evidencias/pruebas/regresion-sql/RESULTADOS.md)

## ¿Cómo funciona la paginación y cómo se verificó?

La consulta de conteo y la consulta de artículos aplican los mismos filtros y excluyen bajas lógicas. La página se ordena por clave y PostgreSQL aplica `LIMIT` y `OFFSET`. Con seis productos y tamaño cinco, la evidencia mostró cinco en la primera página y uno en la segunda. Se probó modificar el producto de la segunda página y reiniciar la página al filtrar. [Repositorio de catálogo](../../src/main/java/modelo/CatalogoRepositorio.java) · [Pruebas funcionales](../evidencias/extension-funcional/RESULTADOS.md)

## ¿Qué diferencia hay entre las 55 unitarias y las 34 de integración?

Las unitarias cubren reglas, permisos, validadores, serialización y estado del catálogo sin necesitar la base del despliegue. Las pruebas de integración ejecutan el código contra PostgreSQL 16 temporal, con esquema y datos controlados. Ambas suites aprobaron todos los casos en la regresión SQL. [Procedimiento y resultados](../PRUEBAS.md)

## ¿Se pueden sumar las cifras de todas las pruebas funcionales?

Las matrices corresponden a ejecuciones distintas que repiten varios flujos. La primera validación en GlassFish registró **14/17**, la regresión de migración **28/28**, la extensión **27/27** y la regresión SQL en navegador **13/13**. El informe de cada fase permite consultar su alcance. [Resumen por ejecución](../PRUEBAS.md#pruebas-funcionales-en-glassfish)

## ¿Qué significa 67,18 % de líneas cubiertas?

JaCoCo registró la ejecución de 346 de 515 líneas del código productivo durante las suites unitarias y de integración. Los otros contadores miden instrucciones (**73,62 %**), ramas (**65,82 %**) y métodos (**68,33 %**). Las pruebas de navegador tienen su propia evidencia y esos recorridos no forman parte del informe combinado. [Reporte de cobertura](../evidencias/pruebas/regresion-sql/cobertura.txt) · [Captura de JaCoCo](../evidencias/pruebas/regresion-sql/jacoco.png)

## ¿Cómo se repite la integración sin afectar la base que usa GlassFish?

El script inicia un contenedor PostgreSQL 16 temporal con un puerto de loopback libre, carga el esquema y la fixture y ejecuta Maven con el perfil `integracion`. Termina retirando su propio contenedor. [Script de integración](../../scripts/pruebas-integracion.sh) · [Guía de pruebas](../PRUEBAS.md#ejecutar-las-suites)

## ¿Qué cambios quedaron verificados y qué falta?

La instalación local, catálogo, login, registro de clientes y administración de artículos cuentan con evidencia. La comparación de filas confirmó que los cuatro artículos originales conservaron sus datos durante la última regresión. La prioridad pendiente es el almacenamiento con hashes adaptativos y una mayor cobertura de los caminos web. [Persistencia verificada](../evidencias/pruebas/regresion-sql/verificacion-postgresql.txt) · [Limitación](../MIGRACION.md#limitación-pendiente)
