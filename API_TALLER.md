# API TallerPro

API REST para el taller mecánico **TallerPro**. Todas las respuestas son JSON
(`application/json; charset=UTF-8`) y usan codificación UTF-8.

## URL base

```text
http://localhost:8080/ApiTaller/api
```

Ejemplo de comprobación:

```http
GET http://localhost:8080/ApiTaller/api/salud
```

```json
{"status":"ok"}
```

## Encabezados

Para enviar JSON:

```http
Content-Type: application/json
Accept: application/json
```

## Formato de fechas

Todas las fechas usan exactamente:

```text
yyyy-MM-dd'T'HH:mm:ss
```

Ejemplo:

```text
2026-12-01T12:00:00
```

No incluyen zona horaria ni milisegundos. En Swift se pueden interpretar con:

```swift
let formatter = DateFormatter()
formatter.locale = Locale(identifier: "en_US_POSIX")
formatter.timeZone = TimeZone.current
formatter.dateFormat = "yyyy-MM-dd'T'HH:mm:ss"
```

La API no expone zonas horarias: las fechas representan la hora local
configurada en el servidor MySQL. Enviar una fecha vacía (`""`) equivale a
`null` al deserializar.

## Códigos HTTP

| Código | Significado |
|--------|-------------|
| 200 | OK |
| 201 | Recurso creado |
| 400 | JSON inválido o datos que no cumplen las validaciones |
| 404 | Recurso no encontrado |
| 409 | Conflicto de integridad o stock insuficiente |
| 500 | Error interno del servidor |

Los errores siempre tienen este formato:

```json
{"result":"Mensaje descriptivo del error."}
```

## CORS

La API acepta peticiones desde cualquier origen. Responde a `OPTIONS` con `200`
y agrega:

```http
Access-Control-Allow-Origin: *
Access-Control-Allow-Methods: GET, POST, PUT, PATCH, DELETE, OPTIONS
Access-Control-Allow-Headers: Content-Type, Authorization
```

## Resumen de endpoints

| Método | Ruta | Códigos |
|--------|------|---------|
| GET | `/salud` | 200, 500 |
| GET | `/clientes` | 200, 500 |
| GET | `/clientes/{id}` | 200, 400, 404, 500 |
| POST | `/clientes` | 201, 400, 500 |
| PUT | `/clientes/{id}` | 200, 400, 404, 500 |
| DELETE | `/clientes/{id}` | 200, 400, 404, 500 |
| GET | `/proveedores` | 200, 500 |
| GET | `/proveedores/{id}` | 200, 400, 404, 500 |
| POST | `/proveedores` | 201, 400, 500 |
| PUT | `/proveedores/{id}` | 200, 400, 404, 500 |
| DELETE | `/proveedores/{id}` | 200, 400, 404, 500 |
| GET | `/servicios` | 200, 500 |
| GET | `/servicios/{id}` | 200, 400, 404, 500 |
| POST | `/servicios` | 201, 400, 500 |
| PUT | `/servicios/{id}` | 200, 400, 404, 500 |
| DELETE | `/servicios/{id}` | 200, 400, 404, 409, 500 |
| GET | `/vehiculos` | 200, 400, 500 |
| GET | `/vehiculos/{id}` | 200, 400, 404, 500 |
| POST | `/vehiculos` | 201, 400, 404, 500 |
| PUT | `/vehiculos/{id}` | 200, 400, 404, 500 |
| DELETE | `/vehiculos/{id}` | 200, 400, 404, 500 |
| GET | `/refacciones` | 200, 400, 500 |
| GET | `/refacciones/{id}` | 200, 400, 404, 500 |
| POST | `/refacciones` | 201, 400, 404, 500 |
| PUT | `/refacciones/{id}` | 200, 400, 404, 500 |
| DELETE | `/refacciones/{id}` | 200, 400, 404, 409, 500 |
| GET | `/ordenes` | 200, 400, 500 |
| GET | `/ordenes/{id}` | 200, 400, 404, 500 |
| POST | `/ordenes` | 201, 400, 404, 409, 500 |
| PUT | `/ordenes/{id}` | 200, 400, 404, 500 |
| PATCH | `/ordenes/{id}/estado` | 200, 400, 404, 500 |
| DELETE | `/ordenes/{id}` | 200, 400, 404, 500 |

---

# Clientes

## GET `/clientes`

Lista todos los clientes. El parámetro `buscar` es opcional y filtra por nombre
o teléfono.

