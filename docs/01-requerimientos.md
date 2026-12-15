# Requerimientos

## Funcionales
| Código | Requerimiento |
|---|---|
| RF01 | Formulario de inscripción con DNI, nombres, apellidos, programa, colegio y celular |
| RF02 | Consulta automática de nombres y apellidos al completar los 8 dígitos del DNI |
| RF03 | Lista desplegable de programas, administrable desde el backend |
| RF04 | Registro con validaciones y sin duplicados por DNI y convocatoria |
| RF05 | Administración: listar, buscar, filtrar, consultar, actualizar, anular, eliminar y exportar (Excel/PDF) |
| RF06 | Autenticación de administradores con usuario y contraseña |

## No funcionales
| Código | Requerimiento | Cómo se cumple |
|---|---|---|
| RNF01 Seguridad | Operaciones administrativas protegidas | Spring Security, BCrypt, roles ADMIN y OPERADOR |
| RNF02 Privacidad | Evitar recolección masiva de nombres por DNI | Límite de consultas por minuto; secretos en `.env` |
| RNF03 Mantenibilidad | Separación de responsabilidades | Arquitectura en capas |
| RNF04 Disponibilidad | Falla del servicio externo sin caída del sistema | Tiempos de espera y mensajes informativos |
| RNF05 Usabilidad | Uso desde celular y computadora | Diseño adaptable |
| RNF06 Portabilidad | Despliegue reproducible | Codespaces y Docker |

## Permisos por rol
| Acción | ADMIN | OPERADOR |
|---|---|---|
| Ver, buscar, editar, anular, exportar | Sí | Sí |
| Eliminar inscripciones | Sí | No |
| Gestionar programas y convocatorias | Sí | No |

Nota: el sistema crea un usuario ADMIN inicial. Un usuario OPERADOR se agrega en la colección `usuarios`
(campo `rol: "OPERADOR"`, contraseña en BCrypt).

## Decisión de base de datos
El enunciado indica MySQL y Spring Data JPA. Esta versión usa **MongoDB Atlas y Spring Data MongoDB**
por decisión del equipo. Debe confirmarse con el docente antes de entregar.
