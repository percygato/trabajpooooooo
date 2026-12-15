# Manual técnico

Requisitos: JDK 17+, Maven 3.9, Node 22, MongoDB Atlas. Instalación: ver `README.md`.

## API REST
| Método y ruta | Descripción | Acceso |
|---|---|---|
| GET /api/public/dni/{dni} | Nombres y apellidos | Público |
| GET /api/public/programas | Programas activos | Público |
| GET /api/public/convocatoria | Convocatoria vigente | Público |
| POST /api/public/inscripciones | Registrar (dni, programaId, colegio, celular) | Público |
| GET /api/admin/inscripciones?q=&programaId= | Listar y buscar | ADMIN, OPERADOR |
| GET, PUT /api/admin/inscripciones/{id} | Consultar, actualizar | ADMIN, OPERADOR |
| PATCH /api/admin/inscripciones/{id}/anular | Anular | ADMIN, OPERADOR |
| DELETE /api/admin/inscripciones/{id} | Eliminar | ADMIN |
| GET /api/admin/export/excel, /pdf | Exportar | ADMIN, OPERADOR |
| GET, POST, PUT /api/admin/programas | Programas | ADMIN |
| GET, POST, PUT /api/admin/convocatorias | Convocatorias | ADMIN |

Los errores se devuelven como `{"mensaje": "..."}` con el código HTTP correspondiente.
La autenticación es HTTP Basic, por lo que en producción se requiere HTTPS.
