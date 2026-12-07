# Casos de Prueba Ejecutados

| ID | Tipo | Descripción | Pasos | Resultado esperado | Resultado obtenido | ¿Pasó? |
|---|---|---|---|---|---|---|
| CP-01 | Funcional | Login con credenciales correctas (rol Paciente) | 1. Ingresar usuario "paciente1" y contraseña correcta. 2. Pulsar Ingresar | Abre la pantalla correspondiente al rol (Búsqueda de horarios) | Abrió "Búsqueda de médicos y horarios disponibles" mostrando "Usuario: paciente1 (Paciente)" | Pasó |
| CP-02 | Validación | Login con contraseña incorrecta | 1. Usuario "paciente1", contraseña "1234" (incorrecta). 2. Pulsar Ingresar | Mensaje de error, no abre ninguna pantalla nueva | Mostró "Usuario o contraseña incorrectos." | Pasó |
| CP-03 | Transacción | Publicar turnos de horario (admin) | 1. Login admin. 2. Elegir médico, fecha futura (1/12/2026), 08:00-12:00, duración 30. 3. Pulsar "Publicar turnos" | Se crean los turnos y aparecen en la tabla | Lanzó SQLServerException: "The data types time and datetime are incompatible in the less than operator." No se publicó ningún turno | **No pasó** |
| CP-04 | Transacción | Agendar cita médica (flujo completo) | 1. Login paciente1. 2. Buscar Cardiología, 1/12/2026. 3. Seleccionar horario de Lucía Ríos Vega 09:00-09:30. 4. Pulsar "Agendar cita seleccionada". 5. Escribir motivo. 6. Pulsar "Confirmar cita" | Mensaje de éxito y cita queda registrada en la base | Mostró "Cita registrada correctamente" | Pasó |
| CP-05 | Validación | Horario ya reservado no vuelve a aparecer disponible | 1. Buscar nuevamente Cardiología, 1/12/2026, después de agendar CP-04 | La tabla no debe mostrar el horario ya tomado | Mostró "No hay horarios disponibles para los criterios elegidos." | Pasó |
| CP-06 | Transacción | Cancelar una cita programada | 1. Login paciente1. 2. "Mis citas". 3. Seleccionar cita con Lucía Ríos Vega. 4. Pulsar "Cancelar cita seleccionada" | La cita cambia a estado Cancelada | Estado pasó a "Cancelada" | Pasó |
| CP-07 | Validación | Intentar cancelar una cita ya cancelada | 1. Con la misma cita ya en estado Cancelada, seleccionarla de nuevo. 2. Pulsar "Cancelar cita seleccionada" | Mensaje de error, no debe permitir cancelar dos veces | Mostró "Solo se pueden cancelar citas en estado Programada." | Pasó |
| CP-08 | Validación / Seguridad | Un médico no ve citas de otro médico en su agenda | 1. Login dr.soto. 2. Consultar agenda del 1/12/2026 (fecha con cita de Lucía Ríos Vega, otro médico) | No debe listar la cita de otro médico | Mostró "No tiene citas para el 2026-12-01.", tabla vacía | Pasó |
| CP-09 | Seguridad | Pulsar "Ver historia clínica" sin ninguna cita seleccionada | 1. Con la tabla de agenda vacía, pulsar "Ver historia clínica" sin seleccionar fila | No debe mostrar datos ni fallar | No mostró historia clínica, no hubo error ni cierre de la app | Pasó |




## Bug encontrado: CP-03

**Causa raíz:** en `HorarioAdminDAO.publicar()` (línea 76), la consulta `SQL_CRUCE` compara la columna `time` de `Horario` contra parámetros `java.sql.Time`. El driver JDBC de SQL Server, por configuración por defecto, envía esos parámetros como `datetime`, lo que SQL Server rechaza al compararlos con `time`.

**Impacto:** HU-09 (configurar horarios) no funciona en absoluto — ningún administrador puede publicar turnos nuevos, lo cual también bloquea HU-02/HU-03 para fechas futuras sin horarios ya cargados.

**Corrección sugerida:** agregar `sendTimeAsDatetime=false` a la URL JDBC en `ConexionBD.java` (variable `DB_URL`), o usar `ps.setObject(n, valor, java.sql.Types.TIME)` en vez de `setTime()`.

## Regresión de CP-03 (HU-09)

| ID | Requisito | Fecha | Responsable | Ambiente | Procedimiento | Resultado esperado | Resultado obtenido | ¿Pasó? |
|---|---|---|---|---|---|---|---|---|
| CP-R01 | HU-09 | 06/12/2026 | Alessandro Chalco | JAR generado en la rama `jar-empaquetado` (commit 19063ea), JDK 21.0.12, Windows, `DB_URL` con `sendTimeAsDatetime=false` | Ingresar como admin, elegir médico, fecha 15/12/2026, 08:00 a 12:00, duración 30 min, pulsar "Publicar turnos" | 8 turnos creados, sin excepción | Mostró "Se publicaron 8 turno(s)." y la tabla listó 8 turnos libres de 08:00 a 12:00 | Pasó |

**Nota:** esta ejecución no cambia el resultado histórico de CP-03 (ejecución anterior: No pasó). Confirma que la causa era la URL JDBC. El parámetro vive en la configuración de cada PC, no en el repositorio.
