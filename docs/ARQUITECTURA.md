# Arquitectura de SOFT W-LEARN

SOFT W-LEARN se ejecuta como un WAR monolítico en GlassFish. El navegador solicita vistas Facelets y envía sus formularios a Jakarta Faces. Los beans CDI conservan el estado de vista o de sesión según el flujo, y el código Java accede a PostgreSQL por JDBC.

```mermaid
flowchart LR
    navegador["Navegador"]
    subgraph servidor["GlassFish 7.1.1 · WAR ProyectoFinal"]
        entrada["Contenedor Servlet"]
        filtro["FiltroAcceso · edición administrativa"]
        faces["FacesServlet y vistas Facelets"]
        control["Beans CDI y validadores Faces"]
        modelo["CatalogoRepositorio, Articulo, Usuario y Cliente"]
        jdbc["AccesoDatos · pgJDBC"]
        recursos["Plantillas, CSS y recursos gráficos"]
        entrada -->|"Vistas públicas y login"| faces
        entrada -->|"articuloEdicion.xhtml"| filtro
        filtro -->|"Sesión de administrador"| faces
        faces --> control
        faces --> recursos
        control --> modelo
        modelo --> jdbc
    end
    db[("PostgreSQL 16 · tiendasw")]
    navegador -->|"HTTP · /ProyectoFinal/"| entrada
    jdbc -->|"PreparedStatement"| db
```

## Componentes y responsabilidades

| Componente | Ámbito o capa | Responsabilidad |
|---|---|---|
| XHTML y plantillas Facelets | Presentación | Inicio, menú, login, catálogo, edición y registro. El Servlet de Faces atiende `/faces/*` y `*.xhtml`. [Vistas](../src/main/webapp/) · [Descriptores](../src/main/webapp/WEB-INF/) |
| `ConsultaArticulos` / `oConsArticulos` | `@ViewScoped` | Mantiene búsqueda, filtros, conteo y página entre envíos del catálogo. [Bean](../src/main/java/modelo/jbs/ConsultaArticulos.java) |
| `LoginJB` / `oLogin` | `@RequestScoped` | Autentica mediante `Cliente` o `Usuario`, cambia el identificador de sesión tras el login e invalida la sesión en Logout. [Bean](../src/main/java/modelo/jbs/LoginJB.java) |
| `Identificado` / `oIdentificado` | `@SessionScoped` | Guarda el usuario identificado y comunica si su rol es cliente o administrador. [Bean](../src/main/java/modelo/jbs/Identificado.java) |
| `EdicionArticulo` / `oEdicion` | `@SessionScoped` | Selecciona y precarga artículos. Comprueba el rol antes de ejecutar altas, modificaciones o bajas. [Bean](../src/main/java/modelo/jbs/EdicionArticulo.java) |
| `RegistroCliente` / `registroCliente` | `@RequestScoped` | Comprueba la confirmación y llama al alta de cuenta y perfil. Atiende la vista directa `faces/registrarCliente.xhtml`. [Bean](../src/main/java/modelo/jbs/RegistroCliente.java) |
| `ImagenArticulo` / `imagenArticulo` | `@ApplicationScoped` | Comprueba dentro del WAR si el JPG existe y resuelve `sin-imagen.svg` cuando hace falta. [Bean](../src/main/java/modelo/jbs/ImagenArticulo.java) |
| `FiltroAcceso` y validadores | Servlet y Faces | Protegen la vista de edición y comprueban formato de credenciales y año de salida. [Filtro](../src/main/java/modelo/filtro/FiltroAcceso.java) · [Validadores](../src/main/java/modelo/validadores/) |
| `CatalogoRepositorio`, `Articulo`, `Usuario`, `Cliente`, `AccesoDatos` | Modelo y persistencia | Consultas de catálogo, escritura de artículos, identidad y registro. La conexión se configura con variables de entorno y las consultas y actualizaciones usan `PreparedStatement`. [Modelo](../src/main/java/modelo/) |

El filtro redirige al anónimo a Login y responde HTTP 403 al cliente que solicita edición. La comprobación del rol también se realiza en la acción del bean, además de condicionar los botones del catálogo. [Regresión de permisos](evidencias/pruebas/regresion-sql/RESULTADOS.md#validación-de-glassfish)

El catálogo recupera únicamente filas activas. Compara clave y nombre sin distinción de mayúsculas, aplica marca y tipo como filtros exactos y usa los mismos criterios para el conteo y la página ordenada por clave. PostgreSQL aplica `LIMIT` y `OFFSET`; el bean vuelve a la primera página al buscar o limpiar. [Repositorio de catálogo](../src/main/java/modelo/CatalogoRepositorio.java)

## Modelo de datos

Nombres de columnas según el esquema PostgreSQL. Se muestran todas las llaves declaradas en el DDL.

```mermaid
erDiagram
    usuario ||--o| cliente : "tiene perfil"
    articulo ||--o| venta : "figura en"
    cliente ||..o{ venta : "se vincula a"
    venta ||--o| direccion : "tiene dirección"

    usuario {
        varchar clave PK
        varchar psswd
        smallint tipo
    }
    cliente {
        varchar clave PK, FK
        varchar nombreusuario
        varchar apellidop
        varchar apellidom
        varchar telefonof
        varchar telefonoc
        varchar correoe
    }
    articulo {
        varchar clave PK
        varchar nombre
        varchar marca
        date fechasalida
        varchar tipo
        float4 precio
        int existencia
        text requisitoshw
        text requisitossw
        text descripcion
        varchar imagen
        smallint bajalogica
    }
    venta {
        varchar articuloclave PK, FK
        date fecha
        smallint apartado
        varchar claveventa FK
    }
    direccion {
        varchar ventaarticuloclave PK, FK
        varchar calle
        varchar numext
        varchar numint
        varchar colonia
        varchar ciudad
        varchar estado
        varchar codigopostal
    }
```

- `usuario.tipo = 0` representa al administrador y `tipo = 1` al cliente. El registro inserta primero `usuario` y después `cliente` con la misma clave, en una transacción.
- `articulo.fechasalida` se conserva como `DATE` y Java la maneja con `LocalDate`. `bajalogica = 0` identifica artículos activos y `1` los dados de baja.
- `venta.articuloclave` también es la llave primaria de `venta`, de modo que el DDL permite como máximo una fila de venta por artículo. `direccion.ventaarticuloclave` permite como máximo una dirección por fila de venta. El esquema conserva ambas entidades históricas. La validación actual cubre catálogo, identidad, registro y administración de artículos. [Esquema](../database/creacion.sql) · [Datos iniciales](../database/llenado.sql)
