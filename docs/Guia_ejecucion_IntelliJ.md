# Arranque y demostracion en IntelliJ IDEA

Guia preparada tras revisar el ZIP videogame-store-backend(2).zip.

## Revision del proyecto recibido

- 22 endpoints documentados mediante @Operation.
- 8 ejemplos JSON validos para POST y PUT.
- @SecurityScheme en MarketBackend263Application; @SecurityRequirement en los controladores protegidos. El login es publico.
- SecurityConfig usa sesiones stateless y respuestas 401/403. JwtFilter comprueba firma/vencimiento y existencia del cliente. JwtUtil utiliza HS256; BCrypt comprueba contrasenas.
- Compra tiene CascadeType.ALL en sus detalles; PurchaseService.save es transaccional. Los precios se consultan del catalogo y se descuentan existencias.
- Los reportes de pruebas incluidos en el ZIP registran 47 pruebas, cero fallas, cero errores y cero omitidas. Son reportes de la computadora del alumno; no representan una nueva ejecucion de Spring en el entorno de revision.
- La configuracion Application llamada Videogame Store tiene modulo .main y dos variables de entorno correctamente nombradas. La clave JWT configurada decodifica a 32 bytes. No es necesario incluir sus valores en documentos ni en Git.
- El cambio sin commit en VideogameController es de saltos de linea, no de comportamiento.
- El historial recibido tiene commits en 25, 27 y 28: tres fechas diferentes. La justificacion de la reconstruccion del historial depende del profesor. Una correccion real guardada en otra fecha cumple directamente el cuarto dia.

## Correccion de configuracion compartida

El ZIP tenia application.properties local pero el archivo estaba ignorado y ausente del indice de Git. Ese archivo define el perfil dev, el nombre de la aplicacion, el puerto y la referencia a JWT_SECRET. Son valores compartidos sin contrasenas.

Copia los tres archivos de este paquete sobre los mismos destinos del proyecto y combina carpetas; no elimines src. La excepcion agregada en .gitignore permite versionar application.properties, mientras application-dev.properties permanece privado. boot-error.txt queda ignorado porque es un registro local.

## Ejecutar con botones

1. Abre pgAdmin y verifica que puedes entrar a videogame_store. No necesitas ejecutar SQL para este ajuste.
2. En IntelliJ detiene cualquier ejecucion anterior con el cuadrado rojo.
3. Abre File > Settings > Build, Execution, Deployment > Build Tools > Gradle.
4. En Build and run using selecciona IntelliJ IDEA y guarda con Apply > OK. El procesamiento de anotaciones de MapStruct ya estaba habilitado en la configuracion incluida en el ZIP.
5. Abre Run > Edit Configurations y selecciona Application > Videogame Store.
6. Comprueba: JDK 25, modulo videogame-store-backend.main, clase principal com.tecnm.merida.videogame_store_backend.MarketBackend263Application y Working directory en la raiz del proyecto.
7. En Environment variables deben existir DB_PASSWORD y JWT_SECRET en Name, con sus valores en Value. La configuracion del ZIP ya los tenia; mantenlos privados y deja Store as project file desmarcado.
8. Guarda con Apply y pulsa Run desde ESA configuracion. No repitas una tarea anterior del panel de Gradle.
9. Espera Started MarketBackend263Application y Tomcat started on port 8081.
10. Abre http://localhost:8081/swagger-ui.html en el navegador.

El triangulo verde inicia la aplicacion usando una configuracion; el cuadrado rojo la detiene. El nombre MarketBackend263Application se conservo de la base y no impide ejecutar el sistema de videojuegos.

## Practicar el recorrido sin memorizar comandos

Primero domina el arranque. Despues, por separado:

1. Sin Authorize, GET /consoles responde 401.
2. POST /auth/login con un cliente registrado devuelve 200 y token.
3. Authorize recibe solamente el token; Swagger agrega Bearer.
4. GET /videogames devuelve 200 y datos. POST crea con 201; PUT modifica con 200; DELETE elimina con 204.
5. En una compra, identifica controlador, DTO, servicio, repositorio, mapper y entidades en el panel Project.
6. Explica Cascade como propagacion de persistencia y @Transactional como confirmacion/reversion del conjunto. Son responsabilidades distintas.
7. Revisa la cabecera y los detalles en pgAdmin. Demuestra un 409 por stock insuficiente y que no quedan cambios parciales.

No afirmes que hay roles de administrador: el sistema tiene autenticacion y todos los clientes autenticados usan los catalogos. El manejador 403 esta configurado y se prueba directamente; sin token valido corresponde 401.

## Guardar esta correccion desde IntelliJ

1. Abre el menu Git > Commit.
2. Selecciona solamente .gitignore, src/main/resources/application.properties y docs/Guia_ejecucion_IntelliJ.md.
3. Revisa que application.properties tenga los cuatro valores compartidos y ninguna contrasena ni clave literal. No selecciones application-dev.properties ni archivos de .idea.
4. Mensaje en ingles: fix: include shared configuration and document IDE startup
5. Usa Commit and Push y confirma el destino origin/master.
6. En Git > Show Git Log comprueba la nueva fecha real y el resto del historial. No cambies las fechas de commits.

La entrega pide el enlace del repositorio. La defensa se realiza ejecutando localmente el proyecto, usando Swagger y comprobando PostgreSQL.
