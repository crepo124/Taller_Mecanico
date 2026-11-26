# Despliegue en Render

La API se despliega como un contenedor Docker con Tomcat 11 y el WAR en la raíz,
así que queda disponible en:

```text
https://<nombre-del-servicio>.onrender.com/api
```

## Base de datos

La API usa una base MySQL 8.0 en Clever Cloud. La configuración se toma de
variables de entorno; no hay credenciales escritas en el código.

> **No ejecutes `Creacion_tablas.sql` contra Clever Cloud.** Ese archivo empieza
> con `DROP DATABASE taller_mecanico`. La base del add-on ya tiene las 8 tablas
> creadas. Si necesitas recrear el esquema, usa una copia sin las sentencias
> `DROP DATABASE`, `CREATE DATABASE` y `USE`.

## Variables de entorno

| Variable | Ejemplo / valor |
|---|---|
| `DB_HOST` | `bgjkzaxgs1gpnfwt4c27-mysql.services.clever-cloud.com` |
| `DB_PORT` | `3306` |
| `DB_NAME` | `bgjkzaxgs1gpnfwt4c27` |
| `DB_USER` | `u64jp5tzs3mssc5f` |
| `DB_PASSWORD` | La contraseña del add-on (secreta) |
| `DB_SSL` | `false` |
| `JAVA_OPTS` | `-Xms64m -Xmx256m -XX:MaxMetaspaceSize=128m -Dfile.encoding=UTF-8 -Duser.timezone=UTC` |

## Opción A: Web Service manual

1. En [Render](https://dashboard.render.com), **New + → Web Service**.
2. Conecta GitHub y selecciona `crepo124/Taller_Mecanico`.
3. Configura:
   - **Name:** `taller-api` (o el que esté disponible).
   - **Region:** `Frankfurt`.
   - **Branch:** `main`.
   - **Language:** `Docker`.
   - **Dockerfile Path:** `./Dockerfile`.
   - **Plan:** `Free`.
   - **Health Check Path:** `/api/salud`.
4. Agrega las variables de entorno de la tabla anterior.
5. **Create Web Service** y espera el despliegue.

## Opción B: Blueprint

El repositorio incluye `render.yaml`. En Render:

1. **New + → Blueprint**.
2. Conecta el repositorio.
3. Render leerá la configuración y pedirá el valor de `DB_PASSWORD`.
4. Aplica los cambios.

## Verificación

```powershell
$API = "https://<nombre-del-servicio>.onrender.com/api"

Invoke-RestMethod "$API/salud"
Invoke-RestMethod "$API/clientes" | Format-Table
Invoke-RestMethod "$API/servicios" | Format-Table
Invoke-RestMethod "$API/refacciones?stockBajo=20" | Format-Table
Invoke-RestMethod "$API/ordenes" | Format-Table
```

Prueba de CORS:

```powershell
curl.exe -i -X OPTIONS "$API/clientes" `
  -H "Origin: http://localhost:3000" `
  -H "Access-Control-Request-Method: POST"
```

## Notas

- El plan Free de Render duerme el servicio tras 15 minutos sin tráfico. La
  primera petición puede tardar 30–60 segundos; abre `/api/salud` antes de una
  demo.
- La contraseña de la base solo debe vivir en las variables de Render. Si se
  comparte por chat o correo, cámbiala en Clever Cloud y actualiza
  `DB_PASSWORD`.
- La API no tiene autenticación. Cualquiera con la URL puede leer y escribir.
- Si Render no puede conectar a MySQL, revisa los logs del servicio y las
  variables. Si el add-on empieza a exigir TLS, cambia `DB_SSL=true`.
- Las órdenes existentes en la base fueron insertadas por SQL y no descontaron
  stock; evita borrarlas con `DELETE /ordenes/{id}`. Las órdenes creadas por la
  API sí se pueden borrar y restauran stock.
