# Sistema web de inscripción al CNA

React + Spring Boot (arquitectura en capas) + MongoDB Atlas.
IESTP «Andrés Avelino Cáceres Dorregaray».

## Puesta en marcha en GitHub Codespaces

1. Crea un repositorio en GitHub y sube **el contenido** de esta carpeta (incluidas `.devcontainer` y `.github`).
2. **Code → Codespaces → Create codespace on main** y espera a que termine de prepararse.
3. En MongoDB Atlas: **Network Access → Add IP Address → Allow access from anywhere** (`0.0.0.0/0`).
4. Consigue el token gratuito de DNI: regístrate en https://apisperu.com/servicios/dniruc (plan gratis: 1000 consultas al mes).
5. En la terminal del Codespace:

       bash configurar.sh
       bash iniciar.sh

6. Abre el puerto **5173**. El panel está en **Administración** (usuario `admin` y la contraseña que elegiste).

## Importante

- El archivo `.env` contiene contraseñas y está en `.gitignore`: no lo subas.
- La consulta de identidad usa un **proveedor tercero** (apisperu), no el servicio oficial de RENIEC.
- El modo `DNI_PROVIDER=demo` devuelve nombres ficticios. Es solo para probar; no lo uses en la sustentación.
- El administrador se crea la primera vez que arranca. Para cambiar su contraseña, borra la colección `usuarios` en Atlas y reinicia.

## Errores comunes

| Mensaje | Qué hacer |
|---|---|
| `bad auth : authentication failed` | Contraseña de Atlas mal escrita: repite `bash configurar.sh` |
| `Timed out ... MongoSocket` | Falta permitir la IP en Network Access |
| "Falta configurar DNI_TOKEN" | Agrega el token en `.env` y reinicia |
| "No hay una convocatoria abierta" | Crea o abre una en el panel de administración |

## Despliegue

El `Dockerfile` genera una sola imagen (frontend + backend). En Render u otro servicio con Docker,
define las variables de `.env.example` y el puerto 8080.

## Estructura

    backend/src/main/java/pe/edu/iestpaacd/cna
      controller/   API REST (presentación)
      service/      reglas de negocio
      repository/   acceso a datos (Spring Data MongoDB)
      model/        entidades
      dto/          objetos de entrada y salida
      client/       API externa de identidad (RestClient)
      config/       seguridad, límite de consultas, datos iniciales
      exception/    manejo de errores
    frontend/src    interfaz React
    docs/           documentación del proyecto
