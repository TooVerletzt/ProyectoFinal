# SOFT W-LEARN

Aplicación web de catálogo de software desarrollada en 2012 con JSF y modernizada a Java 17 y Jakarta EE 10. Conserva las plantillas Facelets, las imágenes de los productos y el control de acceso por rol.

La versión académica 1.0.0 se publica en `main`. [Auditoría final](docs/AUDITORIA_FINAL.md)

- **Visitante:** consulta el catálogo activo y filtra por nombre o clave, marca y categoría. Puede limpiar los filtros y paginar de 5, 10 o 20 artículos.
- **Cliente:** inicia y cierra sesión y consulta el catálogo con sus controles de selección. El registro de una cuenta de cliente está disponible en la ruta directa `faces/registrarCliente.xhtml`.
- **Administrador:** da de alta, modifica y aplica bajas lógicas de artículos. Una baja retira el artículo del catálogo y conserva su fila en PostgreSQL.

La aplicación se despliega como un WAR en GlassFish. Facelets presenta las vistas, los beans CDI gestionan el estado y los permisos, y JDBC accede a PostgreSQL mediante sentencias parametrizadas. [Arquitectura y modelo de datos](docs/ARQUITECTURA.md)

## Información académica y autoría

| Dato | Información |
|---|---|
| Proyecto | Modernización de SOFT W-LEARN |
| Estudiante y responsable de la modernización | Abraham Castro Flores |
| Universidad | Universidad Veracruzana |
| Facultad | Facultad de Negocios y Tecnologías |
| Carrera | Ingeniería de Software |
| Experiencia educativa | Desarrollo de Sistemas Web |
| Docente | Oscar Pulido Prieto |
| Fecha de entrega | 16/12/2026 |

Los créditos y las fuentes del proyecto original de 2012 se conservan en la rama `legacy/2012`. [Inventario del proyecto original](docs/diagnostico/INVENTARIO_TECNICO.md)

## Tecnologías y requisitos

| Componente | Versión o requisito |
|---|---|
| Java | JDK 17. La compilación verificada usa Amazon Corretto 17. |
| Compilación | Maven 3.8.7 en el entorno verificado. El POM usa `release=17`. |
| Servidor | Eclipse GlassFish 7.1.1, Jakarta EE 10, Faces 4.0, CDI 4.0, Servlet 6.0 y Jakarta Tags 3.0. |
| Persistencia | PostgreSQL 16 y pgJDBC 42.7.15. |
| Herramientas locales | Bash, Git, Docker, OpenSSL, `unzip` y `curl`. |

