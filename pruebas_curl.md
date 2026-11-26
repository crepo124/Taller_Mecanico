# Pruebas con curl — API TallerPro

Ejemplos para probar la API usando los datos de `inserts_pruebas.sql`.

## Antes de empezar

Base URL:

```text
http://localhost:8080/ApiTaller/api
```

Las variables y las comillas simples para JSON funcionan en **Git Bash** y en
**PowerShell** al usar `curl.exe`. Los comandos están escritos para **Git
Bash** (usan `\` para continuar la línea). En PowerShell, ejecuta cada comando
en una sola línea; si usas `cmd.exe`, escapa las comillas dobles o usa Git Bash.

En PowerShell:

```powershell
$BASE = "http://localhost:8080/ApiTaller/api"
```

En Git Bash:

```bash
BASE="http://localhost:8080/ApiTaller/api"
```

Los ejemplos que crean registros devuelven un `id`. Sustituye `{id}` por el
valor real antes de ejecutar el `PUT` o `DELETE`. No borres los registros 1 y 2
de prueba si quieres conservar los ejemplos originales.

---

## 1. Salud y CORS

```bash
curl.exe -s "$BASE/salud"
```

Respuesta esperada:

```json
{"status":"ok"}
```

Preflight CORS:

```bash
curl.exe -i -X OPTIONS "$BASE/clientes" \
  -H "Origin: http://localhost" \
  -H "Access-Control-Request-Method: POST"
```

Debe responder `200` e incluir las cabeceras `Access-Control-Allow-*`.

---

## 2. Clientes

Listar todos:

```bash
curl.exe -s "$BASE/clientes"
```

Buscar por nombre o teléfono:

```bash
curl.exe -s "$BASE/clientes?buscar=Fabricio"
curl.exe -s "$BASE/clientes?buscar=4779876543"
```

Obtener el cliente 1:

```bash
curl.exe -s "$BASE/clientes/1"
```

Cliente inexistente (`404`):

```bash
curl.exe -i "$BASE/clientes/9999"
```

Crear un cliente con fecha vacía. El servidor debe usar `NOW()`:

```bash
curl.exe -s -X POST "$BASE/clientes" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "María López",
    "telefono": "4771112233",
    "correo": "maria@ejemplo.com",
    "direccion": "Silao, Gto",
    "fechaRegistro": ""
  }'
```

Actualizar el cliente creado:

```bash
curl.exe -s -X PUT "$BASE/clientes/{id}" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "María López",
    "telefono": "4771112299",
    "correo": "maria.nueva@ejemplo.com",
    "direccion": "León, Gto",
    "fechaRegistro": ""
  }'
```

Validación (`400`) por nombre vacío:

```bash
curl.exe -i -X POST "$BASE/clientes" \
  -H "Content-Type: application/json" \
  -d '{"nombre":"","telefono":"4770000000"}'
```

Eliminar el cliente creado:

```bash
curl.exe -s -X DELETE "$BASE/clientes/{id}"
```

---

## 3. Proveedores

```bash
curl.exe -s "$BASE/proveedores"
curl.exe -s "$BASE/proveedores/1"
```

Crear:

```bash
curl.exe -s -X POST "$BASE/proveedores" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Refacciones del Centro",
    "representante": "Laura Méndez",
    "telefono": "4772223344",
    "correo": "laura@refacciones.com",
    "direccion": "Centro, León"
  }'
```

Actualizar:

```bash
curl.exe -s -X PUT "$BASE/proveedores/{id}" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Refacciones del Centro",
    "representante": "Laura Méndez",
    "telefono": "4772223399",
    "correo": "contacto@refacciones.com",
    "direccion": "León, Gto"
  }'
```

Eliminar:

```bash
curl.exe -s -X DELETE "$BASE/proveedores/{id}"
```

---

## 4. Servicios

```bash
curl.exe -s "$BASE/servicios"
curl.exe -s "$BASE/servicios/1"
curl.exe -s "$BASE/servicios/2"
```

Crear:

```bash
curl.exe -s -X POST "$BASE/servicios" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Alineación y Balanceo",
    "descripcion": "Alineación de las cuatro ruedas",
    "precioBase": 450.00,
    "horasEstimadas": 1.00
  }'
