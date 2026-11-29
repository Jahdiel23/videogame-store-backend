# Videogame Store Backend

API REST de tienda de videojuegos desarrollada con Spring Boot, Java 25, PostgreSQL, Spring Security, JWT, MapStruct y springdoc-openapi.

## Funciones

- CRUD de consolas, videojuegos y clientes.
- Login con contrasenas BCrypt y tokens JWT de 30 minutos.
- Compras con JSON anidado, Cascade, transaccion, precios calculados por el servidor y control de existencias.
- Respuestas 400/401/403/404/409 para errores de entrada, autenticacion, autorizacion e integridad segun el caso.
- Swagger con Authorize, descripciones, parametros, respuestas y ejemplos POST/PUT.

## Configuracion local

Requiere JDK 25 y PostgreSQL (la instalacion de desarrollo utiliza localhost:5433 y la base videogame_store).
Copia src/main/resources/application-dev.example.properties a application-dev.properties y conserva la URL de la base y `${DB_PASSWORD}`. app.jwt.secret debe usar `${JWT_SECRET}` en la configuracion compartida. No publiques contrasenas ni claves reales.

Para la base ya migrada durante el desarrollo no se requiere otro SQL para el cierre del 28.
Para instalar desde cero en una base vacia, ejecuta database/00_schema.sql y luego, si necesitas cuentas locales de demostracion, database/04_demo_users.sql. Este ultimo archivo usa pgcrypto; los tres correos de ejemplo son fatima@gmail.com, jahdiel@gmail.com y daniel@gmail.com, con contrasena local de demostracion 123456.
El esquema vacio ya contiene los cambios finales: no ejecutes las migraciones 01/02 sobre el esquema creado por 00.
Si partes del esquema Market anterior, utiliza 01_catalogs.sql y 02_purchases.sql sobre una copia exclusiva para videojuegos.

En PowerShell, desde la raiz:

```powershell
.\gradlew.bat clean test
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\Iniciar_dev.ps1
```

El iniciador genera una clave JWT aleatoria en Base64 para esa ejecucion y solicita la contrasena de PostgreSQL sin mostrarla. No guarda secretos. Al reiniciar cambia la clave y hay que iniciar sesion nuevamente.

Swagger: http://localhost:8081/swagger-ui.html
OpenAPI: http://localhost:8081/v3/api-docs

## Uso

POST /auth/login recibe correoElectronico y password. Copia el token y pegalo en Authorize sin agregar Bearer. Las demas rutas de negocio requieren autenticacion.

| Recurso | Rutas |
|---|---|
| Consolas | /consoles y /consoles/{id} |
| Videojuegos | /videogames, /videogames/{id}, /videogames/console/{consoleId} |
| Clientes | /clients y /clients/{id} |
| Compras | /purchases, /purchases/{id}, /purchases/client/{clientId} |

Ejemplo POST /purchases (sustituye IDs por los existentes):

```json
{
  "clientId": "2",
  "paymentMethod": "CASH",
  "comment": "Compra de videojuegos",
  "items": [
    {"videogameId": 3, "quantity": 2},
    {"videogameId": 4, "quantity": 1}
  ]
}
```

No se envian precios, totales, fecha ni estado en la compra. El servidor los determina y conserva el precio cobrado por detalle. paymentMethod admite CASH, CARD y TRANSFER. Si falla una linea, se revierte la operacion completa.
Los clientes requieren password al crearse; en PUT se puede omitir para conservar la actual. La API nunca devuelve password ni su hash.

## Pruebas

`gradlew clean test` utiliza bases H2 en memoria para las pruebas de contexto, HTTP y persistencia; no toca PostgreSQL. Incluye casos de cascade y rollback de compras, tokens ausentes/invalidos/expirados, login, errores de entrada y conservacion de la contrasena al editar clientes.

Con la aplicacion iniciada, abre otra terminal y ejecuta:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\Verificar_cierre.ps1
```

Solicita la contrasena de la APLICACION, verifica HTTP y OpenAPI y no modifica registros. Para otro correo utiliza `-Email correo@ejemplo.com`.

La aplicacion academica utiliza autenticacion sin una jerarquia de roles. Los usuarios autenticados pueden utilizar los catalogos; el manejador 403 queda configurado y se prueba directamente. Un token ausente, invalido, expirado o perteneciente a un cliente eliminado responde 401.
