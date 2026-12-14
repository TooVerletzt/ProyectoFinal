# Resultados de ejecución del sistema heredado

## Fecha

14 de diciembre de 2026.

## Objetivo

Establecer una línea base funcional del sistema SOFT W-LEARN antes de realizar la migración a Java 17 y Jakarta EE.

## Entorno de ejecución

- Apache Tomcat 9.0.125.
- Java 8 Eclipse Temurin.
- JSF Mojarra 2.1.1 FCS.
- PostgreSQL 16.
- Docker 29.3.0.
- Puerto HTTP: 8081.
- Artefacto original: proyectoUII.war.

## Resultados obtenidos

| Prueba | Resultado |
|---|---|
| Despliegue del WAR original | Aprobada |
| Acceso a la página principal | Aprobada |
| Consulta pública del catálogo | Aprobada |
| Recuperación de productos desde PostgreSQL | Aprobada |
| Visualización del formulario de login | Aprobada |
| Autenticación del administrador | Aprobada |
| Recuperación de datos en formularios de edición | Defecto observado |
| Alta de artículos | Pendiente de verificar |
| Modificación de artículos | No verificada satisfactoriamente |
| Baja lógica de artículos | No verificada satisfactoriamente |
| Carga completa de datos iniciales | Fallida parcialmente |
| Cierre de sesión | Pendiente de verificar |

## Defectos identificados

### DEF-01. Inconsistencia de integridad referencial

El script de llenado intenta insertar un cliente cuya clave no existe en la tabla usuario. PostgreSQL rechaza la operación por una restricción de llave foránea.

### DEF-02. Formularios administrativos sin información

Los formularios de modificación y eliminación aparecen sin los datos del producto seleccionado y presentan una imagen que no se carga.

### DEF-03. Error de navegación

Se presenta un error al resolver la ruta /../error. La clase EdicionArticulo compilada dentro del WAR contiene rutas relativas de navegación que difieren del código fuente entregado.

### DEF-04. Diferencias entre código fuente y WAR

Se identificaron diferencias en las vistas XHTML y en la implementación compilada del bean EdicionArticulo. El código fuente será utilizado como referencia principal para la migración, conservando el WAR como evidencia histórica del comportamiento observado.

## Conclusión

Se comprobó que el sistema heredado puede desplegarse en un entorno aislado y realizar operaciones de consulta y autenticación. No obstante, presenta defectos preexistentes relacionados con la persistencia, la navegación y la recuperación de artículos.

Estos resultados serán utilizados como referencia durante las pruebas de regresión. La migración deberá preservar las funcionalidades existentes y corregir de manera documentada los defectos que impidan cumplir los requisitos originales del sistema.