# The Spot

The Spot es una aplicación para consultar lugares y compartir reseñas. Tiene un sitio para clientes y un panel de administración.

Este repositorio es el **backend**: la API REST (JSON), la base de datos, la seguridad con JWT, las imágenes subidas y el panel de administración (Thymeleaf). El sitio para clientes está en el proyecto aparte **the-spot-frontend** (HTML, CSS y JavaScript con Fetch), que consume esta API.

El backend acepta peticiones del frontend desde los orígenes de `app.frontend.url` (por defecto `http://localhost:5500` y `http://127.0.0.1:5500`). Si el frontend corre en otro puerto, agregar en application-local.properties:

~~~properties
app.frontend.url=http://localhost:3000
~~~

## Estructura del proyecto

~~~
RedSocialProyectoAplicaciones/
├── postman/                         Colección y entorno de Postman
├── ScriptPruebas.sql                Datos de prueba (lugares, reseñas, reportes, seguimientos y perfiles)
├── equipo5.mdj                      Modelo de diseño (StarUML)
├── red-social-proyecto-final/       Backend (Spring Boot)
│   ├── pom.xml
│   ├── application-local.properties Configuración local (excluida de Git)
│   └── src/main/
│       ├── java/
│       │   ├── com/aplicaciones_web/red_social_proyecto_final/
│       │   │   ├── config/          Seguridad, CORS, Cloudinary y datos de prueba
│       │   │   ├── controller/      Controladores del panel (Thymeleaf)
│       │   │   │   └── api/         Controladores REST (/api/**)
│       │   │   ├── dto/             Objetos de vista
│       │   │   │   └── api/         Solicitudes y respuestas de la API
│       │   │   ├── model/           Entidades JPA
│       │   │   ├── repository/      Acceso a datos (Spring Data JPA)
│       │   │   ├── seguridad/       Autenticación del administrador
│       │   │   └── services/        Reglas de negocio
│       │   └── Dominio/             Enums y excepciones del dominio
│       └── resources/
│           ├── application.properties
│           ├── templates/           Vistas Thymeleaf (panel de administración)
│           ├── static/styles/       Hojas de estilo del panel
~~~

## Qué se necesita

Java 21 o compatible y MySQL 8. Para probar las peticiones de la API se usa Postman. El proyecto ya incluye Maven Wrapper. La primera ejecución necesita internet para descargar las dependencias.

## Cómo ejecutar el proyecto

1. Clonar el repositorio y abrir la carpeta red-social-proyecto-final. En IntelliJ se puede abrir el pom.xml como proyecto Maven.
2. Iniciar MySQL y crear la base de datos. Las tablas se crean al arrancar la aplicación.

   ~~~sql
   CREATE DATABASE IF NOT EXISTS thespot
     CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
   ~~~

3. Crear un archivo application-local.properties junto a pom.xml. Poner el usuario y la contraseña de la instalación local de MySQL.

   ~~~properties
   spring.datasource.url=jdbc:mysql://localhost:3306/thespot
   spring.datasource.username=root
   spring.datasource.password=CONTRASEÑA_DE_MYSQL
   JWT_SECRET=CLAVE_BASE64
   ~~~

4. Generar la clave en PowerShell y copiar el resultado como valor de JWT_SECRET. El archivo de configuración local está excluido de Git.

   ~~~powershell
   $bytes = New-Object byte[] 32
   $generador = [System.Security.Cryptography.RandomNumberGenerator]::Create()
   $generador.GetBytes($bytes)
   [Convert]::ToBase64String($bytes)
   ~~~

5. Desde la carpeta red-social-proyecto-final, ejecutar:

   ~~~powershell
   .\mvnw.cmd spring-boot:run
   ~~~

6. Una vez que la aplicación haya arrancado por primera vez (y se hayan creado las tablas y los usuarios base), abrir el archivo `ScriptPruebas.sql` ubicado en la raíz del repositorio y ejecutarlo en MySQL (por ejemplo, desde MySQL Workbench) para cargar las categorías, los 12 lugares con fotos en Cloudinary, las reseñas, los reportes, los seguimientos y los datos completos de los perfiles.

En IntelliJ también se puede ejecutar la clase RedSocialProyectoFinalApplication. El directorio de trabajo debe ser red-social-proyecto-final para que se lea el archivo de configuración local.

JWT_SECRET se usa para firmar y también para validar el token de las rutas protegidas. Sin esa línea la aplicación no arranca y muestra Could not resolve placeholder 'JWT_SECRET'. El archivo debe llamarse exactamente application-local.properties y estar junto a pom.xml. En Windows, comprobar que no se guardó como application-local.properties.txt.

## Cómo revisar el avance

- Entrar a http://localhost:5500/registro.html (frontend) y crear una cuenta con un usuario y un correo nuevos.
- Entrar a http://localhost:5500/login.html con esa cuenta. Si las credenciales son correctas, se abre Inicio.
- Entrar a http://localhost:5500/catalogo.html para probar la búsqueda, la categoría y el orden. Si la base está vacía, entrar al panel, crear una categoría y guardar un lugar con foto. Al volver al catálogo debe aparecer su tarjeta con la imagen.
- Entrar a http://localhost:5500/configuracion.html después de iniciar sesión. El formulario muestra los datos actuales de la cuenta. Al cambiar nombres, apellidos, fecha de nacimiento o género y pulsar Guardar Cambios, aparece el mensaje de cambios guardados con los datos nuevos. Si no hay sesión iniciada, redirige a login.html.

Las cuentas de prueba se crean al arrancar si no existen y está habilitada la carga de datos de prueba (`DatosIniciales`):

- Panel en http://localhost:8080/admin/login. Usuario `admin` y contraseña `Admin123!`
- Cliente en http://localhost:5500/login.html (frontend). Usuario `regiiniita` y contraseña `Usuario123!`
- También se crean `Yisus0714`, `mariana_o` y `martin_b` (activos), además de `rams3s` (inactivo), todos con la misma contraseña `Usuario123!`. Una cuenta inactiva no puede iniciar sesión ni ser seguida.


## Peticiones para Postman

Usar http://localhost:8080 como dirección del servidor.

- POST /api/usuarios recibe username, email y password en JSON. Devuelve 201 con id, username y email.
- POST /api/sesiones recibe username y password en JSON. Devuelve 200 con el token si las credenciales son correctas.
- GET /api/usuarios/me devuelve en JSON el perfil del usuario del token: id, username, nombres, apellidos, email, fechaNacimiento, genero, totalResenas, totalSeguidores y totalSeguidos. Necesita token. Devuelve 200. Lo usan Mi Perfil y la pantalla de Configuración para llenar el formulario.
- PATCH /api/usuarios/me recibe en JSON nombres, apellidos, fechaNacimiento (AAAA-MM-DD) y genero (Femenino, Masculino u Otro) y biografia (máximo 160 caracteres). Todos son opcionales y solo se cambian los que se envían. Necesita token. Devuelve 200 con el perfil actualizado. Lo usa el botón Guardar Cambios de Configuración.
- GET /api/usuarios/{username} devuelve el perfil público de {username}: id, username, nombres, apellidos y los contadores de reseñas, seguidores y seguidos. No incluye email, fecha de nacimiento ni género. No necesita token. Devuelve 200.
- PUT /api/usuarios/me/foto recibe la imagen en el campo imagen (multipart/form-data, PNG, JPG o WebP de hasta 10 MB) y reemplaza la foto de perfil. Necesita token. Devuelve 200 con el perfil actualizado.
- DELETE /api/usuarios/me/foto quita la foto de perfil. Necesita token. Devuelve 200 con el perfil actualizado.
- GET /api/lugares devuelve la lista en JSON. Se puede probar con query para buscar, categoria para filtrar y orden para ordenar. Los valores de orden son recientes, mejor_valorado y mas_resenados. Escribir la categoría con el nombre que tiene en MySQL, incluidas las tildes.
- GET /api/lugares/{id} devuelve el detalle de un lugar: foto, dirección, horario, teléfono, rango de precios, promedio y total de reseñas. No necesita token. Devuelve 200, o 404 si el lugar no existe.
- GET /api/categorias devuelve la lista de categorías ordenadas por nombre. No necesita token. Devuelve 200. Lo usa el filtro del catálogo.
- GET /api/resenas devuelve en JSON las reseñas visibles (sin las ocultas por moderación ni las de cuentas inactivas), de la más reciente a la más antigua. No necesita token. Devuelve 200. Acepta dos filtros opcionales: seguidoPor={username} trae solo las reseñas de los usuarios que sigue {username} (feed Tu comunidad) y autor={username} trae solo las reseñas escritas por {username} (pestaña Reseñas de Mi Perfil y de Perfil público). Cada reseña trae id, fecha, calificacion, texto, imagen, autor (username y nombre) y lugar (id, nombre, categoria, direccion e imagen).
- GET /api/resenas?lugarId={id} también acepta un tercer filtro opcional, lugarId, que trae solo las reseñas de ese lugar (página de detalle del lugar). Responde 404 si el lugar no existe.
- POST /api/resenas recibe en JSON lugarId, calificacion (1 a 5) y texto (máximo 1000 caracteres). El autor es el usuario del token. Necesita token. Devuelve 201 con la reseña creada y suma 1 al contador de reseñas del autor. Lo usa el botón Publicar de Compartir reseña.
- PATCH /api/resenas/{id} recibe en JSON calificacion (1 a 5) y/o texto; solo se cambia lo que se envía. Necesita token y que la reseña sea del usuario del token. Devuelve 200 con la reseña actualizada, 403 si es de otro usuario y 422 si fue ocultada por moderación.
- DELETE /api/resenas/{id} elimina una reseña propia y la descuenta del contador del autor. Necesita token. Devuelve 204 sin cuerpo y 403 si es de otro usuario.
- POST /api/resenas/{id}/reportes recibe en JSON motivo (Spam, Contenido ofensivo o Información falsa) y comentario opcional (máximo 500 caracteres). Necesita token. Devuelve 201 sin cuerpo. Responde 404 si la reseña no existe y 422 si es propia, ya está oculta o ya fue reportada por el mismo usuario.
- GET /api/usuarios/{username}/seguidores devuelve en JSON la lista de usuarios activos que siguen a {username}. Cada uno trae id, username y nombre. No necesita token. Devuelve 200. Lo usa la pestaña Seguidores de los perfiles.
- GET /api/usuarios/{username}/seguidos devuelve en JSON la lista de usuarios que sigue {username}. Cada uno trae id, username y nombre. No necesita token. Devuelve 200.
- PUT /api/usuarios/me/seguidos/{username} hace que el usuario del token empiece a seguir a {username}. Necesita token. Devuelve 204 sin cuerpo. Si ya lo seguía no da error ni duplica el seguimiento.
- DELETE /api/usuarios/me/seguidos/{username} hace que el usuario del token deje de seguir a {username}. Necesita token. Devuelve 204 sin cuerpo. Si no lo seguía no da error.

Para los POST, hacer primero un GET a /registro desde Postman. Buscar el campo oculto _csrf en el HTML y enviar su valor en el encabezado X-CSRF-TOKEN. Postman debe conservar la cookie JSESSIONID. Para el catálogo basta un GET sin body. La pantalla usa el parámetro vista=catalogo para recibir HTML. En Postman se omite ese parámetro para recibir JSON.

Ese procedimiento con _csrf solo aplica a los formularios del sitio. Las rutas /api/** están exentas de CSRF porque la API trabaja con JWT y no con sesión, así que para las peticiones de la API no hace falta el GET a /registro ni el encabezado X-CSRF-TOKEN.

Las rutas /api/usuarios/me/** y POST /api/resenas necesitan el token que devuelve POST /api/sesiones, enviado en el encabezado Authorization con el formato Bearer TOKEN. Sin token, o con un token inválido o vencido, responden 401 con un JSON de error. El token dura 24 horas.

## Errores de la API

Todos los errores de /api/** se manejan en ApiExceptionHandler (@RestControllerAdvice) y llegan como JSON, nunca como stacktrace:

```json
{
  "timestamp": "2026-11-16T02:02:19.766Z",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Los datos enviados no son válidos",
  "ruta": "/api/resenas",
  "campos": { "calificacion": "La calificación máxima es 5" }
}
```

- 400: falló Bean Validation (campos trae el mensaje de cada campo) o el cuerpo no es un JSON válido.
- 401: falta el token, es inválido o venció, o el usuario o la contraseña son incorrectos.
- 404: el usuario o el lugar no existe, o la cuenta está inactiva.
- 409: el username o el correo ya están registrados.
- 422: se rompió una regla de negocio, por ejemplo seguirse a sí mismo.
- 500: error inesperado; el detalle solo queda en el log del servidor.

Reglas del seguimiento:

- Un usuario no puede seguirse a sí mismo.
- Solo se puede seguir a cuentas que existen y están activas.
- Un usuario solo puede seguir una vez a la misma cuenta. Repetir el PUT o el DELETE no produce error.
- Los seguimientos se guardan en la tabla seguimientos, que se crea sola al arrancar la aplicación.
- Si el usuario no existe responde 404 y si se intenta seguir a uno mismo responde 422, ambos con el JSON de error.

La colección de Postman está en la carpeta postman/ del repositorio. Trae dos archivos: The Spot API.postman_collection.json, organizada por módulos (Registro y acceso, Perfil y configuración, Seguimiento y Reseñas), y The Spot.postman_environment.json, que es el entorno The Spot con las variables baseUrl (http://localhost:8080), token y lugarId (lugar que usa Compartir reseña; por defecto 1). Para usarla:

1. Hacer pull del repositorio para tener la carpeta postman/.
2. En Postman, pulsar Import y arrastrar los dos archivos. En la ventana de importación dejar marcados los dos, la colección y el entorno, y pulsar Import.
3. Elegir el entorno The Spot arriba a la derecha. Sin entorno, {{baseUrl}} y {{token}} no tienen valor y las peticiones fallan.
4. Con la aplicación corriendo, enviar Registro y acceso → Iniciar Sesión con regiiniita y Usuario123!. La respuesta trae el token y la petición lo guarda sola en el entorno. Las demás peticiones lo usan automáticamente.

Para probar el perfil con los datos de prueba, en este orden:

1. Iniciar Sesión con regiiniita.
2. Perfil y configuración → Mi perfil. Debe responder 200 con los datos de la cuenta y sus contadores.
3. Perfil y configuración → Guardar cambios. Envía nombres, apellidos, fecha de nacimiento y género, y debe responder 200 con los datos ya cambiados.
4. Perfil y configuración → Mi perfil otra vez. Deben aparecer los datos nuevos.
5. Perfil y configuración → Perfil público. Consulta a Yisus0714 sin token y debe responder 200 sin email, fecha de nacimiento ni género.

Reglas del perfil:

- Los campos apellidos, fecha_nacimiento y genero se agregan solos a la tabla usuarios al arrancar la aplicación. En las cuentas que ya existían quedan vacíos hasta que se editan.
- Al registrarse, el nombre de la cuenta toma el valor del username. Se puede cambiar después desde Configuración sin afectar el username.
- La fecha de nacimiento debe ser anterior a hoy y el género solo acepta Femenino, Masculino u Otro.
- Solo se puede consultar el perfil de cuentas activas.
- Si los datos no son válidos responde 400 y si el usuario no existe responde 404, ambos con el JSON de error.

Para probar el seguimiento con los datos de prueba (si ya se corrió `ScriptPruebas.sql`, `regiiniita` ya sigue a `Yisus0714` y `mariana_o`):

1. Iniciar Sesión con `regiiniita`.
2. Seguimiento → Listar seguidos. Debe devolver 200 con `Yisus0714` y `mariana_o` en la lista.
3. Seguimiento → Seguir usuario. Sigue a `martin_b` y debe responder 204.
4. Seguimiento → Dejar de seguir usuario. Deja de seguir a `martin_b` y debe responder 204.

Para probar las reseñas con los datos de prueba (cargar antes `ScriptPruebas.sql`), en este orden:

1. Iniciar Sesión con `regiiniita`.
2. Reseñas → Feed Tu comunidad. Debe responder 200 solo con reseñas de `Yisus0714` y `mariana_o` (sin mostrar las de `martin_b` porque `regiiniita` no lo sigue).
3. Reseñas → Reseñas de un perfil. Debe responder 200 solo con reseñas de `Yisus0714`.
4. Reseñas → Compartir reseña. Debe responder 201 con la reseña creada. Si responde 404, cambiar `lugarId` en el entorno por el id de un lugar que exista (`GET /api/lugares`).
5. Seguimiento → Listar seguidores. Debe responder 200 con `regiiniita` y `martin_b` en la lista de seguidores de `Yisus0714`.

Cada petición de la colección trae pruebas que se ven en la pestaña Test Results. Si Seguir usuario o Dejar de seguir usuario responden 401, el token está vacío o venció: volver a enviar Iniciar Sesión. Si Postman muestra error de conexión, comprobar que la aplicación está corriendo y que el entorno The Spot está elegido.

Para agregar un módulo o guardar cambios en la colección: crear una carpeta por módulo con sus peticiones y, en las que requieren sesión, usar la autenticación Bearer Token con el valor {{token}}. Al terminar, usar Export → Collection v2.1, reemplazar el archivo dentro de postman/ y hacer commit y push. Cada persona que importa tiene su propia copia, así que si dos editan al mismo tiempo el último archivo que se sube pisa al otro. Conviene pasarla por turnos: hacer pull, borrar la colección anterior de su Postman, importar la nueva, agregar lo suyo, exportar, subir y avisar a la siguiente persona.

## Sobre la entrega

Cada petición corresponde a una acción del sitio. Los datos de entrada se validan con Bean Validation y las respuestas se devuelven con DTOs. El inicio de sesión ya genera el JWT.

El token ya se valida en las rutas /api/usuarios/me/** y en POST /api/resenas, y sin token responden 401. Los errores de la API ya se unifican en JSON con @RestControllerAdvice.

El avance pide integrar el código en main y entregar una colección de Postman en JSON, organizada por módulo, con variables para la dirección del servidor y el token.

La colección entregada está en postman/ y tiene los módulos Registro y acceso, Perfil y configuración, Seguimiento y Reseñas, y las variables baseUrl, token y lugarId están en el entorno The Spot.

## Tecnologías utilizadas

Java, Spring Boot, Spring MVC, Thymeleaf, Spring Security, BCrypt, JWT, Spring Data JPA, Hibernate, MySQL, Bean Validation, Maven y Lombok.