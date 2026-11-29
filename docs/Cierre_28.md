# Cierre del 28 de noviembre

El avance parte de la version maestro-detalle 95df613 confirmada en GitHub. No requiere ejecutar SQL sobre la base ya migrada. No se hizo commit ni push desde el paquete.

## Cambios de hoy

- @SecurityScheme en la clase principal; @SecurityRequirement en controladores protegidos.
- Login publico documentado, con 400 para datos incompletos y 401 para credenciales incorrectas.
- 401 con JSON para tokens ausentes, invalidos, expirados o de clientes eliminados.
- Manejador 403 configurado para denegacion de acceso. No se inventaron roles de administrador: no hay jerarquia de permisos en el modelo actual.
- Swagger con titulo, parametros, respuestas y ejemplos de POST/PUT de los catalogos, clientes y compra anidada.
- Clientes con validaciones, BCrypt al registrar/cambiar contrasena y conservacion del hash cuando PUT omite password.
- Pruebas de contexto separadas de PostgreSQL. Se conserva el maestro-detalle ya probado.
- Iniciador que pide la contrasena de PostgreSQL y genera JWT_SECRET sin guardar secretos; comprobador HTTP automatizado.

## 1. Copiar

Deten la aplicacion con Ctrl+C. Extrae el ZIP fuera del proyecto y conserva un respaldo local de los archivos que vas a reemplazar.
Copia el CONTENIDO del paquete dentro de videogame-store-backend, combina las carpetas y acepta reemplazar los archivos. No elimines src: este es un paquete parcial.
El archivo .gitignore va en la raiz junto a build.gradle. No se reemplazan resources, la configuracion privada, el historial Git ni la base.

## 2. Compilar y probar todo

En la terminal, desde la raiz:

```powershell
.\gradlew.bat clean test
```

Debe aparecer BUILD SUCCESSFUL. Se incluyen 47 metodos de prueba (servicios, validacion, cascade, rollback, contexto y seguridad HTTP). Las tres clases de contexto fijan bases H2 y claves exclusivamente de prueba; no necesitan tus variables locales ni usan PostgreSQL.
Si falla, abre build/reports/tests/test/index.html para el detalle. No hagas commit como cierre hasta corregir un fallo.

## 3. Arrancar

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\Iniciar_dev.ps1
```

Escribe tu contrasena de PostgreSQL al solicitarla. Espera Started MarketBackend263Application. El 80% EXECUTING indica que sigue corriendo.

## 4. Comprobar HTTP y documentacion

Abre OTRA terminal en el proyecto y ejecuta:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\Verificar_cierre.ps1
```

Cuando pida la contrasena de LA APLICACION para jahdiel@gmail.com, utiliza 123456 si conservas la cuenta de demostracion. No es la contrasena de PostgreSQL.
Debe terminar con CIERRE HTTP CORRECTO. Comprueba 401 sin token, JWT invalido, login incorrecto, 400 por campos incompletos, login valido, acceso autenticado y documentacion OpenAPI. No crea, edita ni elimina registros.
La respuesta 403 se prueba con el manejador real en SecurityHttpTest. El comprobador de HTTP no fabrica un caso de roles que la aplicacion no tiene.

## 5. Revisar Swagger

Abre http://localhost:8081/swagger-ui.html y actualiza con Ctrl+F5. Debes ver Videogame Store API, Authentication, Consoles, Videogames, Clients y Purchases.
Inicia sesion otra vez: la clave del script de arranque cambia al reiniciar. Pega solo el token en Authorize. El login no debe requerir token. POST y PUT deben mostrar ejemplos JSON; POST /purchases conserva el ejemplo con dos items. No es necesario repetir todas las altas, bajas y ventas que ya verificaste.

## 6. Seleccionar archivos

Ejecuta en la segunda terminal:

```powershell
git status --short
git check-ignore src/main/resources/application-dev.properties
git add .gitignore README.md scripts src/main/java src/test/java database/00_schema.sql database/01_catalogs.sql database/04_demo_users.sql docs/Cierre_28.md examples/security.http
git diff --cached --check
git diff --cached --name-only
```

check-ignore debe mostrar application-dev.properties como ignorado (si el archivo existe). En la lista seleccionada no deben aparecer configuraciones privadas, .env, .idea, claves, volcados ni respaldos. Los SQL 00/01/04 son para reproducir la instalacion; no se ejecutan sobre tu base de hoy. `git diff --cached --check` sin salida indica que no detecto errores de espacios. Avisos LF/CRLF son de saltos de linea de Windows.

## 7. Commit y subida

Si ambas verificaciones anteriores terminaron correctamente y la lista contiene solo los archivos del avance:

```powershell
git commit -m "feat: finalize JWT security and OpenAPI documentation"
git push origin master
git log -6 --format="%cs %h %s"
git status --short
```

Verifica al menos cuatro fechas distintas y mensajes en ingles. Se usan las fechas reales; no se alteran. Comparte en la asignacion el enlace https://github.com/Jahdiel23/videogame-store-backend .
Pueden quedar docs/examples anteriores sin seguimiento; revisalos antes de agregarlos, sin incluir respaldos. Los archivos del cierre y del maestro-detalle deben estar en el repositorio.

## Verificacion al preparar el paquete

Se revisaron sintaxis, imports internos y cobertura documental de las operaciones. Las pruebas aisladas de servicios de catalogos y compras se mantienen (28). No se pudo ejecutar Gradle/Spring/MapStruct ni PostgreSQL en el entorno de preparacion: la prueba definitiva de hoy es clean test y el comprobador HTTP en tu computadora.
