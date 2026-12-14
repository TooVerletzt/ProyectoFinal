# Matriz de pruebas y criterios de aceptación

Estado inicial de todos los casos: **pendiente de ejecución**. Preparar datos sintéticos, base aislada y cuentas de prueba; anotar versión, commit, resultado observado y evidencia para cada ejecución. Los resultados esperados no son resultados comprobados.

## 1. Regresión de la migración

| ID | Caso / entrada | Resultado esperado | Tipo |
|---|---|---|---|
| R01 | Abrir catálogo sin sesión | Lista de artículos activos, sin acciones administrativas | E2E |
| R02 | Login administrador válido | Sesión y acciones de alta/cambio/baja visibles | E2E |
| R03 | Login cliente válido | Sesión de cliente, sin acciones de administración | E2E |
| R04 | Credenciales erróneas con formato válido | Rechazo sin autenticar | Integración/E2E |
| R05 | Usuario de 2, 3, 20 y 21 caracteres; símbolo inválido | Límites 3-20 alfanuméricos | Unitaria |
| R06 | Contraseña de 5, 6, 12 y 13 caracteres; símbolo inválido | Límites 6-12 alfanuméricos | Unitaria |
| R07 | Administrador agrega artículo válido | Persistencia y visualización en catálogo | Integración/E2E |
| R08 | Administrador modifica artículo | Registro actualizado sin duplicado | Integración/E2E |
| R09 | Administrador da de baja artículo | Registro permanece con bajalogica=1 y no se lista | Integración/E2E |
| R10 | Cliente intenta abrir/ejecutar edición | Acceso denegado, sin cambios en BD | E2E |
| R11 | Anónimo intenta abrir/ejecutar edición | Acceso denegado, sin cambios en BD | E2E |
| R12 | Logout y nuevo acceso a edición | Sesión invalidada y acceso denegado | E2E |
| R13 | Fecha válida, inválida y cambio de año | Conversión y validación correctas | Unitaria/E2E |
| R14 | Carga de inicio, catálogo y edición | Plantillas, estilos, imágenes y navegación correctos | E2E |
| R15 | Nombre con apóstrofo/acento y datos SQL adversos de prueba | Persistencia correcta y sin alteración de la consulta | Integración |
| R16 | BD no disponible | Error controlado sin divulgar credenciales | Integración |

R10/R11 son requisitos originales del PDF, no garantías del código heredado. Si fallan en la línea base, documentar el defecto y la corrección, sin declarar equivalencia exacta en esos casos. R15/R16 incluyen endurecimiento técnico.

## 2. Extensión: filtros y paginación

| ID | Caso / entrada | Resultado esperado | Tipo |
|---|---|---|---|
| E01 | Buscar nombre o clave existentes | Coincidencias activas | Integración/E2E |
| E02 | Buscar término inexistente | Mensaje sin resultados y navegación segura | E2E |
| E03 | Filtro marca/tipo y combinación | Coincidencias de todos los criterios | Integración |
| E04 | Página de 5, 10 o 20 | Máximo indicado y conteo coherente | Unitaria/E2E |
| E05 | Avanzar y volver | Orden estable, sin duplicar ni omitir filas | Integración |
| E06 | Primera, última y lista vacía | Límites de navegación correctos | Unitaria |
| E07 | Cambiar filtro desde página posterior | Regresa a primera página | Unitaria/E2E |
| E08 | Limpiar filtros | Catálogo activo completo y página inicial | E2E |
| E09 | Búsqueda de artículo dado de baja | No aparece ni cuenta como resultado | Integración |
| E10 | Anónimo y administrador consultan | Catálogo público y controles según rol | E2E |

## 3. Evidencias y automatización

JUnit para lógica/validadores; Failsafe para integración real con PostgreSQL; pruebas de navegación en GlassFish para CDI, sesiones y XHTML; JaCoCo como evidencia complementaria, sin inventar porcentajes. Antes de extender, ejecutar R01-R16 sobre la migración y comparar con la línea base original cuando sea posible. Registrar los defectos originales por separado. Repetir regresión después de la extensión.

Criterio final: `mvn clean verify` satisfactorio, WAR desplegado sobre JDK 17, pruebas de reglas críticas aprobadas y capturas/logs sin secretos. Guardar resultados reales en `docs/evidencias/` y documentar los bloqueos o casos no ejecutados.
