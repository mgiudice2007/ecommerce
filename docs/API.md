# API - Ecommerce de Pasajes de Avión

Base URL: `http://localhost:8080`

Autenticación por **JWT** (`Authorization: Bearer <token>`), stateless. El token se obtiene
en `POST /api/auth/login` y expira a las 24hs. No hay cookies de sesión ni estado en el servidor.

## Modelo: una aerolínea con un único vendedor

La aerolínea tiene **un único vendedor: el administrador**. Solo los usuarios con rol `ADMIN`
publican, modifican, cambian de estado y dan de baja vuelos, y manejan sus cupos, descuentos y
fotos. Los pasajeros se registran como `COMPRADOR`. Un mismo vuelo se vende en varias clases al
mismo tiempo, cada una con su propio stock y precio (`Disponibilidad`).

Roles (`Rol`): `COMPRADOR`, `ADMIN` (el rol `VENDEDOR` sigue existiendo en el enum, pero no tiene
permisos para manejar vuelos).

## Usuarios de prueba (seed inicial, solo si la base está vacía al arrancar)

| username | password | rol |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `comprador` | `comprador123` | COMPRADOR |

Catálogo semilla: 19 aeropuertos (10 de Argentina y destinos de América y Europa), 3 categorías
(Cabotaje, Regional, Internacional), 3 clases (Economica, Ejecutiva, Primera) y **102 vuelos de
demostración** publicados por el `admin`: 17 rutas desde Buenos Aires con 3 vuelos de ida y 3 de
vuelta cada una (números pares para la ida y la siguiente impar para la vuelta, por ejemplo BC1402 y
BC1403), con precios en pesos, clases, algunos descuentos vigentes y una foto cada uno (las imágenes están en `src/main/resources/fotos-ejemplo`). El seeder agrega lo que
falte cada vez que arranca: los aeropuertos por código IATA y los vuelos por número de vuelo, así
también funciona sobre una base que ya tenía datos. Un vuelo dado de baja no se vuelve a crear.
Como las fechas de la demo son relativas al día en que se cargaron, cada vez que arranca también
reprograma los vuelos de la demo que ya salieron (a la misma fecha relativa a hoy) y extiende las
promociones de la demo que vencieron. Los vuelos eliminados por el admin no se tocan.

## Auth — `/api/auth`

### POST `/api/auth/registro` (público)
Registro de pasajeros: crea siempre un `COMPRADOR`. El campo `rol` es opcional; si se manda
`VENDEDOR` o `ADMIN` devuelve `400` (los administradores se crean con el endpoint de abajo).
```json
{
  "username": "mile",
  "mail": "mile@test.com",
  "password": "123456",
  "nombre": "Milena",
  "apellido": "Giudice",
  "rol": "COMPRADOR"
}
```

### POST `/api/auth/registro/administrador` (requiere token con rol ADMIN)
Mismo body, pero fuerza `rol=ADMIN` del lado del servidor sin importar lo que mandes.

### POST `/api/auth/login` (público)
```json
{ "username": "comprador", "password": "comprador123" }
```
Devuelve solo `{ "token": "..." }`. El `id`, `username` y `rol` viajan dentro del JWT; el resto
de los datos del usuario se piden con `GET /api/auth/me`.

### POST `/api/auth/logout`
Requiere token. Invalida ese token (después de cerrar sesión ya no sirve aunque no haya vencido) y
devuelve `200` con `{ "mensaje": "Sesion cerrada correctamente" }`.

### GET `/api/auth/me`
Requiere token.

### PUT `/api/auth/me` (requiere token)
Completar/editar el perfil — el registro solo pide usuario/mail/contraseña/nombre/apellido;
estos datos se completan después, antes de volar.
```json
{
  "nombre": "Milena",
  "apellido": "Giudice",
  "dni": "30111222",
  "fechaNacimiento": "1995-05-20",
  "telefono": "1122334455"
}
```
`dni` es único entre cuentas — si ya lo usa otro usuario, `400`. `dni` y `fechaNacimiento` son
opcionales (podés mandar `dni: ""` si no lo tenés a mano todavía).