```

Actualizar:

```bash
curl.exe -s -X PUT "$BASE/servicios/{id}" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Alineación y Balanceo",
    "descripcion": "Alineación y balanceo de las cuatro ruedas",
    "precioBase": 500.00,
    "horasEstimadas": 1.25
  }'
```

Validación (`400`) por precio no positivo:

```bash
curl.exe -i -X POST "$BASE/servicios" \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Servicio inválido","precioBase":0}'
```

Conflicto (`409`) al borrar un servicio usado por la orden 1:

```bash
curl.exe -i -X DELETE "$BASE/servicios/2"
```

Eliminar el servicio recién creado:

```bash
curl.exe -s -X DELETE "$BASE/servicios/{id}"
```

---

## 5. Vehículos

```bash
curl.exe -s "$BASE/vehiculos"
curl.exe -s "$BASE/vehiculos?idCliente=1"
curl.exe -s "$BASE/vehiculos/1"
curl.exe -s "$BASE/vehiculos/2"
```

Crear un vehículo para el cliente 1:

```bash
curl.exe -s -X POST "$BASE/vehiculos" \
  -H "Content-Type: application/json" \
  -d '{
    "idCliente": 1,
    "marca": "Nissan",
    "modelo": "Versa",
    "anio": 2022,
    "placas": "GTO-555-C",
    "vin": "3N1CN7AP5NL000001",
    "kilometraje": 23000
  }'
```

Actualizar:

```bash
curl.exe -s -X PUT "$BASE/vehiculos/{id}" \
  -H "Content-Type: application/json" \
  -d '{
    "idCliente": 1,
    "marca": "Nissan",
    "modelo": "Versa",
    "anio": 2022,
    "placas": "GTO-555-C",
    "vin": "3N1CN7AP5NL000001",
    "kilometraje": 24500
  }'
```

Validación (`400`) por año fuera de rango:

```bash
curl.exe -i -X POST "$BASE/vehiculos" \
  -H "Content-Type: application/json" \
  -d '{"idCliente":1,"marca":"Nissan","modelo":"Versa","anio":1900,"placas":"X"}'
```

Eliminar:

```bash
curl.exe -s -X DELETE "$BASE/vehiculos/{id}"
```

---

## 6. Refacciones

Por defecto solo devuelve las que tienen `stock <= 5`:

```bash
curl.exe -s "$BASE/refacciones"
```

Para incluir las refacciones de prueba (stock 10 y 20):

```bash
curl.exe -s "$BASE/refacciones?stockBajo=20"
```

Obtener una refacción:

```bash
curl.exe -s "$BASE/refacciones/1"
```

Crear:

```bash
curl.exe -s -X POST "$BASE/refacciones" \
  -H "Content-Type: application/json" \
  -d '{
    "idProveedor": 1,
    "codigo": "FIL-001",
    "nombre": "Filtro de aceite",
    "precioCosto": 80.00,
    "precioVenta": 140.00,
    "stock": 25
  }'
```

Actualizar:

```bash
curl.exe -s -X PUT "$BASE/refacciones/{id}" \
  -H "Content-Type: application/json" \
  -d '{
    "idProveedor": 1,
    "codigo": "FIL-001",
    "nombre": "Filtro de aceite premium",
    "precioCosto": 90.00,
    "precioVenta": 160.00,
    "stock": 30
  }'
```

Validación (`400`) por stock negativo:

```bash
curl.exe -i -X POST "$BASE/refacciones" \
  -H "Content-Type: application/json" \
  -d '{"codigo":"X-1","nombre":"Inválida","precioVenta":100,"stock":-1}'
