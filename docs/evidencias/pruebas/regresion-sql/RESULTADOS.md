# Regresión de consultas SQL en SOFT W-LEARN

Se ejecutó en `006-pruebas` sobre `98de990` el 15/12/2026 17:41 CST. La suite de integración reconstruyó el esquema en PostgreSQL 16 temporal. El WAR se compiló con Amazon Corretto 17 y GlassFish 7.1.1 confirmó el despliegue de `proyectofinal` y HTTP 200. [Despliegue](despliegue.txt)

Los flujos de autenticación y artículos usan parámetros JDBC. El alta de clientes crea la cuenta de tipo cliente y su perfil en una sola transacción, con reversión al fallar cualquiera de las escrituras. Se conectó el formulario existente a ese método en su ruta directa. Los enlaces del menú y los permisos de administración conservan su comportamiento.

## Resultados

| Suite | Aprobadas | Fallidas | Bloqueadas | Evidencia |
|---|---:|---:|---:|---|
| Unitarias | 55 | 0 | 0 | [Surefire](unitarias.txt) |
| Integración en PostgreSQL 16 | 34 | 0 | 0 | [Failsafe](integracion.txt) |
| Navegador Playwright | 13 | 0 | 0 | [HTTP](resultados-http.txt) · [Persistencia](verificacion-postgresql.txt) |

La suite agrega diez pruebas de integración para autenticar ambos roles, comprobar el tratamiento literal de la puntuación, validar la llave foránea, revertir un alta incompleta, rechazar duplicados y persistir altas, cambios y bajas de artículos.

## Cobertura JaCoCo

| Métrica | Cubiertas / totales | Cobertura |
|---|---:|---:|
| Líneas | 346/515 | 67,18 % |
| Instrucciones | 1655/2248 | 73,62 % |
| Ramas | 129/196 | 65,82 % |
| Métodos | 123/180 | 68,33 % |

JaCoCo combina las pruebas unitarias y de integración. La verificación de GlassFish se registra por separado. [Captura](jacoco.png) · [Cobertura por clase](cobertura.txt) · [Reporte HTML](jacoco-html.zip) · [XML](jacoco.xml)

## Validación de GlassFish

| Caso | Estado | Resultado | Captura |
|---|---|---|---|
| WEB-01 | APROBADA | La edición redirige al visitante anónimo a Login. | [Captura](web-01-acceso-anonimo.png) |
| WEB-02 | APROBADA | La confirmación incorrecta se rechazó y PostgreSQL no registró filas. | [Captura](web-02-registro-validacion.png) |
| WEB-03 | APROBADA | El alta web creó una cuenta de tipo cliente y su perfil vinculado. Se conservaron el apóstrofo y los acentos. | [Captura](web-03-registro-correcto.png) |
| WEB-04 | APROBADA | El alta duplicada se rechazó y el perfil previo se conservó. | [Captura](web-04-registro-duplicado.png) |
| WEB-05 | APROBADA | La contraseña incorrecta fue rechazada y el navegador siguió anónimo. | [Captura](web-05-login-incorrecto.png) |
| WEB-06 | APROBADA | El cliente recién registrado abrió sesión y consultó el catálogo con los controles de cliente. | [Captura](web-06-cliente-catalogo.png) |
| WEB-07 | APROBADA | GlassFish respondió HTTP 403 al cliente que solicitó edición. | [Captura](web-07-cliente-restringido.png) |
| WEB-08 | APROBADA | El administrador inició sesión y conservó los controles de alta, modificación y baja. | [Captura](web-08-administrador-catalogo.png) |
| WEB-09 | APROBADA | El alta conservó el nombre con apóstrofo, las comillas de la descripción, la fecha y el precio. | [Captura](web-09-alta-articulo-literal.png) |
| WEB-10 | APROBADA | Modificar precargó la descripción literal y guardó nombre y fecha nuevos. El resto de los datos se conservó. | [Captura](web-10-modificacion-articulo.png) |
| WEB-11 | APROBADA | La baja dejó la fila con bajalogica = 1 y el catálogo público devolvió cero coincidencias. | [Captura](web-11-baja-logica.png) |
| WEB-12 | APROBADA | Los cuatro originales conservaron sus 12 columnas y el estado activo. Las filas temporales se retiraron. | — |
| WEB-13 | APROBADA | Los flujos recorridos no devolvieron HTTP 5xx ni errores en los recursos gráficos, scripts o estilos propios. | — |

La primera pasada detectó un rechazo del celular vacío. Se ajustó el validador y se volvió a desplegar antes de repetir las pruebas del navegador. [Registro](errores/registro.txt) · [Validación inicial](errores/primera-web-02-registro-validacion.png) · [Alta inicial](errores/primera-web-03-registro-correcto.png)

## Pendientes

El esquema conserva la representación histórica de las contraseñas. Queda pendiente migrarla a hashes adaptativos mediante un cambio independiente. [Revisión previa](../REVISION-SQL.md)