```http
GET /clientes
GET /clientes?buscar=Fabricio
```

Respuesta `200`:

```json
[
  {
    "idCliente": 1,
    "nombre": "Fabricio Cárdenas",
    "telefono": "4771234567",
    "correo": "fab@ejemplo.com",
    "direccion": "León, Gto",
    "fechaRegistro": "2026-11-24T10:15:00"
  }
]
```

## GET `/clientes/{id}`

```http
GET /clientes/1
```

Respuesta `200`: un objeto `Cliente`. Si no existe: `404`.

## POST `/clientes`

`fechaRegistro` es opcional. Si se omite, se envía vacía o se envía `null`, el
servidor usa `NOW()`.

```json
{
  "nombre": "María López",
  "telefono": "4771112233",
  "correo": "maria@ejemplo.com",
  "direccion": "Silao, Gto",
  "fechaRegistro": ""
}
```

Respuesta `201`: el cliente creado, incluyendo `idCliente` y `fechaRegistro`.

Errores: `400` por campos obligatorios o longitudes inválidas.

## PUT `/clientes/{id}`

Actualiza el cliente completo.

```json
{
  "nombre": "María López",
  "telefono": "4771112299",
  "correo": "maria.nueva@ejemplo.com",
  "direccion": "León, Gto",
  "fechaRegistro": "2026-11-24T10:15:00"
}
```

Si `fechaRegistro` se omite, se envía vacía o es `null`, se conserva la fecha
actual. Respuesta `200` con el cliente actualizado; `404` si no existe.

## DELETE `/clientes/{id}`

Respuesta `200`:

```json
{"result":"Cliente eliminado."}
```

`404` si no existe. El esquema elimina en cascada sus vehículos y órdenes.

---

# Proveedores

## GET `/proveedores`

Respuesta `200`:

```json
[
  {
    "idProveedor": 1,
    "nombre": "AutoPartes Bajío",
    "representante": "Carlos Ruiz",
    "telefono": "4775551122",
    "correo": "ventas@autopartes.com",
    "direccion": "Blvd Campestre"
  }
]
```

## GET `/proveedores/{id}`

Respuesta `200` con el proveedor o `404`.

## POST `/proveedores`

`nombre` y `telefono` son obligatorios.

```json
{
  "nombre": "Refacciones del Centro",
  "representante": "Laura Méndez",
  "telefono": "4772223344",
  "correo": "laura@refacciones.com",
  "direccion": "Centro, León"
}
```

Respuesta `201` con el proveedor creado.

## PUT `/proveedores/{id}`

Reemplaza los datos del proveedor y responde `200` con el objeto actualizado.
`404` si no existe.

```json
{
  "nombre": "Refacciones del Centro",
  "representante": "Laura Méndez",
  "telefono": "4772223399",
  "correo": "contacto@refacciones.com",
  "direccion": "León, Gto"
}
```

## DELETE `/proveedores/{id}`

Respuesta `200`:

```json
{"result":"Proveedor eliminado."}
```

Al eliminarlo, sus refacciones conservan `idProveedor: null` por el
`ON DELETE SET NULL` del esquema.

---

# Servicios

## GET `/servicios`

Respuesta `200`:

```json
[
  {
    "idServicio": 1,
    "nombre": "Afinación Mayor",
    "descripcion": "Cambio de bujías, filtros y aceite",
    "precioBase": 1500.00,
    "horasEstimadas": 3.50
  }
]
```

## GET `/servicios/{id}`

Respuesta `200` con el servicio o `404`.

## POST `/servicios`

`nombre` y `precioBase` son obligatorios. `precioBase` debe ser mayor que 0.
`horasEstimadas`, si se envía, también debe ser mayor que 0.

```json
{
  "nombre": "Alineación y Balanceo",
  "descripcion": "Alineación de las cuatro ruedas",
  "precioBase": 450.00,
  "horasEstimadas": 1.00
}
```

Respuesta `201` con el servicio creado.

## PUT `/servicios/{id}`

Reemplaza los datos y responde `200`; `404` si no existe.

```json
{
  "nombre": "Alineación y Balanceo",
  "descripcion": "Alineación y balanceo de las cuatro ruedas",
  "precioBase": 500.00,
  "horasEstimadas": 1.25
}
```

## DELETE `/servicios/{id}`

Respuesta `200`:

```json
{"result":"Servicio eliminado."}
```