## Usuarios — `/api/usuarios` (solo ADMIN)

Administración de cuentas y asignación de permisos (roles).

- `GET /api/usuarios` — lista todas las cuentas ordenadas por username: `id`, `username`, `mail`,
  `nombre`, `apellido`, `rol`, `fechaRegistro` (sin datos de pasajero ni contraseña).
- `PUT /api/usuarios/{id}/rol` — cambia el rol de una cuenta:
  ```json
  { "rol": "ADMIN" }
  ```
  Acepta `COMPRADOR`, `VENDEDOR` o `ADMIN`. El cambio rige enseguida (el rol se lee de la base en
  cada request, no del token). Un admin no puede cambiar su propio rol → `400`. Con otro rol → `403`.

## Catálogo — público, sin token

- `GET /api/categorias`
- `GET /api/aeropuertos` — la clave es el código IATA (3 letras), no un id numérico
- `GET /api/clases`

## Vuelos — `/api/vuelos`

- `GET /api/vuelos` — público, filtros opcionales combinables: `origen`, `destino`,
  `categoriaId`, `claseId`, `precioMin`, `precioMax`, `fechaDesde`, `fechaHasta` (días de salida,
  formato `2026-10-20`, ambos incluidos), `vendedorId`, más `page`/`size` para
  paginar (como máximo 100 por página; sin `size` se devuelven 100) (respuesta
  `PaginaResponse<VueloResponse>`: `content`, `number`, `size`,
  `totalElements`, `totalPages`). **No lista los vuelos que ya salieron** (`fechaSalida` pasada)
  ni los eliminados. Si la página viene vacía, la respuesta suma un campo `mensaje` (por ejemplo
  `"No hay vuelos que coincidan con los filtros indicados"`); si hay resultados, el campo no aparece.
- `GET /api/vuelos/{id}` — público, incluye `disponibilidades[]` y `hayStock`. Responde también
  por vuelos que ya salieron (las compras viejas los necesitan para mostrar sus datos). Un vuelo
  eliminado da `404`.
- `GET /api/vuelos/resumen` — solo `ADMIN`: los totales del panel (vuelos, asientos vendidos y cargados).
- `POST /api/vuelos` — requiere token con rol `ADMIN`. El vuelo nace **sin
  asientos** — el cupo se carga aparte con `Disponibilidad`.
  ```json
  {
    "numeroVuelo": "AR1500",
    "descripcion": "Buenos Aires a Madrid, directo",
    "categoriaId": 1,
    "origenIata": "EZE",
    "destinoIata": "MAD",
    "fechaSalida": "2026-12-15T10:00:00",
    "fechaLlegada": "2026-12-15T22:30:00",
    "precio": 1200.0
  }
  ```
  `precioConDescuento` en la respuesta ya no viene de un campo fijo en el vuelo: se calcula
  solo, buscando si hay un `Descuento` vigente hoy (ver más abajo). Sin descuento vigente,
  `precioConDescuento` = `precio`.
- `PUT /api/vuelos/{id}` — solo un `ADMIN` puede modificarlo; con un token de comprador devuelve `403`.
- `PATCH /api/vuelos/{id}/estado` — cambia el estado del vuelo sin tocar el resto de sus datos
  (ni la descripción). Solo un `ADMIN`; con un token de comprador devuelve `403`.
  ```json
  { "estado": "DEMORADO" }
  ```
  Estados válidos: `ACTIVO`, `DEMORADO`, `PAUSADO`, `CANCELADO`, `ELIMINADO`. Un vuelo
  `DEMORADO` sigue listado y se puede comprar; `PAUSADO` y `CANCELADO` no se pueden comprar.
  `ELIMINADO` es la **baja lógica**: no borra la fila (así no rompe las órdenes que ya lo
  referencian), desaparece del listado, sigue respondiendo por id y ya no se puede volver a
  modificar. Devuelve `200` con `{ "id": 7, "estado": "DEMORADO", "mensaje": "El vuelo AR1500 fue
  marcado como demorado" }`. `400` si el estado no existe, falta, o el vuelo ya está en ese estado.
  Reemplaza al viejo `DELETE /api/vuelos/{id}`, que ya no existe (devuelve `405`).

