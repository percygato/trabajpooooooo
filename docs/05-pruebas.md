# Plan de pruebas funcionales

Completa la columna de resultado y adjunta capturas al ejecutar cada caso.

| N.º | Caso | Resultado esperado | Resultado obtenido |
|---|---|---|---|
| 1 | DNI válido | Se completan nombres y apellidos | |
| 2 | DNI de 7 dígitos | No consulta ni permite registrar | |
| 3 | DNI inexistente | Mensaje informativo | |
| 4 | Celular que no empieza con 9 | Se rechaza | |
| 5 | Registro completo | Confirmación y documento en Atlas | |
| 6 | Mismo DNI en la misma convocatoria | Se rechaza por duplicado | |
| 7 | Panel sin iniciar sesión (GET /api/admin/inscripciones) | 401 | |
| 8 | Buscar por apellido sin tildes | Encuentra al postulante | |
| 9 | Anular y eliminar | Cambia el estado / desaparece | |
| 10 | Exportar Excel y PDF | Descarga los archivos | |
