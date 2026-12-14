# Plan de migración

## 1. Plataforma objetivo y justificación

Se propone JDK 17, Maven (WAR), Jakarta EE 10 Web Profile, Faces 4.0, CDI 4.0, Servlet 6.0, Jakarta Tags 3.0, GlassFish 7.1.1, PostgreSQL 16 y pgJDBC 42.7.x. Fijar versiones concretas de plugins y driver en el POM al implementarlo. Las APIs del servidor tendrán scope `provided`, evitando empaquetar implementaciones JSF antiguas.

La línea GlassFish 7.1.1 está probada con Java 17. GlassFish 8 exige Java 21 o superior: se prioriza el requisito de ejecución en Java 17. Si el docente exige la línea 8, acordar una segunda prueba en JDK 21 manteniendo `release 17` y verificando compatibilidad de APIs. No se afirma que la aplicación ya sea compatible con GlassFish 8.

## 2. Actividades ordenadas

| Orden | Rama / actividad | Prioridad | Horas | Criterio de salida |
|---|---|---|---:|---|
| 1 | 001: inventario, diagnóstico y plan | Alta | 3 | Informe PDF y matriz aprobados |
| 2 | 001: línea base aislada y evidencias | Alta | 2 | Flujos registrados o bloqueo documentado |
| 3 | 002: estructura Maven y release 17 | Alta | 2 | POM reproducible; incompatibilidades anotadas |
| 4 | 003: imports, CDI, XML y XHTML | Alta | 5 | WAR compilado; EL y validadores migrados |
| 5 | 003: sesiones, roles, JDBC parametrizado | Alta | 3 | Reglas y acceso protegidos |
| 6 | 004: PostgreSQL y GlassFish | Alta | 3 | Scripts reproducibles y despliegue real |
| 7 | 004/006: regresión de versión migrada | Alta | 3 | Matriz R ejecutada antes de extender |
| 8 | 005: filtros y paginación | Media | 4 | Catálogo funcional y sin bajas lógicas |
| 9 | 006: unitarias, integración y regresión final | Alta | 3 | `mvn clean verify` y evidencias |
| 10 | 007/008: README, changelog y exposición | Alta | 4 | Documentos y diapositivas |
| 11 | main: revisión e integración final | Alta | 1 | Entrega etiquetada y reproducible |

**Total estimado: 33 horas-persona**, revisión preliminar del esfuerzo tras el diagnóstico. No son horas reales ejecutadas. Las fases deben integrarse secuencialmente en `develop`; conservar `legacy/2012`, no adelantar la extensión antes de la regresión. El primer hito de compilación completa se sitúa en 003 porque el cambio de APIs es imprescindible para compilar contra Jakarta.

## 3. Extensión funcional propuesta

Filtrar el catálogo público por clave/nombre y, según los datos reales, marca/tipo. Añadir tamaño 5/10/20, anterior/siguiente, total y limpieza. Consultas parametrizadas, `bajalogica=0`, orden estable por clave, `LIMIT/OFFSET` y conteo con los mismos filtros. Reiniciar página al modificar filtros y conservar permisos de administración. Mantener plantillas; comprobar efectos de postbacks y estado de edición. La funcionalidad se implementará después de validar la migración.

## 4. Riesgos y mitigación

| Riesgo | Mitigación |
|---|---|
| No disponer del entorno de 2012 | Intentar reconstrucción aislada con dependencias del RAR; registrar impedimentos y usar PDF, código y capturas como referencia estática, no como prueba ejecutada. |
| Fallos de CDI o sesión | Conservar EL y ámbitos; revisar serialización, inyección y cierre de sesión. |
| Diferencias de rutas o recursos | Conservar mapping y plantillas; probar CSS, imágenes y navegación. |
| Encoding y datos SQL | Probar scripts con una base desechable, revisar conversiones y acentos. |
| Credenciales o accesos indebidos | Externalizar, rotar si son reales, probar autorización del servidor. |
| Incompatibilidad GlassFish 8/JDK 17 | Usar 7.1.1 y consultar al docente sobre una segunda plataforma. |

## 5. Referencias oficiales (consulta: 14/12/2026)

- Eclipse GlassFish: https://glassfish.org/download_gf7.html
- Requisitos GlassFish 7.1: https://glassfish.org/docs/7.1.1/release-notes.html
- Requisitos GlassFish 8: https://glassfish.org/docs/latest/installation-guide.html
- Jakarta Faces 4.0: https://jakarta.ee/specifications/faces/4.0/
- Maven y versión Java: https://maven.apache.org/guides/mini/guide-java-target.html
- Fuentes locales: `Proyecto.rar`, `Proy U2.pdf` (Proyecto 2, Lenguajes Web, 2012) y enunciado actual de migración.