```

Conflicto (`409`) al borrar una refacción usada por la orden 1:

```bash
curl.exe -i -X DELETE "$BASE/refacciones/1"
```

Eliminar la refacción recién creada:

```bash
curl.exe -s -X DELETE "$BASE/refacciones/{id}"
```

---

## 7. Órdenes de trabajo

Listar todas:

```bash
curl.exe -s "$BASE/ordenes"
```

Filtrar por estado:

```bash
curl.exe -s "$BASE/ordenes?estado=En%20Proceso"
```

Filtrar por vehículo:

```bash
curl.exe -s "$BASE/ordenes?idVehiculo=1"
```

Combinar filtros:

```bash
curl.exe -s "$BASE/ordenes?estado=En%20Proceso&idVehiculo=1"
```

Detalle de la orden 1:

```bash
curl.exe -s "$BASE/ordenes/1"
```

Orden inexistente (`404`):

```bash
curl.exe -i "$BASE/ordenes/9999"
```

Crear una orden usando el vehículo 1, servicio 1 y refacción 1. El servidor
calcula subtotal `2150.00` y total `2494.00`:

```bash
curl.exe -s -X POST "$BASE/ordenes" \
  -H "Content-Type: application/json" \
  -d '{
    "idVehiculo": 1,
    "fechaSalidaEstimada": "2026-12-01T12:00:00",
    "observaciones": "Revisar frenos delanteros",
    "servicios": [
      {"idServicio": 1}
    ],
    "refacciones": [
      {"idRefaccion": 1, "cantidad": 1}
    ]
  }'
```

El stock de la refacción 1 debe bajar de 10 a 9. Compruébalo:

```bash
curl.exe -s "$BASE/refacciones/1"
```

Actualizar fecha estimada y observaciones de la orden creada:

```bash
curl.exe -s -X PUT "$BASE/ordenes/{id}" \
  -H "Content-Type: application/json" \
  -d '{
    "fechaSalidaEstimada": "2026-12-03T17:30:00",
    "observaciones": "Cliente autorizó cambio adicional"
  }'
```

Cambiar estado a `En Proceso`:

```bash
curl.exe -s -X PATCH "$BASE/ordenes/{id}/estado" \
  -H "Content-Type: application/json" \
  -d '{"estado":"En Proceso"}'
```

Cambiar estado a `Listo`:

```bash
curl.exe -s -X PATCH "$BASE/ordenes/{id}/estado" \
  -H "Content-Type: application/json" \
  -d '{"estado":"Listo"}'
```

Cambiar estado a `Entregado` (guarda `fechaSalidaReal`):

```bash
curl.exe -s -X PATCH "$BASE/ordenes/{id}/estado" \
  -H "Content-Type: application/json" \
  -d '{"estado":"Entregado"}'
```

Estado inválido (`400`):

```bash
curl.exe -i -X PATCH "$BASE/ordenes/1/estado" \
  -H "Content-Type: application/json" \
  -d '{"estado":"Cancelado"}'
```

Vehículo inexistente (`404`):

```bash
curl.exe -i -X POST "$BASE/ordenes" \
  -H "Content-Type: application/json" \
  -d '{"idVehiculo":9999,"servicios":[],"refacciones":[]}'
```

Stock insuficiente (`409`). No debe crear la orden ni descontar nada:

```bash
curl.exe -i -X POST "$BASE/ordenes" \
  -H "Content-Type: application/json" \
  -d '{
    "idVehiculo": 1,
    "servicios": [{"idServicio": 1}],
    "refacciones": [{"idRefaccion": 1, "cantidad": 99999}]
  }'
```

Eliminar la orden creada. Debe devolver el stock de la refacción 1 de 9 a 10:

```bash
curl.exe -s -X DELETE "$BASE/ordenes/{id}"
```

Comprobación:

```bash
curl.exe -s "$BASE/refacciones/1"
```

---

## 8. Errores generales

Ruta inexistente (`404` en JSON):

```bash
curl.exe -i "$BASE/no-existe"
```

JSON mal formado (`400`):

```bash
curl.exe -i -X POST "$BASE/clientes" \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Sin cerrar"'
```

Método no permitido (`405`):

```bash
curl.exe -i -X PATCH "$BASE/clientes/1" \
  -H "Content-Type: application/json" \
  -d '{}'
```
