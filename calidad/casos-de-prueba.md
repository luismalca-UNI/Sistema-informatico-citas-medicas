# Casos de Prueba Ejecutados

| ID | Tipo | Descripción | Pasos | Resultado esperado | Resultado obtenido | ¿Pasó? |
|---|---|---|---|---|---|---|
| CP-01 | Funcional | Login con credenciales correctas (rol Paciente) | 1. Ingresar usuario "paciente1" y contraseña correcta. 2. Pulsar Ingresar | Abre la pantalla correspondiente al rol (Búsqueda de horarios) | Abrió "Búsqueda de médicos y horarios disponibles" mostrando "Usuario: paciente1 (Paciente)" | Pasó |
| CP-02 | Validación | Login con contraseña incorrecta | 1. Usuario "paciente1", contraseña "1234" (incorrecta). 2. Pulsar Ingresar | Mensaje de error, no abre ninguna pantalla nueva | Mostró "Usuario o contraseña incorrectos." | Pasó |
| CP-03 | Transacción | Publicar turnos de horario (admin) | 1. Login admin. 2. Elegir médico, fecha futura (1/12/2026), 08:00-12:00, duración 30. 3. Pulsar "Publicar turnos" | Se crean los turnos y aparecen en la tabla | Lanzó SQLServerException: "The data types time and datetime are incompatible in the less than operator." No se publicó ningún turno | **No pasó** |

## Bug encontrado: CP-03

**Causa raíz:** en `HorarioAdminDAO.publicar()` (línea 76), la consulta `SQL_CRUCE` compara la columna `time` de `Horario` contra parámetros `java.sql.Time`. El driver JDBC de SQL Server, por configuración por defecto, envía esos parámetros como `datetime`, lo que SQL Server rechaza al compararlos con `time`.

**Impacto:** HU-09 (configurar horarios) no funciona en absoluto — ningún administrador puede publicar turnos nuevos, lo cual también bloquea HU-02/HU-03 para fechas futuras sin horarios ya cargados.

**Corrección sugerida:** agregar `sendTimeAsDatetime=false` a la URL JDBC en `ConexionBD.java` (variable `DB_URL`), o usar `ps.setObject(n, valor, java.sql.Types.TIME)` en vez de `setTime()`.


