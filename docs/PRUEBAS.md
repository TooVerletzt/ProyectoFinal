# Pruebas de SOFT W-LEARN

Abraham Castro Flores es el responsable de la modernización validada por estas pruebas. [Información académica y autoría](../README.md#información-académica-y-autoría)

Las suites ejecutables usan JUnit Jupiter 5.11.4, Surefire y Failsafe 3.5.2. JaCoCo 0.8.12 mide el código de producción. [Configuración de Maven](../pom.xml)

## Ejecutar las suites

Desde la raíz del repositorio, usa JDK 17, Maven y Docker. OpenSSL se usa para generar las contraseñas temporales.

```bash
java -version
mvn -version

mvn clean test
./scripts/pruebas-integracion.sh
```

`mvn clean test` ejecuta Surefire. El script inicia un PostgreSQL 16 desechable, asigna un puerto libre en loopback, carga el esquema y la fixture, y ejecuta `mvn -B -Pintegracion clean verify`. Al salir, retira el contenedor que creó. El perfil de integración comprueba que la base es temporal y requiere que se ejecute al menos una prueba de Failsafe. [Script](../scripts/pruebas-integracion.sh) · [Fixture](../src/test/resources/catalogo-fixture.sql) · [Verificación del aislamiento](../src/test/java/pruebas/PostgresTemporal.java)

| Salida | Ruta generada |
|---|---|
| Resultados unitarios | `target/surefire-reports/` |
| Resultados de integración | `target/failsafe-reports/` |
| Informe JaCoCo | `target/site/jacoco/index.html` |
| Contadores de cobertura | `target/site/jacoco/jacoco.xml` |
| WAR | `target/proyecto-final.war` |

Guarda los reportes fuera de `target/` antes de otra ejecución con `clean`. El agente acumula la cobertura de ambas suites en la misma ejecución de verificación. `mvn clean verify` sin el perfil genera cobertura de las unitarias.

## Resultados verificados

La regresión de SQL del 15 de diciembre de 2026 registró **55 unitarias y 34 de integración aprobadas, con cero fallos y cero omitidas**. El empaquetado de documentación repitió las 55 unitarias con Java 17. La instalación desde cero se comprobó en un dominio GlassFish temporal y un PostgreSQL nuevo, con puertos alternativos. La portada respondió HTTP 200 y el catálogo mostró los cuatro artículos iniciales.

| Suite | Alcance | Aprobadas | Fallidas |
|---|---|---:|---:|
| Surefire | Fechas y disponibilidad, permisos, serialización, tamaños de página y validadores. | 55 | 0 |
| Failsafe | Catálogo real, caracteres literales, paginación, recuperación tras bloqueos, autenticación, integridad del registro y altas, cambios y bajas de artículos. | 34 | 0 |

[Reporte unitario](evidencias/pruebas/regresion-sql/unitarias.txt) · [Reporte de integración](evidencias/pruebas/regresion-sql/integracion.txt)

### Cobertura JaCoCo de unitarias e integración

| Métrica | Cubiertas / totales | Cobertura |
|---|---:|---:|
| Líneas | 346 / 515 | 67,18 % |
| Instrucciones | 1655 / 2248 | 73,62 % |
| Ramas | 129 / 196 | 65,82 % |
| Métodos | 123 / 180 | 68,33 % |

La capa web también tiene evidencia en Playwright. Sus recorridos de navegador están fuera de los contadores de esta corrida de JaCoCo. [Detalle por clase](evidencias/pruebas/regresion-sql/cobertura.txt) · [Captura](evidencias/pruebas/regresion-sql/jacoco.png) · [HTML comprimido](evidencias/pruebas/regresion-sql/jacoco-html.zip) · [XML](evidencias/pruebas/regresion-sql/jacoco.xml)

## Pruebas funcionales en GlassFish

| Ejecución | Casos | Aprobadas | Fallidas | Bloqueadas | Evidencia |
|---|---:|---:|---:|---:|---|
| Primera validación de la migración | 17 | 14 | 3 | 0 | [Resultados iniciales](evidencias/glassfish/RESULTADOS.md) |
| Regresión de migración tras las correcciones | 28 | 28 | 0 | 0 | [17 casos repetidos y 11 adicionales](evidencias/glassfish/regresion/RESULTADOS.md) |
| Extensión funcional | 27 | 27 | 0 | 0 | [Filtros, paginación y permisos](evidencias/extension-funcional/RESULTADOS.md) |
| Regresión SQL en navegador | 13 | 13 | 0 | 0 | [Registro, login, permisos y artículos](evidencias/pruebas/regresion-sql/RESULTADOS.md) |

Las cifras corresponden a ejecuciones distintas y sus matrices se solapan. Los reportes contienen resultados y capturas de las pruebas históricas con Playwright. Para repetir los flujos en navegador:

1. Prepara y despliega una instancia local de demostración. Usa las cuentas de prueba y comprueba primero el catálogo público. [Instalación](../README.md#instalación-desde-cero)
2. Prueba búsqueda por nombre y clave, marca, categoría, combinaciones y Limpiar. Selecciona cada tamaño de página y comprueba que cambiar filtros restablece la página. Usa dos altas temporales si necesitas seis artículos para verificar el límite con tamaño 5.
3. Abre la edición sin sesión y como cliente para comprobar la redirección y el HTTP 403 respectivamente. Como administrador, prueba el alta, la modificación y la baja lógica de un temporal. Contrasta su fecha y `bajalogica` en PostgreSQL con una consulta de solo lectura.
4. Abre `/ProyectoFinal/faces/registrarCliente.xhtml` como visitante. Usa una cuenta ficticia disponible, comprueba el rechazo de una confirmación distinta y del duplicado, y prueba el login con el nuevo cliente.
5. Comprueba que los cuatro artículos originales siguen activos e intactos al terminar. Retira únicamente los datos temporales de la prueba. [Persistencia de la última regresión](evidencias/pruebas/regresion-sql/verificacion-postgresql.txt)

[Casos y criterios del diagnóstico](diagnostico/MATRIZ_PRUEBAS.md)