## Descuentos (promociones por vuelo) — `/api/descuentos`

El precio final de un vuelo (y de cada `Disponibilidad`, por clase) depende del `Descuento`
**vigente hoy** para ese vuelo, si hay alguno — no de un campo fijo. "Vigente" = `activo=true`
y la fecha de hoy está entre `fechaDesde` y `fechaHasta`.

- `GET /api/descuentos?vueloId={id}` — público, lista todos los descuentos del vuelo (vigentes o no)
- `GET /api/descuentos/{id}` — público
- `POST /api/descuentos` — requiere token `ADMIN`.
  ```json
  {
    "vueloId": 1,
    "tipoDescuento": "PORCENTAJE",
    "valor": 20,
    "fechaDesde": "2026-09-01",
    "fechaHasta": "2026-09-30"
  }
  ```
  `tipoDescuento`: `PORCENTAJE` (0-100, se resta como %) o `MONTO_FIJO` (no puede superar el
  precio del vuelo). No se puede crear un descuento cuyo rango de fechas se superponga con otro
  descuento activo del mismo vuelo → `400` (así nunca hay ambigüedad sobre cuál aplica).
- `PUT /api/descuentos/{id}` — mismo body y mismas validaciones.
- `DELETE /api/descuentos/{id}` — dueño del vuelo o ADMIN. **No afecta órdenes ya compradas**:
  el monto descontado queda congelado por ítem en cada `Orden` (`descuentoAplicado`), así que
  borrar o desactivar el descuento nunca cambia el total de una compra ya hecha. Devuelve `200`
  con `{ "mensaje": "Descuento eliminado correctamente" }`.

## Fotos — `/api/fotos`

El binario de la imagen se guarda en la base (`LONGBLOB`), subido como `multipart/form-data`.
Tamaño máximo por archivo: 5MB. Máximo 5 fotos por vuelo (la 6ta da `400`).

- `GET /api/fotos?vueloId={id}` — público, solo metadata (`id`, `nombreArchivo`, `orden`,
  `tamano`) — **no** trae el binario, para no inflar la respuesta.
- `GET /api/fotos/{id}` — público. Como en el ejemplo de clase de subida de imágenes, devuelve la
  imagen codificada en Base64 dentro de un JSON: `{ "id": 5, "file": "/9j/4AAQ...", "tipo": "image/jpeg" }`.
  El frontend la muestra con `src="data:{tipo};base64,{file}"`.
- `POST /api/fotos` (multipart) — requiere token `ADMIN`. Campos:
  `vueloId`, `file` (el binario — **ojo con el nombre del campo**, no es `archivo`), `orden`
  (opcional — si no viene, se calcula solo como la siguiente posición). Solo acepta archivos con
  `Content-Type` que empiece con `image/`.
- `DELETE /api/fotos/{id}` — dueño del vuelo o ADMIN. Devuelve `200` con `{ "mensaje": "Foto eliminada correctamente" }`.

## Disponibilidades (stock por clase) — `/api/disponibilidades`

- `GET /api/disponibilidades?vueloId={id}` — público, lista los cupos de un vuelo
- `GET /api/disponibilidades/{id}` — público
- `GET /api/disponibilidades/{id}/asientos` — público, el mapa de asientos de ese vuelo y clase:
  `{ disponibilidadId, claseNombre, letras: ["A","B","C","D","E","F"], filas: [{ numero: 11, asientos: ["11A", ...] }], ocupados: ["11A"] }`.
  Cada fila tiene `asientosPorFila` asientos según la clase (tabla `clases`: Económica 6, Ejecutiva 4,
  Primera 2) y las filas se numeran de corrido como en un avión: primero las cabinas con menos
  asientos por fila (Primera, Ejecutiva) y después Económica.
- `POST /api/disponibilidades` — requiere token `ADMIN`. Repetir la
  misma clase para el mismo vuelo da `400` (hay un `UNIQUE(vuelo_id, clase_id)`).
  ```json
  { "vueloId": 1, "claseId": 1, "asientosTotales": 30, "precio": 1200.0 }
  ```