GlassFish 7.1.1 admite Java 17 y proporciona las APIs de Jakarta EE 10 que usa el WAR. GlassFish 8 exige Java 21 como mínimo. [Requisitos de GlassFish 7.1.1](https://glassfish.org/docs/7.1.1/release-notes.html) · [Requisitos de GlassFish 8](https://glassfish.org/docs/latest/release-notes.html)

| Servicio | Dirección local |
|---|---|
| SOFT W-LEARN | `http://localhost:8082/ProyectoFinal/` |
| Consola de GlassFish | `http://localhost:4848/` |
| PostgreSQL | `127.0.0.1:5433` en el host, `5432` dentro del contenedor. Base `tiendasw`. |

## Instalación desde cero

### 1. Descargar y compilar

Ajusta `JAVA_HOME` al JDK 17 instalado. Usa el ZIP de **Eclipse GlassFish 7.1.1 Jakarta EE Platform** y ajusta su ruta si lo descargaste en otro directorio. [Descargas de GlassFish 7](https://glassfish.org/download_gf7.html)

```bash
git clone --branch main https://github.com/TooVerletzt/ProyectoFinal.git
cd ProyectoFinal

export JAVA_HOME=/ruta/al/jdk-17
export PATH="$JAVA_HOME/bin:$PATH"
java -version
mvn -version
mvn clean package

mkdir -p "$HOME/opt"
unzip "$HOME/Descargas/glassfish-7.1.1.zip" -d "$HOME/opt"
export GLASSFISH_HOME="$HOME/opt/glassfish7"
```

Maven genera `target/proyecto-final.war`. GlassFish proporciona la API Jakarta del POM mediante el alcance `provided`. [Configuración de Maven](pom.xml)

### 2. Crear el archivo privado de configuración

Este bloque crea el archivo una sola vez fuera del repositorio y genera dos contraseñas distintas. Si ya existe, usa sus valores locales. Carga únicamente archivos que controles y conserva sus permisos en `0600`.

```bash
install -d -m 700 "$HOME/.config/proyectofinal"
(
    set -e
    umask 077
    set -o noclobber
    app_password=$(openssl rand -hex 24)
    postgres_password=$(openssl rand -hex 24)
    printf 'SOFTW_DB_URL=jdbc:postgresql://127.0.0.1:5433/tiendasw\nSOFTW_DB_USER=usrtiendasw\nSOFTW_DB_PASSWORD=%s\nPOSTGRES_PASSWORD=%s\n' \
        "$app_password" "$postgres_password" > "$HOME/.config/proyectofinal/database.env"
)
```

| Variable | Uso |
|---|---|
| `SOFTW_DB_URL` | URL JDBC de la aplicación. |
| `SOFTW_DB_USER` | Rol de la aplicación que crea `creacion.sql`. |
| `SOFTW_DB_PASSWORD` | Contraseña del rol de aplicación. La leen el esquema y GlassFish. |
| `POSTGRES_PASSWORD` | Contraseña de inicialización del rol administrador de PostgreSQL en Docker. |

### 3. Inicializar PostgreSQL

Ejecuta la carga inicial con un contenedor y un volumen nuevos. Para volver a usar una instalación existente, inicia su contenedor con `docker start proyectofinal-db` y utiliza el esquema y los datos ya cargados.

```bash
(
    set -e
    set -a
    . "$HOME/.config/proyectofinal/database.env"
    set +a

    docker run -d --name proyectofinal-db \
        --env POSTGRES_PASSWORD --env POSTGRES_DB=tiendasw \
        --publish 127.0.0.1:5433:5432 \
        --volume proyectofinal-pgdata:/var/lib/postgresql/data \
        postgres:16

    for intento in {1..60}; do
        if docker exec proyectofinal-db pg_isready -q -h 127.0.0.1 -U postgres -d tiendasw; then
            break
        fi
        sleep 1
    done
    docker exec proyectofinal-db pg_isready -h 127.0.0.1 -U postgres -d tiendasw

    docker exec -i --env SOFTW_DB_PASSWORD proyectofinal-db \
        psql -X -v ON_ERROR_STOP=1 -U postgres -d tiendasw < database/creacion.sql
    docker exec -i proyectofinal-db \
        psql -X -v ON_ERROR_STOP=1 -U postgres -d tiendasw < database/llenado.sql
)
```

El primer script crea las tablas, las llaves foráneas y los permisos. El segundo carga los cuatro artículos y las cuentas de demostración. [Esquema](database/creacion.sql) · [Datos iniciales](database/llenado.sql)

### 4. Crear el dominio, iniciar GlassFish y desplegar

Crea `proyectofinal` una sola vez y configura la contraseña administrativa de GlassFish cuando `asadmin` la solicite. Para el siguiente inicio de un dominio existente, comienza por el bloque que carga las variables y ejecuta `start-domain`.

```bash
"$GLASSFISH_HOME/bin/asadmin" --user admin create-domain \
    --adminport 4848 --instanceport 8082 proyectofinal

(
    set -e
    set -a
    . "$HOME/.config/proyectofinal/database.env"
    set +a
    unset POSTGRES_PASSWORD
    "$GLASSFISH_HOME/bin/asadmin" start-domain proyectofinal
)

"$GLASSFISH_HOME/bin/asadmin" --host localhost --port 4848 --user admin deploy \
    --name proyectofinal --contextroot ProyectoFinal target/proyecto-final.war
"$GLASSFISH_HOME/bin/asadmin" --host localhost --port 4848 --user admin list-applications --long
curl --fail --silent --show-error --output /dev/null \
    --write-out 'HTTP %{http_code}\n' http://localhost:8082/ProyectoFinal/
```

Para actualizar el WAR de un despliegue existente, añade `--force=true` a `deploy`. Los cambios de variables requieren detener el dominio con `asadmin stop-domain proyectofinal` y volver a iniciarlo desde el bloque que carga la configuración. [Guía de administración de GlassFish](https://glassfish.org/docs/7.1.1/administration-guide.html)

### Cuentas exclusivamente de demostración

Estas cuentas pertenecen al formulario **Login** de SOFT W-LEARN y solo deben usarse con la carga inicial en un entorno local aislado.

| Rol | Usuario | Contraseña de demostración |
|---|---|---|
| Administrador de la aplicación | `admin` | `123456` |
| Cliente | `opp026` | `123456` |

La cuenta de la consola de GlassFish utiliza la contraseña que se definió al crear el dominio. GlassFish usa una credencial JDBC independiente de la del PostgreSQL heredado. La aplicación conserva las contraseñas de usuario sin hashes adaptativos y su migración queda pendiente. [Carga de demostración](database/llenado.sql) · [Estado de seguridad](docs/MIGRACION.md#limitación-pendiente)

## Pruebas

```bash
mvn clean test
./scripts/pruebas-integracion.sh
```

El primer comando ejecuta Surefire. El script prepara PostgreSQL 16 temporal, ejecuta `mvn -Pintegracion clean verify` y elimina su contenedor. El informe JaCoCo queda en `target/site/jacoco/index.html`. La auditoría de 1.0.0 registró **55 unitarias y 34 de integración aprobadas**. [Procedimiento y evidencias](docs/PRUEBAS.md) · [Resultados de 1.0.0](docs/AUDITORIA_FINAL.md#pruebas-y-cobertura)

## Errores comunes

| Síntoma | Qué comprobar |
|---|---|
| Maven usa otro Java o rechaza `release 17` | Ejecuta `mvn -version` y apunta `JAVA_HOME` al JDK 17. Si GlassFish usa otro JDK, revisa `AS_JAVA` en `$GLASSFISH_HOME/glassfish/config/asenv.conf`. |
| El catálogo no carga o falla el login | Comprueba que `proyectofinal-db` acepta conexiones, que la URL usa el puerto del host y que GlassFish arrancó con las tres variables `SOFTW_DB_*`. Revisa el archivo `logs/server.log` del dominio. |
| PostgreSQL indica que una tabla o el rol ya existen | La carga es inicial. Usa los datos existentes o prepara un contenedor y un volumen nuevos para repetirla. |
| Un puerto está ocupado | Comprueba los servicios que usan 8082, 4848 o 5433. Si eliges puertos alternativos, ajusta el dominio, la URL JDBC o el parámetro `--port`, según corresponda. |
| El navegador recibe HTTP 404 | Confirma que `list-applications --long` muestra `proyectofinal` habilitada y abre el contexto `/ProyectoFinal/` con esa capitalización. |
| El cliente recibe HTTP 403 en edición | La ruta administrativa requiere una sesión de administrador. |

[Changelog](CHANGELOG.md) · [Arquitectura](docs/ARQUITECTURA.md) · [Migración](docs/MIGRACION.md) · [Pruebas](docs/PRUEBAS.md) · [Entregables](docs/ENTREGABLES.md)