Si el servicio está usado en una orden, responde `409` y no elimina nada.

---

# Vehículos

## GET `/vehiculos`

Lista todos. El filtro `idCliente` es opcional.

```http
GET /vehiculos
GET /vehiculos?idCliente=1
```

Respuesta `200`:

```json
[
  {
    "idVehiculo": 1,
    "idCliente": 1,
    "marca": "Honda",
    "modelo": "Civic",
    "anio": 2020,
    "placas": "GTO-123-A",
    "vin": null,
    "kilometraje": 45000
  }
]
```

## GET `/vehiculos/{id}`

Respuesta `200` con el vehículo o `404`.

## POST `/vehiculos`

`idCliente`, `marca`, `modelo`, `anio` y `placas` son obligatorios. El cliente
debe existir. `anio` debe estar entre 1950 y el año actual + 1.

```json
{
  "idCliente": 1,
  "marca": "Nissan",
  "modelo": "Versa",
  "anio": 2022,
  "placas": "GTO-555-C",
  "vin": "3N1CN7AP5NL000001",
  "kilometraje": 23000
}
```

Respuesta `201` con el vehículo creado. `404` si el cliente no existe.

## PUT `/vehiculos/{id}`

Reemplaza los datos y responde `200`; `404` si el vehículo o el cliente no
existen.

## DELETE `/vehiculos/{id}`

Respuesta `200`:

```json
{"result":"Vehículo eliminado."}
```

El esquema elimina en cascada sus órdenes.

---

# Refacciones

## GET `/refacciones`

Sin parámetros, devuelve únicamente las refacciones con `stock <= 5`. Con los
datos de prueba (stock 10 y 20), la lista puede ser vacía.

```http
GET /refacciones
GET /refacciones?stockBajo=20
```

Respuesta `200` para `GET /refacciones?stockBajo=20`:

```json
[
  {
    "idRefaccion": 1,
    "idProveedor": 1,
    "codigo": "BAL-001",
    "nombre": "Balatas Cerámicas Delanteras",
    "precioCosto": 400.00,
    "precioVenta": 650.00,
    "stock": 10
  }
]
```

## GET `/refacciones/{id}`

Respuesta `200` con la refacción o `404`.

## POST `/refacciones`

`codigo`, `nombre`, `precioVenta` y `stock` son obligatorios. `precioVenta` debe
ser mayor que 0; `stock` debe ser mayor o igual a 0. `idProveedor` es opcional,
pero si se envía debe existir.

```json
{
  "idProveedor": 1,
  "codigo": "FIL-001",
  "nombre": "Filtro de aceite",
  "precioCosto": 80.00,
  "precioVenta": 140.00,
  "stock": 25
}
```

Respuesta `201` con la refacción creada. `404` si el proveedor no existe.

## PUT `/refacciones/{id}`

Reemplaza los datos y responde `200`; `404` si la refacción o el proveedor no
existen.

## DELETE `/refacciones/{id}`

Respuesta `200`:

```json
{"result":"Refacción eliminada."}
```

Si la refacción está usada en una orden, responde `409`.

---

# Órdenes de trabajo

## GET `/ordenes`

Lista las órdenes como tarjetas resumidas, ordenadas por `fechaIngreso`
descendente. Los filtros son opcionales y se pueden combinar.

```http
GET /ordenes
GET /ordenes?estado=En%20Proceso
GET /ordenes?idVehiculo=1
GET /ordenes?estado=Listo&idVehiculo=1
```

Respuesta `200`:

```json
[
  {
    "idOrden": 1,
    "folio": "ORD-001",
    "fechaIngreso": "2026-11-24T10:30:00",
    "estado": "En Proceso",
    "total": 2494.00,
    "marca": "Honda",
    "modelo": "Civic",
    "placas": "GTO-123-A",
    "nombreCliente": "Fabricio Cárdenas"
  }
]
```

Estados usados por la aplicación: `Recibido`, `En Proceso`, `Listo`,
`Entregado`.

## GET `/ordenes/{id}`

Devuelve el detalle completo. `404` si no existe.