- `PUT /api/disponibilidades/{id}` — no deja bajar `asientosTotales` por debajo de lo ya
  vendido.

## Carrito — `/api/carrito` (requiere token con rol COMPRADOR)

- `GET /api/carrito`
- `POST /api/carrito/items` — se elige vuelo **y clase** en un solo id (`disponibilidadId`).
  Pedir más asientos de los que hay disponibles da `400`, y lo mismo si el vuelo ya salió.
  ```json
  { "disponibilidadId": 1, "cantidad": 2, "tipoPasajero": "NINO" }
  ```
  `tipoPasajero` es opcional (`ADULTO` por defecto): `NINO` paga lo mismo que un adulto y `BEBE`
  viaja gratis. Adultos y niños ocupan un asiento del mismo cupo,
  así que el stock se controla sumando los de ese vuelo y clase que ya hay en el carrito. Los bebés
  viajan a upa: no ocupan asiento ni descuentan del cupo. Los items del carrito y de la orden
  devuelven `tipoPasajero` y `asientos`.
- `POST /api/carrito/pasajes` — agrega de una vez los pasajeros de un vuelo y clase:
  `{ "disponibilidadId": 1, "adultos": 2, "ninos": 1, "bebes": 0, "asientos": ["12A", "12B", "12C"] }`.
  Crea un ítem por cada tipo con cantidad mayor a 0 y guarda los asientos elegidos (opcional; se
  reparten primero entre los adultos). Tiene que viajar al menos un adulto y no puede haber más
  bebés que adultos (`400`). El checkout también rechaza un vuelo con menores y sin adultos.
- `PUT /api/carrito/asientos` — elige los asientos de un vuelo y clase del carrito:
  `{ "disponibilidadId": 1, "asientos": ["12A", "12B"] }`. Se reparten primero entre los adultos y
  después entre los niños. Da `400` si hay más asientos que pasajeros, si un asiento no existe en la
  clase o si ya está vendido. Elegir es opcional y gratis.
- `PUT /api/carrito/items/{itemId}` — `{ "cantidad": 3 }`
- `DELETE /api/carrito/items/{itemId}`
- `POST /api/carrito/pasajeros/validar` — body `{ "pasajeros": [...] }`. Revisa los pasajeros con
  las mismas reglas del checkout (documento, edad y que la persona no tenga ya un pasaje en ese
  vuelo) sin comprar nada. Devuelve `204` si están bien o `400` con el motivo. El front lo usa para
  no dejar pasar al pago con un pasajero repetido.
- `POST /api/carrito/checkout` — body `{ "pasajeros": [...], "millas": 5000, "medioPago":
  "TARJETA_CREDITO", "ultimosDigitos": "4242" }`. **`pasajeros` es obligatorio** (ver más abajo);
  el resto es opcional. Las millas pagan una parte de la compra. El **pago es simulado**: no
  hay ninguna pasarela ni cobro, y el back solo guarda con qué medio se pagó
  (`TARJETA_CREDITO`, `TARJETA_DEBITO`, `TRANSFERENCIA`, `BILLETERA_VIRTUAL` o `MILLAS`) y, si es
  tarjeta, los últimos 4 dígitos. **Nunca** recibe ni guarda el número completo, el vencimiento ni
  el código. Si las millas cubren todo el total, el medio queda en `MILLAS`; pedir `MILLAS` sin
  cubrir el total, o mandar `ultimosDigitos` que no sean 4 números, da `400`. La orden y su
  respuesta traen `medioPago` y `ultimosDigitos` (null en las compras anteriores).
  Operación transaccional: valida el stock de todos los ítems, descuenta asientos de cada
  `Disponibilidad`, vende los asientos elegidos (a los pasajeros sin asiento les asigna asientos
  libres, como en el check-in), crea la `Orden` con el precio **congelado** al momento de la compra,
  suma o resta las millas del usuario y vacía el carrito. Si un asiento elegido se vendió mientras
  tanto, da `400` para elegir otro. Si algo falla, se revierte entero. Usar más
  millas de las que se tienen, o que valgan más que el total, da `400`.

