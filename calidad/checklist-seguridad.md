# Lista de Verificación de Seguridad

| # | Control | Descripción | ¿Implementado? | Evidencia |
|---|---|---|---|---|
| 1 | Las contraseñas no se almacenan en texto plano | Deben guardarse cifradas/hasheadas | Sí (parcial) | `Seguridad.sha256()` aplica SHA-256 a la clave antes de guardarla (UsuarioDAO.crear, línea 2) |
| 2 | Las contraseñas usan sal (salt) | Evita que claves iguales generen el mismo hash | **No** | Se confirmó que usuarios con la misma clave (los 4 médicos) tienen el mismo hash en la tabla Usuario; se pudo "adivinar" por diccionario sin acceso al código |
| 3 | Límite de intentos fallidos de login | Evita ataques de fuerza bruta | **No** | `UsuarioDAO.autenticar()` no registra ni limita intentos fallidos; se puede probar infinitas claves sin bloqueo |
| 4 | Uso de consultas parametrizadas (prevención de inyección SQL) | Evita SQL injection | Sí | Todos los DAO revisados (Usuario, Medico, Horario, Cita, Atencion, Historia, Agenda, Paciente) usan `PreparedStatement` con parámetros `?` |
| 5 | Credenciales de base de datos fuera del código fuente | No deben estar escritas en el código ni subidas a GitHub | Sí | `ConexionBD.java` lee `DB_URL`, `DB_USER`, `DB_PASSWORD` con `System.getenv()`; no hay contraseñas literales en el repo |
| 6 | Control de acceso a nivel de datos (no solo de pantalla) | Verificar permisos en la consulta, no solo al navegar | Sí (parcial) | `HistoriaDAO`, `AtencionDAO` y `AgendaDAO` validan `m.IdUsuario = idUsuarioMedico` en el SQL. Pero `HorarioAdminDAO.publicar()` no verifica el rol Administrador (el control de acceso depende solo de la pantalla) |
| 7 | Validación de fechas (no permitir fechas pasadas) | Evita registrar horarios o citas con fechas inválidas | Sí | `HorariosAdminController.onPublicar()` rechaza fecha anterior a hoy: "La fecha no puede ser anterior a hoy." |
| 8 | Prevención de reservas duplicadas en el mismo horario | Dos pacientes no deben poder tomar el mismo turno | Sí | Índice único en BD; `CitaDAO.registrar()` captura error 2601/2627 y devuelve `HORARIO_OCUPADO`. Confirmado en CP-05 |
| 9 | Prevención de cruces de horario del mismo paciente | Un paciente no debe poder tener dos citas que se solapen | Sí | Trigger `TR_Cita_SinCruce` (error 50001), capturado como `PACIENTE_CON_CRUCE` en `CitaDAO.registrar()` |
| 10 | No cancelar citas que no están en estado válido | Evita cancelar una cita ya cancelada o atendida | Sí | `CitaDAO.cancelar()` solo actualiza si `c.Estado = 'Programada'`; confirmado en CP-07 |
| 11 | Manejo de errores sin exponer detalles técnicos al usuario | Los mensajes de error no deben mostrar SQL ni trazas | Sí (parcial) | Los controllers muestran mensajes genéricos ("No se pudo conectar con la base de datos."), pero igual llaman `e.printStackTrace()`, que expone la traza completa en la consola si alguien tiene acceso a ella |
| 12 | Uso de transacciones en operaciones de varios pasos | Evita datos a medio guardar si algo falla | Sí | `MedicoDAO.registrar()`, `PacienteDAO.registrar()`, `AtencionDAO.guardar()`, `HorarioAdminDAO.publicar()` usan `setAutoCommit(false)` con commit/rollback |
| 13 | Validación de duplicados antes de crear usuarios | Evita nombres de usuario, DNI o CMP repetidos | Sí | `UsuarioDAO.existeNombre()`, `MedicoDAO.existeCmp()`, `PacienteDAO.existeDni()` se verifican antes de insertar |
| 14 | Conexión cifrada entre la app y la base de datos | Evita que las credenciales/datos viajen en texto plano por la red | Sí (parcial) | `DB_URL` usa `encrypt=true`, pero también `trustServerCertificate=true`, que acepta el certificado del servidor sin validarlo — protege contra espionaje pasivo pero no contra un atacante que se haga pasar por el servidor (ataque "man in the middle") |
| 15 | Registro (log) de accesos y acciones críticas (auditoría) | Permite rastrear quién hizo qué y cuándo | **No** | No se encontró ninguna tabla ni mecanismo de auditoría/logs en el código revisado (altas, bajas, cancelaciones no quedan registradas con usuario y fecha de quién las hizo) |