```json
{
  "orden": {
    "idOrden": 1,
    "idVehiculo": 1,
    "folio": "ORD-001",
    "fechaIngreso": "2026-11-24T10:30:00",
    "fechaSalidaEstimada": null,
    "fechaSalidaReal": null,
    "estado": "En Proceso",
    "subtotal": 2150.00,
    "total": 2494.00,
    "observaciones": null
  },
  "vehiculo": {
    "idVehiculo": 1,
    "idCliente": 1,
    "marca": "Honda",
    "modelo": "Civic",
    "anio": 2020,
    "placas": "GTO-123-A",
    "vin": null,
    "kilometraje": 45000
  },
  "cliente": {
    "idCliente": 1,
    "nombre": "Fabricio Cárdenas",
    "telefono": "4771234567",
    "correo": "fab@ejemplo.com",
    "direccion": "León, Gto",
    "fechaRegistro": "2026-11-24T10:10:00"
  },
  "servicios": [
    {
      "idOrdenServicio": 1,
      "idOrden": 1,
      "idServicio": 2,
      "precioAplicado": 800.00,
      "nombreServicio": "Cambio de Balatas"
    }
  ],
  "refacciones": [
    {
      "idOrdenRefaccion": 1,
      "idOrden": 1,
      "idRefaccion": 1,
      "cantidad": 1,
      "precioUnitario": 650.00,
      "nombreRefaccion": "Balatas Cerámicas Delanteras"
    }
  ]
}
```

## POST `/ordenes`

Crea la orden y sus detalles en una sola transacción. El cliente **no envía**
folio, estado, precios, subtotal ni total: el servidor los calcula.

```json
{
  "idVehiculo": 1,
  "fechaSalidaEstimada": "2026-12-01T12:00:00",
  "observaciones": "Revisar frenos delanteros",
  "servicios": [
    {"idServicio": 1}
  ],
  "refacciones": [
    {"idRefaccion": 1, "cantidad": 1}
  ]
}
```

Reglas del servidor:

- Genera el folio `ORD-001`, `ORD-002`, etc., único.
- Estado inicial: `Recibido`.
- `fechaIngreso`: `NOW()`.
- `precioAplicado`: `precio_base` actual del servicio.
- `precioUnitario`: `precio_venta` actual de la refacción.
- `subtotal`: suma de servicios + suma de `cantidad * precioUnitario`.
- `total`: `subtotal * 1.16`, con IVA del 16 %, redondeado a 2 decimales.
- Descuenta el stock de cada refacción dentro de la misma transacción.
- Si una refacción se repite, las cantidades se agrupan y se valida el stock
  total solicitado.
- Se permite una orden sin servicios ni refacciones; en ese caso los totales
  quedan en `0.00`.

Con los datos del ejemplo: servicio 1 = `1500.00`, refacción 1 = `650.00`,
subtotal `2150.00`, total `2494.00`.

Respuesta `201`: un objeto con la misma estructura del detalle completo de
`GET /ordenes/{id}`.

Errores:

- `400`: datos faltantes, cantidades inválidas o JSON mal formado.
- `404`: no existe el vehículo, un servicio o una refacción.
- `409`: stock insuficiente; la transacción se revierte por completo.

## PUT `/ordenes/{id}`

Actualiza únicamente la fecha estimada de salida y las observaciones.

```json
{
  "fechaSalidaEstimada": "2026-12-03T17:30:00",
  "observaciones": "Cliente autorizó cambio adicional"
}
```

Respuesta `200` con el detalle completo actualizado. `404` si no existe.

## PATCH `/ordenes/{id}/estado`

```json
{"estado":"En Proceso"}
```

Estados válidos:

- `Recibido`
- `En Proceso`
- `Listo`
- `Entregado`

Al cambiar a `Entregado`, el servidor guarda `fechaSalidaReal = NOW()`.
Respuesta `200` con el detalle completo. Estado inválido: `400`.

## DELETE `/ordenes/{id}`

Elimina la orden, sus detalles y devuelve al inventario las cantidades de
refacciones usadas, todo en una transacción.

Respuesta `200`:

```json
{"result":"Orden eliminada y stock restaurado."}
```

`404` si no existe.

---

# Notas para la app SwiftUI

- Usar `URLSession` con `Content-Type: application/json`.
- Los importes son números JSON (`Double` o `Decimal`), no cadenas.
- Las fechas son cadenas con el formato indicado, sin zona horaria.
- Gson está configurado para incluir también los campos `null`, así que se
  puede usar `Optional` o `String?`/`Date?` en Swift.
- Las listas de órdenes usan los campos planos `marca`, `modelo`, `placas` y
  `nombreCliente`, ideales para una tarjeta.
- El detalle de una orden está agrupado en `orden`, `vehiculo`, `cliente`,
  `servicios` y `refacciones`.