### Datos de los pasajeros (se piden antes de pagar)

Como en una aerolínea, el checkout no emite pasajes sin los datos de cada persona que viaja.
`pasajeros` lleva **una entrada por cada lugar del carrito** (bebés incluidos):
`{ "itemId": 12, "nombre": "Ana", "apellido": "Gómez", "tipoDocumento": "DNI" | "PASAPORTE",
"documento": "30111222", "fechaNacimiento": "1990-05-20" }`, donde `itemId` es el id del ítem en
`GET /api/carrito`. Da `400` si:

- falta alguna persona o sobra una que no corresponde a un ítem del carrito;
- la edad en la fecha del vuelo no corresponde al tipo: bebé hasta 1 año, niño de 2 a 11, adulto desde
  los 12;
- el DNI no tiene 7 u 8 números (el pasaporte, entre 6 y 12 letras o números);
- el mismo documento aparece dos veces en un mismo vuelo.

Cada persona sale con su **pasaje** (`items[].pasajes[]` en la orden): nombre, documento, `asiento`
(`null` para el bebé, que viaja en brazos) y un **`codigoEmbarque`** único (`BCA-` + 8 caracteres)
que lleva el QR del pase. El asiento se guarda como texto: el pasaje lo conserva aunque la compra se
cancele. El mail de confirmación trae un pase con su QR por cada pasajero.

## Embarque — `/api/embarque` (solo ADMIN)

- `GET /api/embarque/{codigo}` — datos del pase y su `estado`: `VALIDO`, `EMBARCADO` (con `motivo`:
  "ya embarcó el …") o `ANULADO` (la compra o el vuelo fueron cancelados). `404` si el código no
  existe. Acepta el código en minúsculas.
- `POST /api/embarque/{codigo}/embarcar` — marca al pasajero como embarcado (`embarcadoEn`).
  `400` si ya embarcó, si el pase está anulado (también si el vuelo fue eliminado) o si no es el
  día del vuelo. Con un pasajero embarcado la compra ya no se puede cancelar. Al comprador de la orden le llega un mail de
  «¡Buen viaje!» avisando que se validó ese pase (ver «Mail de confirmación de compra» más abajo).

## Millas

Se calculan en el backend con el precio real de cada compra; nada está fijo por vuelo.

- **Ganar:** por cada `millas.pesos-por-milla` pesos pagados con plata (250) se suma 1 milla,
  multiplicada por el `multiplicadorMillas` de la clase (tabla `clases`: Económica 1, Ejecutiva 2,
  Primera 3). Lo pagado con millas no suma millas.
- **Usar:** cada milla descuenta `millas.valor-en-pesos` pesos (10). En Económica se recupera
  alrededor del 4% de lo pagado, parecido a los programas de las aerolíneas. Las dos reglas están en
  `application.properties`.
- **Cancelar** una orden devuelve las millas usadas y resta las ganadas.
- `GET /api/carrito` suma `millasAGanar`, `millasDisponibles` y `valorMilla`; `GET /api/auth/me`
  trae `millas` (el saldo); cada orden trae `millasGanadas`, `millasUsadas` y `descuentoMillas`
  (el `total` de la orden es lo pagado con plata).
- El comprador de la demo (`comprador`) arranca con 150.000 millas para probar el canje.

## Órdenes — `/api/ordenes` (requiere token con rol COMPRADOR)

- `GET /api/ordenes` — historial, solo las del usuario del token
- `GET /api/ordenes/{id}` — la orden de otro usuario da `404` (no `403`, para no confirmar que
  ese id existe)
- `GET /api/ordenes/{id}/pdf` — la orden de compra en PDF (`application/pdf`, se baja como
  `orden-de-compra-{id}.pdf`), la misma que va adjunta en el mail. Mismo `404` para órdenes ajenas.
  El front la baja con el botón «Descargar PDF» del detalle de la compra
- `POST /api/ordenes/{id}/cancelar` — devuelve los asientos a la `Disponibilidad` correspondiente,
  libera los asientos elegidos y ajusta las millas del usuario

