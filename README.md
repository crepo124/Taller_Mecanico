# TallerPro API

API REST para la gestión de un taller mecánico: clientes, proveedores,
servicios, vehículos, refacciones y órdenes de trabajo.

## Stack

- Java 21
- Jakarta EE 11 / Jersey 4
- Tomcat 11
- MySQL 8.0
- Gson

## Endpoints

La documentación completa está en [API_TALLER.md](API_TALLER.md) y los ejemplos
de prueba en [pruebas_curl.md](pruebas_curl.md).

URL local:

```text
http://localhost:8080/ApiTaller/api
```

URL en Render:

```text
https://<nombre-del-servicio>.onrender.com/api
```

## Compilar localmente

El proyecto incluye los JAR de runtime en `lib/`.

```powershell
$classpath = "lib/*;C:\apache-tomcat-11.0.27\lib\servlet-api.jar"
$out = "build\classes"
New-Item -ItemType Directory -Force $out | Out-Null
$files = Get-ChildItem -Recurse -Filter *.java src\java | ForEach-Object FullName
javac --release 21 -encoding UTF-8 -cp $classpath -d $out $files
```

## Docker

```bash
docker build -t taller-api .
docker run --rm -p 8080:8080 \
  -e DB_HOST=... \
  -e DB_PORT=3306 \
  -e DB_NAME=... \
  -e DB_USER=... \
  -e DB_PASSWORD=... \
  -e DB_SSL=false \
  taller-api
```

## Despliegue

Ver [DEPLOY.md](DEPLOY.md).