Cada `Orden` trae `descuentoTotal` y cada ítem trae `descuentoAplicado` — el monto exacto
descontado en ese momento, congelado para siempre en la orden aunque el `Descuento` original
cambie o se borre después.

## Mail de confirmación de compra

Al terminar `POST /api/carrito/checkout` el back manda un mail HTML al `mail` del comprador con el
detalle (número de compra, vuelos con fecha de salida, asientos, medio de pago, millas y total).
Se manda **después del commit** y en otro hilo (`@Async` + `@TransactionalEventListener`): si el
checkout falla no sale nada, y si el mail falla (SMTP caído, credenciales mal) la compra queda
confirmada igual y solo se loguea un aviso. Un checkout con el SMTP apagado no demora la respuesta.

El mail arranca con el logo de BCA y un banner (`src/main/resources/mail/logo.png` y `banner.jpg`,
que van dentro del mail como imágenes `cid:` porque Gmail no muestra SVG). Los HTML con los que se
dibujaron están en `docs/imagenes-mail/`. Además lleva adjunta la **orden de compra en PDF**
(`orden-de-compra-<id>.pdf`, armada con OpenPDF en `OrdenPdfServiceImpl`): cliente, vuelos, totales y
pasajeros con su código de embarque. Si el PDF falla, el mail sale igual sin el adjunto.

**Mail de buen viaje:** cuando el administrador embarca a un pasajero (`POST /api/embarque/{codigo}/embarcar`),
el comprador de la orden recibe un mail avisando que se validó ese pase, con el vuelo, el asiento, la
hora de validación y un «¡Buen viaje!» (banner `banner-buen-viaje.jpg`). Sale uno por pasajero
embarcado y funciona igual que el de la compra: después del commit, en otro hilo, y si falla el
embarque queda hecho igual (evento `PasajeroEmbarcadoEvent`).

Se configura por variables de entorno, así las credenciales no entran al repo:

| Variable | Default | Para qué |
|---|---|---|
| `MAIL_HOST` / `MAIL_PORT` | `localhost` / `1025` | Servidor SMTP (el default es MailHog o smtp4dev local) |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | vacío | Credenciales del SMTP |
| `MAIL_AUTH` / `MAIL_STARTTLS` | `false` / `false` | Poner en `true` con Mailtrap o Gmail |
| `MAIL_REMITENTE` | `no-reply@bcaairlines.com` | Dirección de origen |
| `MAIL_HABILITADO` | `true` | `false` apaga el envío (los tests igual no mandan: corren en transacciones que se revierten) |

Para la demo sin depender de un mail real: Mailtrap (`MAIL_HOST=sandbox.smtp.mailtrap.io`,
`MAIL_PORT=2525`, `MAIL_AUTH=true`, `MAIL_STARTTLS=true`, y usuario/clave de la bandeja) o MailHog
(`docker run -p 1025:1025 -p 8025:8025 mailhog/mailhog`, bandeja en http://localhost:8025).

## Flujo típico de prueba

1. `GET /api/categorias`, `/api/aeropuertos`, `/api/clases` para tener los ids del catálogo.
2. `POST /api/auth/login` con `admin`/`admin123` → crear un vuelo → cargar su
   `Disponibilidad` (clase + stock + precio).
3. `POST /api/auth/login` con `comprador`/`comprador123` → agregar esa `disponibilidadId` al
   carrito → `POST /api/carrito/checkout` → `GET /api/ordenes`.

## Colección de Insomnia

`docs/insomnia_collection.json` trae el flujo completo de arriba en carpetas numeradas
(0-Catálogo, 1-Auth, 2-Vuelos, 3-Disponibilidades, 4-Descuentos, 5-Fotos, 6-Carrito, 7-Órdenes,
8-Seguridad y errores), con los tokens e ids encadenados automáticamente entre requests (tag
`{% response %}` de Insomnia — no hace falta copiar nada a mano). La carpeta 8 reúne los casos que
tienen que fallar a propósito (401, 403, 400, 405 y la lista vacía con `mensaje`). Correr el login de
admin y de comprador primero; usuarios del seeder: `admin` y `comprador`, con clave `<usuario>123`. Importarla con File → Import.
